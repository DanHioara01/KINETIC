package com.example.kinetic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.PointF
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.kinetic.ui.theme.JetBrainsMono
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import java.io.File
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs
import kotlin.math.atan2
import com.example.kinetic.ui.theme.*

// ── Rep counting (unghi articular + verificare formă) ─────────────

private const val NOSE = 0
private const val L_SHOULDER = 11
private const val R_SHOULDER = 12
private const val L_ELBOW = 13
private const val R_ELBOW = 14
private const val L_WRIST = 15
private const val R_WRIST = 16
private const val L_HIP = 23
private const val R_HIP = 24
private const val L_KNEE = 25
private const val R_KNEE = 26
private const val L_ANKLE = 27
private const val R_ANKLE = 28

/** Perechi de landmarkuri pentru scheletul desenat. */
private val SKELETON_LINKS = listOf(
    L_SHOULDER to R_SHOULDER,
    L_SHOULDER to L_ELBOW, L_ELBOW to L_WRIST,
    R_SHOULDER to R_ELBOW, R_ELBOW to R_WRIST,
    L_SHOULDER to L_HIP, R_SHOULDER to R_HIP,
    L_HIP to R_HIP,
    L_HIP to L_KNEE, L_KNEE to L_ANKLE,
    R_HIP to R_KNEE, R_KNEE to R_ANKLE
)

/** Articulațiile efectiv desenate (cap + umeri + coate + încheieturi + bazin + genunchi + glezne). */
private val SKELETON_JOINTS: Set<Int> = SKELETON_LINKS.flatMap { listOf(it.first, it.second) }.toSet()

enum class PoseHint { LOADING, READY, DOWN, UP, FRAME, DEEPER }

data class JointConfig(val left: Triple<Int, Int, Int>, val right: Triple<Int, Int, Int>)

private fun jointConfigFor(exerciseId: String): JointConfig = when (exerciseId) {
    "bodyweight_squat" -> JointConfig(
        Triple(L_HIP, L_KNEE, L_ANKLE),
        Triple(R_HIP, R_KNEE, R_ANKLE)
    )
    else -> JointConfig(
        Triple(L_SHOULDER, L_ELBOW, L_WRIST),
        Triple(R_SHOULDER, R_ELBOW, R_WRIST)
    )
}

private fun jointAngle(a: PointF, b: PointF, c: PointF): Float {
    val v1x = a.x - b.x
    val v1y = a.y - b.y
    val v2x = c.x - b.x
    val v2y = c.y - b.y
    val dot = v1x * v2x + v1y * v2y
    val cross = v1x * v2y - v1y * v2x
    return abs(Math.toDegrees(atan2(cross.toDouble(), dot.toDouble())).toFloat())
}

/** Mașină de stări: SUS → JOS (sub prag) → SUS (peste prag) = +1 rep. */
class RepCounter(exerciseId: String) {
    private val cfg = jointConfigFor(exerciseId)
    var count = 0
        private set
    var phaseDown = false
        private set
    var hint = PoseHint.READY
        private set
    private var minAngle = 180f

    // Praguri (grade): coboară sub DOWN, ridică peste UP, valid doar dacă atinge STRICT.
    private val downDeg = 115f
    private val upDeg = 150f
    private val strictDeg = 105f

    fun reset() {
        count = 0
        phaseDown = false
        hint = PoseHint.READY
        minAngle = 180f
    }

    fun update(points: Map<Int, PointF>, visibility: Map<Int, Float>) {
        fun sideAvg(t: Triple<Int, Int, Int>): Float {
            val (a, b, c) = t
            return ((visibility[a] ?: 0f) + (visibility[b] ?: 0f) + (visibility[c] ?: 0f)) / 3f
        }
        val useLeft = sideAvg(cfg.left) >= sideAvg(cfg.right)
        val t = if (useLeft) cfg.left else cfg.right
        val (a, b, c) = t
        val pa = points[a]
        val pb = points[b]
        val pc = points[c]
        val vis = sideAvg(t)
        if (pa == null || pb == null || pc == null || vis < 0.45f) {
            hint = PoseHint.FRAME
            return
        }
        val angle = jointAngle(pa, pb, pc)
        if (!phaseDown) {
            hint = PoseHint.DOWN
            if (angle < downDeg) {
                phaseDown = true
                minAngle = angle
                hint = PoseHint.UP
            }
        } else {
            if (angle < minAngle) minAngle = angle
            hint = PoseHint.UP
            if (angle > upDeg) {
                if (minAngle <= strictDeg) {
                    count++
                    hint = PoseHint.DOWN
                } else {
                    // Prea superficial: nu se numără, cere adâncime.
                    hint = PoseHint.DEEPER
                }
                phaseDown = false
                minAngle = 180f
            }
        }
    }
}

