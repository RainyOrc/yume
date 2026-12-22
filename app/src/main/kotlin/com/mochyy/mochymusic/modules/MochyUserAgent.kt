package com.mochyy.mochymusic.modules

import android.os.Build
import com.mochyy.mochymusic.BuildConfig

// what Yume calls itself to the services its modules reach: its own name and version, never a browser's, so a server always knows who's asking
object MochyUserAgent {
    /** "Yume/1.0.0", the version without its build number */
    val token: String by lazy { "Yume/${BuildConfig.VERSION_NAME.substringBefore(" build#").trim()}" }

    /** "Yume/1.0.0 (Android 13)" */
    val value: String by lazy { "$token (Android ${Build.VERSION.RELEASE})" }
}
