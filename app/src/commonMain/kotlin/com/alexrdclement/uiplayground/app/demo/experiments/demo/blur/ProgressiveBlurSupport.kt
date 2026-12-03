package com.alexrdclement.uiplayground.app.demo.experiments.demo.blur

/**
 * Whether [androidx.compose.ui.graphics.blur.BlurRadiusSpec]-based blurs render on this platform.
 *
 * Android 13 (API 33)+ renders them. Compose Multiplatform 1.13.0 ships no-op implementations for
 * Skia targets (https://youtrack.jetbrains.com/issue/CMP-10799), so content renders unblurred there.
 */
expect val isProgressiveBlurSupported: Boolean
