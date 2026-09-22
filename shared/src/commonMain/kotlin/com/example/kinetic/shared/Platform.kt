package com.example.kinetic.shared

/**
 * F0 placeholder proving the expect/actual mechanism works on every target.
 * Real shared code (models, calculators, repositories) lands here in F1.
 */
expect fun platformName(): String

fun sharedGreeting(): String = "Kinetic shared · ${platformName()}"