// ── MediaPipe PoseLandmarker (model descărcat la prima utilizare) ──

private const val POSE_MODEL_URL =
    "https://storage.googleapis.com/mediapipe-models/pose_landmarker/pose_landmarker_lite/float16/latest/pose_landmarker_lite.task"
private const val POSE_MODEL_NAME = "pose_landmarker_lite.task"

class PoseLandmarkerHelper(
    private val context: Context,
    private val onResult: (points: Map<Int, PointF>, visibility: Map<Int, Float>, width: Int, height: Int) -> Unit,
    private val onError: (String) -> Unit
) {
    private var landmarker: PoseLandmarker? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val inFlight = AtomicBoolean(false)
    @Volatile private var lastW = 0
    @Volatile private var lastH = 0
    @Volatile private var loggedGeometry = false
    /** Ultimul bitmap trimis la MediaPipe; e păstrat viu până la următorul cadru. */
    private var submitted: Bitmap? = null
    val isReady: Boolean get() = landmarker != null

    /** Descarcă modelul (dacă lipsește) și creează landmarker-ul. Rulează pe IO. */
    fun setup(onReady: () -> Unit, onProgress: () -> Unit) {
        try {
            onProgress()
            val file = File(context.cacheDir, POSE_MODEL_NAME)
            if (!file.exists() || file.length() < 1_000_000L) {
                URL(POSE_MODEL_URL).openStream().use { input ->
                    file.outputStream().use { output -> input.copyTo(output) }
                }
            }
            val baseOptions = BaseOptions.builder()
                .setDelegate(Delegate.CPU)
                .setModelAssetPath(file.absolutePath)
                .build()
            val options = PoseLandmarker.PoseLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumPoses(1)
                .setResultListener { result: PoseLandmarkerResult, _ ->
                    handleResult(result)
                    inFlight.set(false)
                }
                .setErrorListener { e ->
                    inFlight.set(false)
                    mainHandler.post { onError(e.message ?: "Pose error") }
                }
                .build()
            landmarker = PoseLandmarker.createFromOptions(context, options)
            mainHandler.post { onReady() }
        } catch (e: Exception) {
            mainHandler.post { onError(e.message ?: "Setup failed") }
        }
    }

    private fun handleResult(result: PoseLandmarkerResult) {
        val pose = result.landmarks().firstOrNull()
        // Dimensiunile trebuie citite acum (înainte de următorul detect) ca să
        // corespundă exact cadrului care a produs aceste landmarkuri.
        val w = lastW
        val h = lastH
        mainHandler.post {
            if (pose == null) {
                // Păstrăm ultimele dimensiuni: un cadru fără persoană nu trebuie
                // să reseteze geometria overlay-ului.
                onResult(emptyMap(), emptyMap(), w, h)
                return@post
            }
            val pts = HashMap<Int, PointF>(pose.size)
            val vis = HashMap<Int, Float>(pose.size)
            pose.forEachIndexed { i, lm ->
                pts[i] = PointF(lm.x(), lm.y())
                vis[i] = lm.visibility().orElse(0f)
            }
            onResult(pts, vis, w, h)
        }
    }

    fun detect(proxy: ImageProxy) {
        val lm = landmarker
        if (lm == null || !inFlight.compareAndSet(false, true)) {
            proxy.close()
            return
        }
        try {
            // CRUCIAL: ImageProxy.toBitmap() NU aplică rotația (CameraX 1.3.4,
            // ImageUtil.createBitmapFromImageProxy). Fără rotirea explicită,
            // MediaPipe primește imaginea culcată și întoarce un schelet rotit
            // ~90° față de preview — de aici „nu ia forma persoanei”.
            val degrees = proxy.imageInfo.rotationDegrees
            val upright = rotateToDisplay(proxy.toBitmap(), degrees)
            // Overlay-ul primește dimensiunile DUPĂ rotire: exact ce vede
            // utilizatorul în PreviewView.
            lastW = upright.width
            lastH = upright.height
            // Inferența pe cadrul anterior s-a terminat (inFlight a fost eliberat
            // în listener), deci bitmap-ul vechi poate fi eliberat acum.
            val previous = submitted
            submitted = upright
            if (previous != null && previous !== upright) {
                try { previous.recycle() } catch (_: Exception) { }
            }
            if (!loggedGeometry) {
                loggedGeometry = true
                Log.d("PoseMonitor", "analysis rotated=${upright.width}x${upright.height} degrees=$degrees")
            }
            lm.detectAsync(BitmapImageBuilder(upright).build(), System.currentTimeMillis())
        } catch (e: Exception) {
            inFlight.set(false)
            mainHandler.post { onError(e.message ?: "Detect failed") }
        } finally {
            proxy.close()
        }
    }

    fun close() {
        try {
            landmarker?.close()
        } catch (_: Exception) {
        }
        landmarker = null
        submitted = null
    }

    /** Rotește cadrul în orientarea de afișare (ca preview-ul), fără a-l oglindi. */
    private fun rotateToDisplay(src: Bitmap, degrees: Int): Bitmap {
        val normalized = ((degrees % 360) + 360) % 360
        if (normalized == 0) return src
        val matrix = Matrix().apply { postRotate(normalized.toFloat()) }
        val out = Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
        if (out !== src) src.recycle()
        return out
    }
}

