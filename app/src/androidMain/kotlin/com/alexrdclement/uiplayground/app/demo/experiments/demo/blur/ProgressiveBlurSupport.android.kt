package com.alexrdclement.uiplayground.app.demo.experiments.demo.blur

import android.os.Build

actual val isProgressiveBlurSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
