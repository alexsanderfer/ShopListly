/*
 * Copyright (c) 2025. Created by Alexsander at 10/10. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.utils

import android.util.Log

object Logger {
    private const val BASE_TAG = "MyLog" //

    fun e(tag: String, message: String) {
        Log.e("$BASE_TAG-$tag", message)
    }

    // Add other levels if needed
    fun d(tag: String, message: String) {
        Log.d("$BASE_TAG-$tag", message)
    }

    fun i(tag: String, message: String) {
        Log.i("$BASE_TAG-$tag", message)
    }
}