package com.zero.panel

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Switch
import android.widget.FrameLayout
import android.widget.Toast
import kotlin.math.*

class MainActivity : Activity() {
    private lateinit var arena: TrainingArena
    private lateinit var status: TextView
    private var score = 0
    private var round = 1
    private var autoAim = false
    private var wallVision = false
    private var bunnyCoach = false
    private var autoRound = false
    private var penetrationDemo = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 18, 20, 16)
            setBackgroundColor(Color.rgb(16, 17, 22))
        }
        val title = TextView(this).apply {
            text = "ZERO PANEL"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            letterSpacing = 0.14f
        }
        page.addView(title, LinearLayout.LayoutParams(-1, 48))
        val subtitle = TextView(this).apply {
            text = "STANDALONE TRAINING SIMULATOR"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 75, 96))
        }
        page.addView(subtitle, LinearLayout.LayoutParams(-1, 24))

        status = TextView(this).apply {
            text = "ROUND 1     SCORE 0"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 10)
        }
        page.addView(status)

        arena = TrainingArena(
            onHit = {
                score++
                updateStatus()
                if (score % 5 == 0) {
                    round++
                    updateStatus()
                }
            },
            getOptions = { Options(wallVision, autoAim, penetrationDemo) }
        )
        page.addView(arena, LinearLayout.LayoutParams(-1, 0, 1f))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 8, 4, 0)
        }
        addToggle(controls, "Wall vision — подсветка целей в симуляторе") { wallVision = it; arena.invalidate() }
        addToggle(controls, "Aim assist — помощь при наведении в симуляторе") { autoAim = it; arena.invalidate() }
        addToggle(controls, "Bunnyhop coach — ритм прыжков") { bunnyCoach = it; arena.setBunnyCoach(it) }
        addToggle(controls, "Auto round — автозавершение раунда здесь") { autoRound = it; arena.setAutoRound(it) }
        addToggle(controls, "Wall penetration — учебная демонстрация") { penetrationDemo = it; arena.invalidate() }
        page.addView(controls)

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val reset = Button(this).apply {
            text = "RESET"
            setOnClickListener {
                score = 0; round = 1
                arena.reset()
                updateStatus()
            }
        }
        val next = Button(this).apply {
            text = "NEW TARGETS"
            setOnClickListener { arena.spawnTargets() }
        }
        buttons.addView(reset, LinearLayout.LayoutParams(0, 48, 1f))
        buttons.addView(next, LinearLayout.LayoutParams(0, 48, 1f))
        page.addView(buttons)

        val note = TextView(this).apply {
            text = "Работает только внутри тренировочной сцены. Не подключается к Standoff 2."
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(150, 153, 165))
            setPadding(4, 8, 4, 0)
        }
        page.addView(note)

        val scroll = ScrollView(this).apply { addView(page) }
        setContentView(scroll)
    }

    private fun addToggle(parent: LinearLayout, label: String, changed: (Boolean) -> Unit) {
        val toggle = Switch(this).apply {
            text = label
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(2, 5, 2, 5)
            setOnCheckedChangeListener { _, checked -> changed(checked) }
        }
        parent.addView(toggle, LinearLayout.LayoutParams(-1, 42))
    }

    private fun updateStatus() {
        status.text = "ROUND $round     SCORE $score"
    }
}

private data class Options(
    val wallVision: Boolean,
    val aimAssist: Boolean,
    val penetration: Boolean
)

private data class Target(var x: Float, var y: Float, var r: Float, var phase: Float)

