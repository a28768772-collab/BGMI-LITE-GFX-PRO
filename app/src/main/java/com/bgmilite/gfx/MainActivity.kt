package com.bgmilite.gfx

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.View
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(7, 11, 20)
    private val blue = Color.rgb(0, 190, 255)

    private lateinit var preview: AimPreview
    private lateinit var shape: Spinner
    private lateinit var color: Spinner
    private lateinit var size: SeekBar
    private lateinit var x: SeekBar
    private lateinit var y: SeekBar

    private lateinit var graphics: Spinner
    private lateinit var fps: Spinner
    private lateinit var camera: SeekBar
    private lateinit var ads: SeekBar
    private lateinit var gyro: SeekBar

    private val prefs by lazy {
        getSharedPreferences("gfx_settings", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(18, 20, 18, 25)
        scroll.addView(root)

        val title = TextView(this)
        title.text = "BGMI LITE GFX PRO"
        title.textSize = 25f
        title.setTextColor(blue)
        title.gravity = Gravity.CENTER
        root.addView(title)

        val sub = TextView(this)
        sub.text = "NO LAG EDITION • VERSION 2.0"
        sub.textSize = 12f
        sub.setTextColor(Color.LTGRAY)
        sub.gravity = Gravity.CENTER
        root.addView(sub)

        section(root, "GRAPHICS & FPS")

        graphics = addSpinner(
            root, listOf("Smooth", "Balanced", "HD", "HDR")
        )

        fps = addSpinner(
            root, listOf("30 FPS", "40 FPS", "60 FPS", "90 FPS")
        )

        section(root, "SENSITIVITY SETTINGS")

        camera = addSlider(root, "Camera Sensitivity")
        ads = addSlider(root, "ADS Sensitivity")
        gyro = addSlider(root, "Gyroscope Sensitivity")

        section(root, "CUSTOM AIM DOT PREVIEW")

        shape = addSpinner(
            root, listOf("Dot", "Circle", "Square", "Plus", "Cross")
        )

        color = addSpinner(
            root, listOf("Dark Red", "Red", "Blue", "Green", "White", "Yellow")
        )

        preview = AimPreview(this)
        preview.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 220
        )
        root.addView(preview)

        size = addSlider(root, "Dot Size")
        size.progress = 35

        x = addSlider(root, "Horizontal Position")
        x.progress = 50

        y = addSlider(root, "Vertical Position")
        y.progress = 50

        shape.onItemSelectedListener = selected {
            preview.shape = it
            preview.invalidate()
        }

        color.onItemSelectedListener = selected {
            preview.dotColor = when (it) {
                "Dark Red" -> Color.rgb(120, 0, 0)
                "Red" -> Color.RED
                "Blue" -> Color.BLUE
                "Green" -> Color.GREEN
                "White" -> Color.WHITE
                else -> Color.YELLOW
            }
            preview.invalidate()
        }

        size.setOnSeekBarChangeListener(changed {
            preview.dotSize = it + 5f
            preview.invalidate()
        })

        x.setOnSeekBarChangeListener(changed {
            preview.posX = it / 100f
            preview.invalidate()
        })

        y.setOnSeekBarChangeListener(changed {
            preview.posY = it / 100f
            preview.invalidate()
        })

        section(root, "SAVE SETTINGS")

        val save = addButton(root, "SAVE SETTINGS")
        save.setOnClickListener {
            prefs.edit()
                .putInt("graphics", graphics.selectedItemPosition)
                .putInt("fps", fps.selectedItemPosition)
                .putInt("camera", camera.progress)
                .putInt("ads", ads.progress)
                .putInt("gyro", gyro.progress)
                .putInt("shape", shape.selectedItemPosition)
                .putInt("color", color.selectedItemPosition)
                .putInt("size", size.progress)
                .putInt("x", x.progress)
                .putInt("y", y.progress)
                .apply()

            Toast.makeText(this, "Settings Saved!", Toast.LENGTH_SHORT).show()
        }

        val load = addButton(root, "LOAD SAVED SETTINGS")
        load.setOnClickListener {
            graphics.setSelection(prefs.getInt("graphics", 0))
            fps.setSelection(prefs.getInt("fps", 2))
            camera.progress = prefs.getInt("camera", 50)
            ads.progress = prefs.getInt("ads", 50)
            gyro.progress = prefs.getInt("gyro", 50)
            shape.setSelection(prefs.getInt("shape", 0))
            color.setSelection(prefs.getInt("color", 0))
            size.progress = prefs.getInt("size", 35)
            x.progress = prefs.getInt("x", 50)
            y.progress = prefs.getInt("y", 50)

            Toast.makeText(this, "Settings Loaded!", Toast.LENGTH_SHORT).show()
        }

        val note = TextView(this)
        note.text =
            "These settings are saved inside this app. " +
            "The aim dot is only an in-app preview. " +
            "This app does not modify BGMI files or guarantee FPS."
        note.setTextColor(Color.LTGRAY)
        note.textSize = 12f
        note.setPadding(5, 20, 5, 5)
        root.addView(note)

        setContentView(scroll)
    }

    private fun section(root: LinearLayout, text: String) {
        val t = TextView(this)
        t.text = text
        t.textSize = 16f
        t.setTextColor(blue)
        t.setPadding(4, 22, 4, 10)
        root.addView(t)
    }

    private fun addSpinner(
        root: LinearLayout,
        values: List<String>
    ): Spinner {
        val s = Spinner(this)
        s.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            values
        )
        root.addView(s)
        return s
    }

    private fun addSlider(
        root: LinearLayout,
        label: String
    ): SeekBar {
        val t = TextView(this)
        t.text = label
        t.setTextColor(Color.WHITE)
        t.textSize = 14f
        t.setPadding(4, 12, 4, 0)
        root.addView(t)

        val s = SeekBar(this)
        s.max = 100
        s.progress = 50
        root.addView(s)
        return s
    }

    private fun addButton(
        root: LinearLayout,
        text: String
    ): Button {
        val b = Button(this)
        b.text = text
        b.setTextColor(Color.WHITE)
        b.setBackgroundColor(Color.rgb(0, 105, 170))
        root.addView(b)
        return b
    }

    private fun selected(
        action: (String) -> Unit
    ): AdapterView.OnItemSelectedListener {
        return object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) {}

            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                action(parent?.selectedItem?.toString() ?: "")
            }
        }
    }

    private fun changed(
        action: (Int) -> Unit
    ): SeekBar.OnSeekBarChangeListener {
        return object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                action(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }
    }
}

class AimPreview(context: android.content.Context) : View(context) {

    var shape = "Dot"
    var dotColor = Color.RED
    var dotSize = 35f
    var posX = 0.5f
    var posY = 0.5f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width * posX
        val cy = height * posY
        val r = dotSize.coerceIn(5f, 100f)

        paint.color = dotColor
        paint.strokeWidth = 4f
        paint.style = Paint.Style.STROKE

        when (shape) {
            "Dot" -> {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, r / 5f, paint)
            }

            "Circle" -> canvas.drawCircle(cx, cy, r, paint)

            "Square" -> canvas.drawRect(
                cx - r, cy - r, cx + r, cy + r, paint
            )

            "Plus" -> {
                canvas.drawLine(cx - r, cy, cx + r, cy, paint)
                canvas.drawLine(cx, cy - r, cx, cy + r, paint)
            }

            "Cross" -> {
                canvas.drawLine(
                    cx - r, cy - r, cx + r, cy + r, paint
                )
                canvas.drawLine(
                    cx - r, cy + r, cx + r, cy - r, paint
                )
            }
        }
    }
}