// Conversia YUV->RGB (cu rowStride/pixelStride și rotire corecte) se face cu
// toBitmap() din CameraX (androidx.camera.core.ImageProxy); varianta manuală
// YuvImage/JPEG dăcea imagini stricate pe unele senzori → schelet decalat față de preview.

// ── Overlay schelet (ca în imaginea 1) ──

@Composable
private fun PoseOverlay(
    points: Map<Int, PointF>,
    imageW: Int,
    imageH: Int,
    mirrored: Boolean,
    modifier: Modifier = Modifier
) {
    val lineColor = PoseLineBlue
    Canvas(modifier = modifier) {
        if (points.isEmpty() || imageW <= 0 || imageH <= 0) return@Canvas
        // PreviewView e FIT_CENTER (personă completă, fără crop) ⇒ mapping
        // „contain” aici, ca scheletul să acopere exact corpul (nu cadru vertical
        // tăiat lateral, cum era cu FILL + maxOf cover).
        val scale = minOf(size.width / imageW, size.height / imageH)
        val dx = (size.width - imageW * scale) / 2f
        val dy = (size.height - imageH * scale) / 2f
        fun map(p: PointF): Offset {
            val x = p.x * imageW * scale + dx
            return Offset(if (mirrored) size.width - x else x, p.y * imageH * scale + dy)
        }
        SKELETON_LINKS.forEach { (a, b) ->
            val pa = points[a]
            val pb = points[b]
            if (pa != null && pb != null) {
                drawLine(lineColor, map(pa), map(pb), strokeWidth = 5f)
            }
        }
        // Doar articulațiile corpului (nu toate cele 33 de landmarkuri, care
        // umpleau fața cu puncte albe și stricau silueta).
        SKELETON_JOINTS.forEach { idx ->
            val p = points[idx] ?: return@forEach
            val c = map(p)
            drawCircle(Color.White, radius = 9f, center = c)
            drawCircle(lineColor, radius = 5f, center = c)
        }
        // Cap: cerc la nas.
        points[NOSE]?.let { n ->
            drawCircle(Color.White.copy(alpha = 0.9f), radius = 14f, center = map(n))
        }
    }
}

// ── Modal Monitor (ca în imaginea 2) ──

