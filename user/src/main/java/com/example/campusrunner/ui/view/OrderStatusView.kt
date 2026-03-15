package com.example.campusrunner.ui.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.campusrunner.R
import com.example.campusrunner.util.dp
import androidx.core.graphics.toColorInt
import androidx.core.graphics.createBitmap

class OrderStatusView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var steps = mutableListOf<StepItem>()

    // --- 尺寸配置 ---
    private val circleRadius = 14.dp.toFloat() // 节点半径 (变大)
    private val strokeWidth = 2.dp.toFloat()   // 边框宽度
    private val lineHeight = 8.dp.toFloat()    // 进度条高度 (变粗)
    private val textMarginTop = 8.dp.toFloat()
    private val timeMarginTop = 4.dp.toFloat()
    private val sidePadding = 40.dp.toFloat()  // 左右内边距

    private var isChainFailed = false

    // --- 颜色配置 ---
    private val colorBlue = "#FF228AD6".toColorInt()
    private val colorRed = "#FFFF5252".toColorInt()
    private val colorGray = "#FFEEEEEE".toColorInt() // 未完成填充色
    private val colorBorder = "#FFDDDDDD".toColorInt() // 未完成边框
    private val colorTextMain = "#FF333333".toColorInt()
    private val colorTextSub = "#FF999999".toColorInt()

    // --- 画笔 ---
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

    // --- 图标资源 (懒加载，支持 Vector) ---
    private val iconCheck by lazy { getBitmap(R.drawable.ic_hook) } // 白色钩
    private val iconCross by lazy { getBitmap(R.drawable.ic_cross) } // 白色叉

    /**
     * 设置数据
     * @param originalSteps 原始的正常流程节点 (如: 提交, 接单, 完成)
     * @param cancelInfo 如果有取消，传入取消的时间。null 表示没取消。
     * @param cancelIndex 取消发生在第几个节点之后 (例如在接单(1)之后取消，传 1)
     */
    fun setSteps(
        originalSteps: List<StepItem>,
    ) {
        this.steps.clear()
        this.steps.addAll(originalSteps)
        isChainFailed = this.steps.any { it.state == StepState.REJECTED }

        requestLayout()
        invalidate()
    }

    // 测量高度 (wrap_content 支持)
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        // 高度 = 上文字高度 + 圆圈直径 + 下文字高度 + Padding
        // 这里简单估算：圆心上方预留 30dp，下方预留 50dp
        val desiredHeight = 100.dp
        setMeasuredDimension(width, desiredHeight)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (steps.isEmpty()) return

        val w = width.toFloat()
        val centerY = height / 2f

        // 计算间距
        val availableWidth = w - sidePadding * 2
        val stepDistance = if (steps.size > 1) availableWidth / (steps.size - 1) else 0f

        // 1. 绘制连线 (分段画)
        for (i in 0 until steps.size - 1) {
            val startX = sidePadding + i * stepDistance
            val endX = sidePadding + (i + 1) * stepDistance

            val current = steps[i]

            // 决定线的颜色
            paint.style = Paint.Style.FILL
            paint.color = if (current.state == StepState.COMPLETED) colorBlue else colorGray

            // 画粗线 (RectF)
            canvas.drawRect(startX, centerY - lineHeight / 2, endX, centerY + lineHeight / 2, paint)
        }

        // 2. 绘制节点
        for (i in steps.indices) {
            // A. 绘制圆圈背景
            paint.style = Paint.Style.FILL
            for (i in steps.indices) {
                val cx = sidePadding + i * stepDistance
                val item = steps[i]

                // A. 画圆圈背景
                paint.style = Paint.Style.FILL
                val icon: Bitmap?

                when (item.state) {
                    StepState.COMPLETED -> {
                        paint.color = colorBlue
                        icon = iconCheck
                    }

                    StepState.REJECTED -> {
                        paint.color = colorRed
                        icon = iconCross
                    }

                    StepState.TODO -> {
                        paint.color = colorGray // 灰底
                        // 判断图标：如果整条链挂了，后面全是叉；否则是钩
                        icon = if (isChainFailed) iconCross else iconCheck
                    }
                }
                canvas.drawCircle(cx, centerY, circleRadius, paint)
                drawIcon(canvas, icon, cx, centerY)

                // B. 绘制文字 (上方：名称)
                textPaint.textSize = 13.dp.toFloat()
                textPaint.color = if (item.state == StepState.TODO) colorTextSub else colorTextMain
                textPaint.typeface =
                    if (item.state == StepState.TODO) null else Typeface.DEFAULT_BOLD

                // 计算文字高度基线
                val fontMetrics = textPaint.fontMetrics
                val textY = centerY - circleRadius - textMarginTop
                canvas.drawText(item.name, cx, textY, textPaint)

                // C. 绘制时间 (下方)
                // C. 画时间 (核心修改：两行)
                if (!item.time.isNullOrEmpty()) {
                    drawTwoLineTime(
                        canvas,
                        item.time,
                        cx,
                        centerY + circleRadius + timeMarginTop + 10.dp
                    )
                }
            }
        }
    }

    private fun drawIcon(canvas: Canvas, bitmap: Bitmap?, cx: Float, cy: Float) {
        if (bitmap == null) return
        val size = (circleRadius * 1.2f).toInt() // 图标稍微大一点点
        val dst = RectF(cx - size / 2, cy - size / 2, cx + size / 2, cy + size / 2)
        canvas.drawBitmap(bitmap, null, dst, null)
    }

    // 辅助：Vector 转 Bitmap
    private fun getBitmap(resId: Int): Bitmap? {
        val drawable = ContextCompat.getDrawable(context, resId) ?: return null
        val bitmap =
            createBitmap(
                drawable.intrinsicWidth,
                drawable.intrinsicHeight,
                Bitmap.Config.ARGB_8888
            )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.setTint(Color.WHITE) // 强制变成白色图标
        drawable.draw(canvas)
        return bitmap
    }

    /**
     * 绘制两行时间
     * 输入格式：2026-03-12T12:12:12
     */
    private fun drawTwoLineTime(canvas: Canvas, timeStr: String, cx: Float, startY: Float) {
        textPaint.textSize = 10.dp.toFloat()
        textPaint.color = colorTextSub
        textPaint.typeface = Typeface.DEFAULT

        try {
            // 简单字符串分割 (最高效)
            // 也可以用 SimpleDateFormat，但既然格式固定 T 分隔，直接 split 吧
            val parts = timeStr.split(" ")
            if (parts.size >= 2) {
                val datePart = parts[0] // 2026-03-12
                // 去掉秒 (取前5个字符 HH:mm)
                val timePart = parts[1]

                // 第一行：日期
                canvas.drawText(datePart, cx, startY, textPaint)
                // 第二行：时间 (行高 14dp)
                canvas.drawText(timePart, cx, startY + 14.dp, textPaint)
            } else {
                // 格式不对直接画原始的
                canvas.drawText(timeStr, cx, startY, textPaint)
            }
        } catch (e: Exception) {
            // 容错
            canvas.drawText(timeStr, cx, startY, textPaint)
        }
    }
}

data class StepItem(
    val name: String,       // 节点名称 (如 "审核")
    val time: String? = null, // 时间 (可空)
    val state: StepState = StepState.TODO // 节点状态
)

enum class StepState {
    TODO,       // 未开始 (灰圆)
    COMPLETED,  // 已完成 (蓝钩)
    REJECTED    // 拒绝/失败 (红叉)
}