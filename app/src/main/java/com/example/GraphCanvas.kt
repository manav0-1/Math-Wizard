package com.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.*

@Composable
fun GraphCanvas(
    modifier: Modifier = Modifier,
    formula1: String,
    formula2: String,
    formula3: String,
    enabled1: Boolean,
    enabled2: Boolean,
    enabled3: Boolean,
    viewRange: Double,
    offsetX: Double,
    offsetY: Double,
    onPan: (Double, Double) -> Unit // returns deltaX, deltaY in math units
) {
    val safeViewRange = if (viewRange.isNaN() || viewRange <= 0.001 || !viewRange.isFinite()) 10.0 else viewRange
    val safeOffsetX = if (offsetX.isNaN() || !offsetX.isFinite()) 0.0 else offsetX
    val safeOffsetY = if (offsetY.isNaN() || !offsetY.isFinite()) 0.0 else offsetY

    val mathParser = MathParser()
    val f1 = if (enabled1 && formula1.isNotBlank()) mathParser.parse(formula1) else null
    val f2 = if (enabled2 && formula2.isNotBlank()) mathParser.parse(formula2) else null
    val f3 = if (enabled3 && formula3.isNotBlank()) mathParser.parse(formula3) else null

    // Determine nice grid unit size based on safeViewRange
    val step = when {
        safeViewRange <= 2.0 -> 0.2
        safeViewRange <= 5.0 -> 0.5
        safeViewRange <= 15.0 -> 1.0
        safeViewRange <= 30.0 -> 5.0
        safeViewRange <= 75.0 -> 10.0
        safeViewRange <= 150.0 -> 20.0
        safeViewRange <= 400.0 -> 50.0
        else -> 100.0
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(safeViewRange, safeOffsetX, safeOffsetY) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val wVal = size.width.toDouble()
                    val hVal = size.height.toDouble()
                    if (wVal > 0.0 && hVal > 0.0 && safeViewRange.isFinite()) {
                        val mathDeltaX = -(dragAmount.x.toDouble() / wVal) * (safeViewRange * 2.0)
                        val mathDeltaY = (dragAmount.y.toDouble() / hVal) * (safeViewRange * 2.0)
                        if (mathDeltaX.isFinite() && mathDeltaY.isFinite()) {
                            onPan(mathDeltaX, mathDeltaY)
                        }
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height

        val xMin = -safeViewRange + safeOffsetX
        val xMax = safeViewRange + safeOffsetX
        val yMin = -safeViewRange + safeOffsetY
        val yMax = safeViewRange + safeOffsetY

        val xSize = xMax - xMin
        val ySize = yMax - yMin

        // Transformation helper lambda
        fun toScreenX(mathX: Double): Float {
            val denom = if (xSize == 0.0) 1.0 else xSize
            return (((mathX - xMin) / denom) * w).toFloat()
        }

        fun toScreenY(mathY: Double): Float {
            val denom = if (ySize == 0.0) 1.0 else ySize
            return (h - (((mathY - yMin) / denom) * h)).toFloat()
        }

        // 1. Draw Grid Lines (Warm Light Ink Grid)
        val firstGridX = (ceil(xMin / step) * step)
        var currGridX = firstGridX
        var iterationsX = 0
        while (currGridX <= xMax && iterationsX < 200) {
            iterationsX++
            val screenX = toScreenX(currGridX)
            drawLine(
                color = Color(0xFFE2DDD4),
                start = Offset(screenX, 0f),
                end = Offset(screenX, h),
                strokeWidth = 1.2f
            )
            currGridX += step
        }

        val firstGridY = (ceil(yMin / step) * step)
        var currGridY = firstGridY
        var iterationsY = 0
        while (currGridY <= yMax && iterationsY < 200) {
            iterationsY++
            val screenY = toScreenY(currGridY)
            drawLine(
                color = Color(0xFFE2DDD4),
                start = Offset(0f, screenY),
                end = Offset(w, screenY),
                strokeWidth = 1.2f
            )
            currGridY += step
        }

        // 2. Draw Principal Axes (Origin lines X and Y in solid ink black)
        val screenOriginX = toScreenX(0.0)
        val screenOriginY = toScreenY(0.0)

        // Draw horizontal X-axis line if visible
        if (screenOriginY >= 0 && screenOriginY <= h) {
            drawLine(
                color = Color(0xFF1A1A1A),
                start = Offset(0f, screenOriginY),
                end = Offset(w, screenOriginY),
                strokeWidth = 3.5f
            )
        }

        // Draw vertical Y-axis line if visible
        if (screenOriginX >= 0 && screenOriginX <= w) {
            drawLine(
                color = Color(0xFF1A1A1A),
                start = Offset(screenOriginX, 0f),
                end = Offset(screenOriginX, h),
                strokeWidth = 3.5f
            )
        }

        // 3. Draw Grid text indicators/numbers dynamically on the canvas
        // (Using native paint for writing simple numbers safely on native canvas)
        drawContext.canvas.nativeCanvas.apply {
            val labelColor = android.graphics.Color.parseColor("#4A4A4A")
            val paint = android.graphics.Paint().apply {
                color = labelColor
                textSize = 28f
                isAntiAlias = true
            }

            // Draw X mark digits
            currGridX = firstGridX
            var labelIterX = 0
            while (currGridX <= xMax && labelIterX < 200) {
                labelIterX++
                if (abs(currGridX) > 1e-5) { // don't draw 0 twice
                    val screenX = toScreenX(currGridX)
                    val labelY = if (screenOriginY in 30.0f..(h - 30.0f)) screenOriginY + 35f else h - 15f
                    drawText(
                        String.format("%.1f", currGridX).removeSuffix(".0"),
                        screenX - 15f,
                        labelY,
                        paint
                    )
                }
                currGridX += step
            }

            // Draw Y mark digits
            currGridY = firstGridY
            var labelIterY = 0
            while (currGridY <= yMax && labelIterY < 200) {
                labelIterY++
                if (abs(currGridY) > 1e-5) {
                    val screenY = toScreenY(currGridY)
                    val labelX = if (screenOriginX in 20.0f..(w - 50.0f)) screenOriginX + 10f else 15f
                    drawText(
                        String.format("%.1f", currGridY).removeSuffix(".0"),
                        labelX,
                        screenY + 10f,
                        paint
                    )
                }
                currGridY += step
            }

            // Draw exact 0 text marker at origin
            if (screenOriginX in 20.0f..w && screenOriginY in 20.0f..h) {
                drawText("0", screenOriginX - 25f, screenOriginY + 30f, paint)
            }
        }

        // 4. Plot Mathematical Curves
        fun drawMathPath(f: ((Double) -> Double), tint: Color) {
            val path = Path()
            var isFirst = true
            val pixelsPerStep = 2 // Evaluate every 2 pixels for extreme detail and max frame rendering performance
            
            for (screenPX in 0..w.toInt() step pixelsPerStep) {
                // Map screen pixel x coordinate back to mathematical value
                val mathX = xMin + (screenPX.toDouble() / w.toDouble()) * (xMax - xMin)
                val mathY = f(mathX)

                if (mathY.isNaN() || mathY.isInfinite()) {
                    isFirst = true // interrupt line drawing on discontinues
                    continue
                }

                val screenPY = toScreenY(mathY)

                // Limit vertical drawing coordinates slightly outside visible height
                // to prevent coordinate wrapping artifacts
                if (screenPY < -200 || screenPY > h + 200) {
                    isFirst = true
                    continue
                }

                if (isFirst) {
                    path.moveTo(screenPX.toFloat(), screenPY)
                    isFirst = false
                } else {
                    path.lineTo(screenPX.toFloat(), screenPY)
                }
            }

            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = 5f) // clean thick continuous lines
            )
        }

        // Plot curves with stunning contrasted colors
        if (f1 != null) drawMathPath(f1, Color(0xFFE63B2E)) // Bauhaus primary red
        if (f2 != null) drawMathPath(f2, Color(0xFF0055FF)) // Bauhaus primary blue
        if (f3 != null) drawMathPath(f3, Color(0xFFFFCC00)) // Bauhaus primary yellow
    }
}