@Composable
fun PoseCounterModal(
    exerciseId: String,
    exerciseLabel: String,
    unitLabel: String,
    strings: Strings,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    cardBg: Color,
    onSave: (Int) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    val counter = remember(exerciseId) { RepCounter(exerciseId) }
    var points by remember { mutableStateOf<Map<Int, PointF>>(emptyMap()) }
    var visibility by remember { mutableStateOf<Map<Int, Float>>(emptyMap()) }
    var imgW by remember { mutableIntStateOf(0) }
    var imgH by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(0) }
    var hint by remember { mutableStateOf(PoseHint.LOADING) }
    var modelState by remember { mutableStateOf(0) } // 0 loading, 1 ready, 2 error
    var errorMsg by remember { mutableStateOf("") }
    var lensFront by remember { mutableStateOf(false) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    val helper = remember {
        PoseLandmarkerHelper(
            context,
            onResult = { pts, vis, w, h ->
                points = pts
                visibility = vis
                imgW = w
                imgH = h
                if (pts.isEmpty()) {
                    hint = PoseHint.FRAME
                } else {
                    counter.update(pts, vis)
                    count = counter.count
                    hint = counter.hint
                }
            },
            onError = { msg ->
                errorMsg = msg
                modelState = 2
            }
        )
    }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    fun hintText(h: PoseHint): String = when (h) {
        PoseHint.LOADING -> strings.aiStarting
        PoseHint.READY -> strings.aiReady
        PoseHint.DOWN -> strings.aiDown
        PoseHint.UP -> strings.aiUp
        PoseHint.FRAME -> strings.aiFrame
        PoseHint.DEEPER -> strings.aiDown
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    // Setup model (o singură dată).
    LaunchedEffect(hasPermission) {
        if (!hasPermission) return@LaunchedEffect
        modelState = 0
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            helper.setup(
                onReady = { modelState = 1 },
                onProgress = { }
            )
        }
    }

    var boundLens by remember { mutableStateOf(false) }
    var bound by remember { mutableStateOf(false) }
    fun doBind(pv: androidx.camera.view.PreviewView, front: Boolean) {
        try {
            val provider = ProcessCameraProvider.getInstance(context).get()
            // Preview și ImageAnalysis pe ACELAȘI aspect (4:3): altfel preview-ul
            // și cadrul analizat au geometrii diferite (ex. 16:9 vs 4:3) și
            // scheletul nu se poate potrivi pe persoană, oricât l-am scala.
            val preview = Preview.Builder()
                .setTargetAspectRatio(AspectRatio.RATIO_4_3)
                .build()
            preview.setSurfaceProvider(pv.surfaceProvider)
            val selector = if (front) CameraSelector.DEFAULT_FRONT_CAMERA
            else CameraSelector.DEFAULT_BACK_CAMERA
            val analysis = ImageAnalysis.Builder()
                .setTargetAspectRatio(AspectRatio.RATIO_4_3)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(cameraExecutor) { proxy -> helper.detect(proxy) }
            provider.unbindAll()
            provider.bindToLifecycle(lifecycle, selector, preview, analysis)
            Log.d(
                "PoseMonitor",
                "preview=${preview.resolutionInfo?.resolution} analysis=${analysis.resolutionInfo?.resolution} front=$front"
            )
            boundLens = front
            bound = true
        } catch (e: Exception) {
            errorMsg = e.message ?: "Camera error"
            modelState = 2
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                ProcessCameraProvider.getInstance(context).get()?.unbindAll()
            } catch (_: Exception) { }
            helper.close()
            cameraExecutor.shutdown()
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(PoseBgDark)
                .padding(16.dp)
        ) {
            // Header: icon + titlu + X.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(Ember, EmberOrange)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Monitor $unitLabel",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(12.dp))

            // Preview + overlay.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black)
            ) {
                AndroidView(
                    factory = { ctx ->
                        androidx.camera.view.PreviewView(ctx).apply {
                            scaleType = androidx.camera.view.PreviewView.ScaleType.FIT_CENTER
                        }
                    },
                    update = { pv ->
                        if (hasPermission && (!bound || boundLens != lensFront)) doBind(pv, lensFront)
                    },
                    modifier = Modifier.fillMaxSize()
                )
                PoseOverlay(
                    points = points,
                    imageW = imgW,
                    imageH = imgH,
                    mirrored = lensFront,
                    modifier = Modifier.fillMaxSize()
                )
                if (modelState == 0 || !hasPermission) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (hasPermission) {
                            CircularProgressIndicator(color = Ember, modifier = Modifier.size(36.dp), strokeWidth = 4.dp)
                            Spacer(Modifier.height(12.dp))
                        }
                        Text(
                            if (!hasPermission) strings.aiNoPermission else strings.aiStarting,
                            fontSize = 12.sp,
                            fontFamily = JetBrainsMono,
                            letterSpacing = 2.sp,
                            color = Color.White,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
                if (modelState == 2) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            if (!hasPermission) strings.aiNoPermission
                            else if (errorMsg.isNotBlank()) errorMsg
                            else strings.aiNoCamera,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
                // Switch cameră.
                if (hasPermission && modelState != 2) {
                    IconButton(
                        onClick = { lensFront = !lensFront },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Default.Cameraswitch, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Counter + status.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$count",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = JetBrainsMono,
                    color = Color.White
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    unitLabel.uppercase(),
                    fontSize = 12.sp,
                    fontFamily = JetBrainsMono,
                    letterSpacing = 2.sp,
                    color = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        hintText(hint),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Reset + Salvează.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconButton(
                    onClick = {
                        counter.reset()
                        count = 0
                        hint = PoseHint.READY
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
                }
                Button(
                    onClick = { onSave(count) },
                    enabled = count > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color.White,
                        disabledContainerColor = Color.White.copy(alpha = 0.08f),
                        disabledContentColor = Color.White.copy(alpha = 0.35f)
                    ),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.aiSave, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                strings.aiHintFooter,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.5f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
