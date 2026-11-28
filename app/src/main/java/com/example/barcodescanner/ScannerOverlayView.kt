package com.example.barcodescanner

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

/**
 * Custom view that draws the scanner overlay with animated scanning line
 * and corner brackets around the scan area.
 */
class ScannerOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = ContextCompat.getColor(context, R.color.scanner_frame)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val cornerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = ContextCompat.getColor(context, R.color.scanner_corner)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.scanner_line)
    }

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.scanner_background)
    }

    private val cornerSize = 40f
    private val cornerLength = 60f
    private var scanLinePosition = 0f
    private var scanAreaRect: RectF? = null
    private var animator: ValueAnimator? = null
    private var isAnimating = false

    init {
        setWillNotDraw(false)
        startAnimation()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        calculateScanArea(w, h)
    }

    private fun calculateScanArea(width: Int, height: Int) {
        // Scan area is centered, 80% of screen width, aspect ratio 1:1 for square codes
        // or wider for linear barcodes
        val scanWidth = (width * 0.85f).toInt()
        val scanHeight = (scanWidth * 0.6f).toInt() // Slightly taller for linear barcodes

        val left = (width - scanWidth) / 2f
        val top = (height - scanHeight) / 2f
        val right = left + scanWidth
        val bottom = top + scanHeight

        scanAreaRect = RectF(left, top, right, bottom)
        scanLinePosition = top
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val scanRect = scanAreaRect ?: return
        val width = width.toFloat()
        val height = height.toFloat()

        // Draw dark background with transparent scan area hole
        val backgroundPath = Path().apply {
            addRect(0f, 0f, width, height, Path.Direction.CW)
            addRect(scanRect, Path.Direction.CCW) // Cut out the scan area
        }
        canvas.drawPath(backgroundPath, backgroundPaint)

        // Draw frame around scan area
        canvas.drawRoundRect(scanRect, 12f, 12f, framePaint)

        // Draw corner brackets
        drawCorners(canvas, scanRect)

        // Draw animated scanning line
        if (isAnimating) {
            val lineTop = scanLinePosition
            val lineBottom = lineTop + 4f // Line thickness
            val lineLeft = scanRect.left + 20f
            val lineRight = scanRect.right - 20f

            val lineRect = RectF(lineLeft, lineTop, lineRight, lineBottom)
            canvas.drawRoundRect(lineRect, 2f, 2f, linePaint)
        }
    }

    private fun drawCorners(canvas: Canvas, rect: RectF) {
        val left = rect.left; val top = rect.top; val right = rect.right; val bottom = rect.bottom
        val length = cornerLength

        // Top-left
        drawCorner(canvas, left, top, 1f, 1f, length)
        // Top-right
        drawCorner(canvas, right, top, -1f, 1f, length)
        // Bottom-left
        drawCorner(canvas, left, bottom, 1f, -1f, length)
        // Bottom-right
        drawCorner(canvas, right, bottom, -1f, -1f, length)
    }

    private fun drawCorner(
        canvas: Canvas,
        x: Float, y: Float,
        xDir: Float, yDir: Float,
        length: Float
    ) {
        val path = Path().apply {
            moveTo(x, y)
            lineTo(x + xDir * length, y)
            moveTo(x, y)
            lineTo(x, y + yDir * length)
        }
        canvas.drawPath(path, cornerPaint)
    }

    private fun startAnimation() {
        val scanRect = scanAreaRect ?: return

        animator = ValueAnimator.ofFloat(scanRect.top, scanRect.bottom - 4f).apply {
            duration = 2000
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            addUpdateListener { animation ->
                scanLinePosition = animation.animatedValue as Float
                invalidate()
            }
            start()
        }
        isAnimating = true
    }

    fun stopAnimation() {
        animator?.cancel()
        isAnimating = false
    }

    fun resumeAnimation() {
        if (!isAnimating) {
            startAnimation()
        }
    }

    fun getScanAreaRect(): Rect? {
        return scanAreaRect?.let { Rect(it.left.toInt(), it.top.toInt(), it.right.toInt(), it.bottom.toInt()) }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }
}
