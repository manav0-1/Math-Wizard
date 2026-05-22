package com.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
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
    onPan: (Double, Double) -> Unit, // returns deltaX, deltaY in math units
    onZoom: (Float) -> Unit = {}
) {
    val safeViewRange = if (viewRange.isNaN() || viewRange <= 0.001 || !viewRange.isFinite()) 10.0 else viewRange
    val safeOffsetX = if (offsetX.isNaN() || !offsetX.isFinite()) 0.0 else offsetX
    val safeOffsetY = if (offsetY.isNaN() || !offsetY.isFinite()) 0.0 else offsetY

    val currentViewRange by rememberUpdatedState(safeViewRange)
    val currentOnPan by rememberUpdatedState(onPan)
    val currentOnZoom by rememberUpdatedState(onZoom)

    val mathParser = remember { MathParser() }
    val f1: ((Double) -> Double)? = remember(enabled1, formula1) { if (enabled1 && formula1.isNotBlank()) mathParser.parse(formula1) else null }
    val f2: ((Double) -> Double)? = remember(enabled2, formula2) { if (enabled2 && formula2.isNotBlank()) mathParser.parse(formula2) else null }
    val f3: ((Double) -> Double)? = remember(enabled3, formula3) { if (enabled3 && formula3.isNotBlank()) mathParser.parse(formula3) else null }

    val labelColorStr = "#4A4A4A"
    val textPaint = remember {
        android.graphics.Paint().apply {
            color = android.graphics.Color.parseColor(labelColorStr)
            textSize = 28f
            isAntiAlias = true
        }
    }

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

    val path1 = remember { Path() }
    val path2 = remember { Path() }
    val path3 = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, rotation ->
                    val wVal = size.width.toDouble()
                    val hVal = size.height.toDouble()
                    if (wVal > 0.0 && hVal > 0.0 && currentViewRange.isFinite()) {
                        if (zoom != 1f) {
                            currentOnZoom(zoom)
                        }

                        // Maintain 1:1 aspect ratio in math units to pixels
                        val aspectRatio = hVal / wVal
                        val mathYSize = (currentViewRange * 2.0) * aspectRatio
                        
                        val mathDeltaX = -(pan.x.toDouble() / wVal) * (currentViewRange * 2.0)
                        val mathDeltaY = (pan.y.toDouble() / hVal) * mathYSize
                        if (mathDeltaX.isFinite() && mathDeltaY.isFinite() && (mathDeltaX != 0.0 || mathDeltaY != 0.0)) {
                            currentOnPan(mathDeltaX, mathDeltaY)
                        }
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height

        if (w <= 0f || h <= 0f) return@Canvas

        val aspectRatio = (h / w).toDouble()

        val xMin = -safeViewRange + safeOffsetX
        val xMax = safeViewRange + safeOffsetX
        
        val mathYSize = (safeViewRange * 2.0) * aspectRatio
        val yMin = -(mathYSize / 2.0) + safeOffsetY
        val yMax = (mathYSize / 2.0) + safeOffsetY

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
            // Draw X mark digits
            currGridX = firstGridX
            var labelIterX = 0
            while (currGridX <= xMax && labelIterX < 200) {
                labelIterX++
                if (abs(currGridX) > 1e-5) { // don't draw 0 twice
                    val screenX = toScreenX(currGridX)
                    val labelY = if (screenOriginY in 30.0f..(h - 30.0f)) screenOriginY + 35f else h - 15f
                    drawText(
                        String.format(java.util.Locale.US, "%.1f", currGridX).removeSuffix(".0"),
                        screenX - 15f,
                        labelY,
                        textPaint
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
                        String.format(java.util.Locale.US, "%.1f", currGridY).removeSuffix(".0"),
                        labelX,
                        screenY + 10f,
                        textPaint
                    )
                }
                currGridY += step
            }

            // Draw exact 0 text marker at origin
            if (screenOriginX in 20.0f..w && screenOriginY in 20.0f..h) {
                drawText("0", screenOriginX - 25f, screenOriginY + 30f, textPaint)
            }
        }

        // 4. Plot Mathematical Curves
        fun drawMathPath(f: ((Double) -> Double), tint: Color, path: Path) {
            path.reset()
            var isFirst = true
            val pixelsPerStep = 2 // Evaluate every 2 pixels for extreme detail and max frame rendering performance
            
            for (screenPX in 0..w.toInt() step pixelsPerStep) {
                // Map screen pixel x coordinate back to mathematical value
                val mathX = xMin + (screenPX.toDouble() / w.toDouble()) * (xMax - xMin)
                val mathY = try { f(mathX) } catch (e: Throwable) { Double.NaN }

                if (mathY.isNaN() || mathY.isInfinite()) {
                    isFirst = true // interrupt line drawing on discontinues
                    continue
                }

                val screenPY = toScreenY(mathY)

                // Limit vertical drawing coordinates slightly outside visible height
                // to prevent coordinate wrapping artifacts
                if (!screenPY.isFinite() || screenPY < -200 || screenPY > h + 200) {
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
        if (f1 != null) drawMathPath(f1, Color(0xFFE63B2E), path1) // Bauhaus primary red
        if (f2 != null) drawMathPath(f2, Color(0xFF0055FF), path2) // Bauhaus primary blue
        if (f3 != null) drawMathPath(f3, Color(0xFFFFCC00), path3) // Bauhaus primary yellow

        // 5. Draw Roots and Intersections
        fun drawRoots(f: ((Double) -> Double), color: Color) {
            var prevX = Double.NaN
            var prevY = Double.NaN
            for (screenPX in 0..w.toInt() step 5) {
                val mathX = xMin + (screenPX.toDouble() / w.toDouble()) * (xMax - xMin)
                val mathY = try { f(mathX) } catch (e: Throwable) { Double.NaN }
                if (!mathY.isNaN() && !mathY.isInfinite() && !prevY.isNaN()) {
                    if ((prevY > 0 && mathY <= 0) || (prevY < 0 && mathY >= 0)) {
                        // linear interpolation to find exact crossing
                        val rootX = prevX - prevY * (mathX - prevX) / (mathY - prevY)
                        if (rootX.isFinite()) {
                            val cx = toScreenX(rootX)
                            val cy = toScreenY(0.0)
                            if (cx.isFinite() && cy.isFinite()) {
                                drawCircle(color = color, radius = 6f, center = Offset(cx, cy))
                                drawContext.canvas.nativeCanvas.drawText("(${String.format(java.util.Locale.US, "%.2f", rootX)}, 0)", cx + 10f, cy - 10f, textPaint)
                            }
                        }
                    }
                }
                prevX = mathX
                prevY = mathY
            }
        }

        fun drawIntersections(fA: ((Double) -> Double), fB: ((Double) -> Double), color: Color) {
            var prevX = Double.NaN
            var prevDiff = Double.NaN
            for (screenPX in 0..w.toInt() step 5) {
                val mathX = xMin + (screenPX.toDouble() / w.toDouble()) * (xMax - xMin)
                val diff = try { fA(mathX) - fB(mathX) } catch (e: Throwable) { Double.NaN }
                if (!diff.isNaN() && !diff.isInfinite() && !prevDiff.isNaN()) {
                    if ((prevDiff > 0 && diff <= 0) || (prevDiff < 0 && diff >= 0)) {
                        val intersectX = prevX - prevDiff * (mathX - prevX) / (diff - prevDiff)
                        if (intersectX.isFinite()) {
                            val intersectY = try { fA(intersectX) } catch(e: Throwable) { Double.NaN }
                            if (intersectY.isFinite()) {
                                val cx = toScreenX(intersectX)
                                val cy = toScreenY(intersectY)
                                if (cx.isFinite() && cy.isFinite()) {
                                    drawCircle(color = color, radius = 8f, center = Offset(cx, cy))
                                    drawContext.canvas.nativeCanvas.drawText("(${String.format(java.util.Locale.US, "%.2f", intersectX)}, ${String.format(java.util.Locale.US, "%.2f", intersectY)})", cx + 10f, cy - 10f, textPaint)
                                }
                            }
                        }
                    }
                }
                prevX = mathX
                prevDiff = diff
            }
        }

        if (f1 != null) drawRoots(f1, Color(0xFFE63B2E))
        if (f2 != null) drawRoots(f2, Color(0xFF0055FF))
        if (f3 != null) drawRoots(f3, Color(0xFFFFCC00))
        
        if (f1 != null && f2 != null) drawIntersections(f1, f2, Color(0xFF8A2BE2))
        if (f1 != null && f3 != null) drawIntersections(f1, f3, Color(0xFF00FA9A))
        if (f2 != null && f3 != null) drawIntersections(f2, f3, Color(0xFFFF1493))
    }
}
