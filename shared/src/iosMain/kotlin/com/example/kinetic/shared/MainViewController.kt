package com.example.kinetic.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.example.kinetic.shared.ui.KineticApp

/**
 * F5: iOS entry point for the shared Compose UI. Called from Swift
 * (ComposeView in KineticApp.swift). Mac only — not compiled on Windows.
 */
fun MainViewController() = ComposeUIViewController {
    KineticApp()
}
