package com.example.kinetic.shared

actual fun platformName(): String = "JVM ${System.getProperty("java.version")}"
