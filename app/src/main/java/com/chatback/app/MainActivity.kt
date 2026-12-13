package com.chatback.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(5, 8, 7)
    private val panel = Color.rgb(16, 25, 22)
    private val green = Color.rgb(0, 214, 143)
    private val soft = Color.rgb(128, 255, 208)
    private val white = Color.rgb(240, 248, 244)
    private val muted = Color.rgb(151, 170, 160)
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showWelcome()
    }

    private fun baseScreen(): LinearLayout {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(36), dp(28), dp(32))
        }
        scroll.addView(root)
        setContentView(scroll)
        return root
    }

    private fun showWelcome() {
        val layout = baseScreen()
        val spacer = View(this)
        layout.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))
        addBrand(layout)
        text(layout, "Connect Beyond", 17, soft, false, 18)
        text(layout, "Your conversations.\nYour community. One place.", 27, white, true, 34)
        text(layout, "A fresh space to connect with the people who matter.", 14, muted, false, 28)
        action(layout, "Create account") { showRegister() }
        action(layout, "Log in", false) { showLogin() }
        text(layout, "CHATBACK  •  VERSION 0.1.0", 11, muted, false, 12)
        layout.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
    }

    private fun showRegister() {
        val layout = baseScreen()
        addBack(layout)
        addBrand(layout)
        text(layout, "Create your account", 25, white, true, 8)
        text(layout, "Join CHATBACK and connect beyond.", 14, muted, false, 22)
        val displayName = field(layout, "Display name")
        val username = field(layout, "@username")
        val email = field(layout, "Email address")
        val password = field(layout, "Password", true)
        val confirm = field(layout, "Confirm password", true)
        action(layout, "Create account") {
            val values = listOf(displayName, username, email, password, confirm)
            if (values.any { it.text.isNullOrBlank() }) {
                message(layout, "Please complete all fields.")
            } else if (password.text.toString() != confirm.text.toString()) {
                message(layout, "Passwords do not match.")
            } else {
                message(layout, "Account setup UI is ready. Secure sign-up will be connected to the CHATBACK backend next.")
            }
        }
        action(layout, "Already have an account? Log in", false) { showLogin() }
    }

    private fun showLogin() {
        val layout = baseScreen()
        addBack(layout)
        addBrand(layout)
        text(layout, "Welcome back", 25, white, true, 8)
        text(layout, "Log in to continue to CHATBACK.", 14, muted, false, 22)
        val identity = field(layout, "Email or username")
        val password = field(layout, "Password", true)
        action(layout, "Log in") {
            if (identity.text.isNullOrBlank() || password.text.isNullOrBlank()) {
                message(layout, "Enter your email or username and password.")
            } else {
                message(layout, "Login UI is ready. Authentication will be connected to the CHATBACK backend next.")
            }
        }
        action(layout, "New to CHATBACK? Create account", false) { showRegister() }
    }

    private fun addBrand(layout: LinearLayout) {
        text(layout, "CHATBACK", 30, green, true, 4)
        text(layout, "CONNECT BEYOND", 11, soft, true, 34)
    }

    private fun addBack(layout: LinearLayout) {
        action(layout, "← Back", false) { showWelcome() }
    }

    private fun field(layout: LinearLayout, hint: String, secret: Boolean = false): EditText {
        val edit = EditText(this).apply {
            this.hint = hint
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 15f
            singleLine = true
            if (secret) inputType = 129
            background = rounded(panel, 14)
            setPadding(dp(16), dp(13), dp(16), dp(13))
        }
        layout.addView(edit, LinearLayout.LayoutParams(-1, dp(54)).apply {
            bottomMargin = dp(12)
        })
        return edit
    }

    private fun action(layout: LinearLayout, label: String, primary: Boolean = true, click: () -> Unit) {
        val button = Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(if (primary) bg else soft)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(if (primary) green else panel, 14)
            setOnClickListener { click() }
        }
        layout.addView(button, LinearLayout.LayoutParams(-1, dp(52)).apply {
            bottomMargin = dp(12)
        })
    }

    private fun text(layout: LinearLayout, value: String, size: Int, color: Int, bold: Boolean, bottom: Int) {
        val view = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        layout.addView(view, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(bottom)
        })
    }

    private fun message(layout: LinearLayout, value: String) {
        text(layout, value, 13, soft, false, 12)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
