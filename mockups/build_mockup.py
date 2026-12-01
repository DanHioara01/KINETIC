import base64
from pathlib import Path

root = Path(__file__).resolve().parent.parent
fonts = root / "app/src/main/res/font"
tpl = root / "mockups/_home_template.html"
out = root / "mockups/home_acasa.html"

faces = [
    ("encode_sans_semi_expanded_medium.ttf", "Encode Sans Semi Expanded", 500),
    ("general_sans_regular.ttf", "General Sans", 400),
    ("general_sans_medium.ttf", "General Sans", 500),
    ("general_sans_semibold.ttf", "General Sans", 600),
    ("jetbrains_mono_medium.ttf", "JetBrains Mono", 500),
]

css = []
for filename, family, weight in faces:
    data = (fonts / filename).read_bytes()
    b64 = base64.b64encode(data).decode("ascii")
    css.append(
        "@font-face{font-family:'%s';font-style:normal;font-weight:%d;font-display:block;"
        "src:url(data:font/ttf;base64,%s) format('truetype')}" % (family, weight, b64)
    )

html = tpl.read_text(encoding="utf-8").replace("__FONT_CSS__", "\n".join(css))
out.write_text(html, encoding="utf-8")
print("written:", out.name, round(out.stat().st_size / 1024), "KB")