private class TrainingArena(
    context: android.content.Context,
    private val onHit: () -> Unit,
    private val getOptions: () -> Options
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val targets = mutableListOf<Target>()
    private var bunnyCoach = false
    private var autoRound = false
    private var ticks = 0
    private var lastAutoHit = 0L

    init {
        isClickable = true
        spawnTargets()
    }

    fun setBunnyCoach(enabled: Boolean) {
        bunnyCoach = enabled
        invalidate()
    }

    fun setAutoRound(enabled: Boolean) {
        autoRound = enabled
        invalidate()
    }

    fun reset() {
        ticks = 0
        spawnTargets()
    }

    fun spawnTargets() {
        targets.clear()
        targets.add(Target(0.25f, 0.30f, 23f, 0.0f))
        targets.add(Target(0.70f, 0.42f, 19f, 1.4f))
        targets.add(Target(0.48f, 0.68f, 21f, 2.6f))
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawColor(Color.rgb(24, 27, 35))

        paint.color = Color.rgb(38, 43, 54)
        paint.strokeWidth = 2f
        for (i in 1..4) canvas.drawLine(0f, h * i / 5f, w, h * i / 5f, paint)
        for (i in 1..5) canvas.drawLine(w * i / 6f, 0f, w * i / 6f, h, paint)

        // Decorative barrier used only by the local penetration lesson.
        paint.color = Color.rgb(75, 82, 98)
        canvas.drawRoundRect(w * .39f, h * .38f, w * .61f, h * .49f, 8f, 8f, paint)
        paint.color = Color.LTGRAY
        paint.textSize = 11f
        canvas.drawText("TRAINING WALL", w * .405f, h * .455f, paint)

        val opts = getOptions()
        val now = System.currentTimeMillis()
        targets.forEachIndexed { index, target ->
            target.phase += 0.018f
            val tx = target.x * w + sin(target.phase) * 13f
            val ty = target.y * h + cos(target.phase * .7f) * 9f
            val behindWall = tx > w * .39f && tx < w * .61f && ty > h * .30f && ty < h * .60f

            if (opts.wallVision) {
                paint.color = Color.argb(55, 255, 65, 85)
                canvas.drawCircle(tx, ty, target.r + 13f, paint)
            }
            paint.color = if (behindWall && !opts.penetration) Color.GRAY else Color.rgb(255, 75, 96)
            canvas.drawCircle(tx, ty, target.r, paint)
            paint.color = Color.WHITE
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            canvas.drawCircle(tx, ty, target.r, paint)
            paint.style = Paint.Style.FILL
            canvas.drawLine(tx - target.r * .55f, ty, tx + target.r * .55f, ty, paint)
            canvas.drawLine(tx, ty - target.r * .55f, tx, ty + target.r * .55f, paint)

            if (opts.aimAssist) {
                paint.color = Color.rgb(255, 210, 90)
                paint.style = Paint.Style.STROKE
                canvas.drawCircle(tx, ty, target.r + 7f, paint)
                paint.style = Paint.Style.FILL
            }
            if (opts.penetration && behindWall) {
                paint.color = Color.rgb(255, 210, 90)
                paint.textSize = 10f
                canvas.drawText("PENETRATION DEMO", tx - 42f, ty - target.r - 9f, paint)
            }
        }

        paint.color = Color.WHITE
        paint.textSize = 12f
        canvas.drawText("TAP TARGETS TO SCORE", 14f, 22f, paint)
        if (bunnyCoach) {
            val pulse = abs(sin(now / 180.0)).toFloat()
            paint.color = Color.rgb(80, 220, 170)
            canvas.drawRoundRect(14f, h - 30f, 14f + 100f * pulse, h - 18f, 6f, 6f, paint)
            paint.color = Color.WHITE
            canvas.drawText("JUMP RHYTHM", 122f, h - 18f, paint)
        }
        if (autoRound && now - lastAutoHit > 1800) {
            lastAutoHit = now
            onHit()
        }
        postInvalidateDelayed(33)
    }

    override fun onTouchEvent(event: android.view.MotionEvent): Boolean {
        if (event.action == android.view.MotionEvent.ACTION_DOWN) {
            val w = width.toFloat()
            val h = height.toFloat()
            val opts = getOptions()
            val hit = targets.indexOfFirst { target ->
                val tx = target.x * w + sin(target.phase) * 13f
                val ty = target.y * h + cos(target.phase * .7f) * 9f
                hypot(event.x - tx, event.y - ty) <= target.r + if (opts.aimAssist) 18f else 0f
            }
            if (hit >= 0) {
                targets.removeAt(hit)
                onHit()
                if (targets.isEmpty()) spawnTargets()
                invalidate()
            }
            return true
        }
        return true
    }
}
