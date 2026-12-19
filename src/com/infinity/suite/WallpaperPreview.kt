// SPDX-License-Identifier: Apache-2.0
package com.infinity.suite

import android.app.WallpaperManager
import android.content.Context
import android.util.AttributeSet
import android.widget.ImageView
import java.util.concurrent.Executors

/** Load separate lock and home previews outside the preference binding pass. */
class WallpaperPreview(context: Context, attrs: AttributeSet) :
    androidx.appcompat.widget.AppCompatImageView(context, attrs) {
    private var generation = 0

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val request = ++generation
        val lock = tag == "lock"
        scaleType = ImageView.ScaleType.CENTER_CROP
        clipToOutline = true
        loader.execute {
            val image = runCatching {
                val manager = WallpaperManager.getInstance(context)
                if (lock) manager.getDrawable(WallpaperManager.FLAG_LOCK) ?: manager.drawable
                else manager.drawable
            }.getOrNull()
            post {
                if (generation == request && isAttachedToWindow && image != null) {
                    setImageDrawable(image)
                }
            }
        }
    }

    override fun onDetachedFromWindow() {
        generation++
        setImageDrawable(null)
        super.onDetachedFromWindow()
    }

    companion object {
        private val loader = Executors.newSingleThreadExecutor()
    }
}
