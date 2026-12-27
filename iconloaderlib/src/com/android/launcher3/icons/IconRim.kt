/*
 * SPDX-FileCopyrightText: The PenguinOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.launcher3.icons

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader

class IconRim(shapePath: Path, size: Int) {

    private val path =
        Path().apply {
            val scale = 1f - STROKE_RATIO
            shapePath.transform(
                Matrix().apply { setScale(scale, scale, size / 2f, size / 2f) },
                this,
            )
        }

    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = size * STROKE_RATIO
            shader =
                LinearGradient(
                    0f,
                    0f,
                    0f,
                    size.toFloat(),
                    intArrayOf(TOP_COLOR, 0x00FFFFFF, 0x00FFFFFF, BOTTOM_COLOR),
                    floatArrayOf(0f, 0.28f, 0.78f, 1f),
                    Shader.TileMode.CLAMP,
                )
        }

    /** Draws the rim on a [canvas] scaled to the shape's path size. */
    fun draw(canvas: Canvas, alpha: Int) {
        paint.alpha = alpha
        canvas.drawPath(path, paint)
    }

    private companion object {
        const val STROKE_RATIO = 0.012f
        const val TOP_COLOR = 0x73FFFFFF
        const val BOTTOM_COLOR = 0x52FFFFFF
    }
}
