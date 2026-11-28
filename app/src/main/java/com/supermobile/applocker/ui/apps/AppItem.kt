package com.supermobile.applocker.ui.apps

import android.graphics.drawable.Drawable

data class AppItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable,
    var isLocked: Boolean = false
)
