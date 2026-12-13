package com.chatback.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val backgroundColor = Color.rgb(5, 8, 7)
    private val surfaceColor = Color.rgb(16, 25, 22)
    private val accent = Color.rgb(0, 214, 143)
    private val accentSoft = Color.rgb(128, 255, 208)
    private val primaryText = Color.rgb(240, 248, 244)
    private val secondaryText = Color.rgb(151, 170, 160)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = 0
        showWelcome()
    }

    private fun screen(): LinearLayout {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(backgroundColor)
            isFillViewport = true
            clipToPadding = false
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(26), dp(24), dp(26), dp(28))
        }
        scroll.addView(content)
        setContentView(scroll)
        return content
    }

    private fun showWelcome() {
        val page = screen()
        page.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        brand(page)
        text(page, "Connect Beyond", 17, accentSoft, false, 18)
        text(page, "Your people.\nYour conversations.", 30, primaryText, true, 14)
        text(page, "A calmer space to talk, share and build communities.", 14, secondaryText, false, 30)
        val card = card(page)
        text(card, "A NEW WAY TO STAY CLOSE", 11, accent, true, 12)
        text(card, "Everything starts with a conversation.", 16, primaryText, true, 8)
        text(card, "Private chats, groups and communities are on the way.", 13, secondaryText, false, 18)
        action(page, "Create account", true) { showRegister() }
        action(page, "Log in", false) { showLogin() }
        text(page, "CHATBACK  ·  ANDROID PREVIEW 0.1.0", 10, secondaryText, false, 8)
        page.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
    }

    private fun showRegister() {
        val page = screen()
        back(page)
        brand(page)
        text(page, "Create your account", 26, primaryText, true, 7)
        text(page, "Your CHATBACK identity starts here.", 14, secondaryText, false, 22)

        val name = field(page, "Display name", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val username = field(page, "@username", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_NORMAL)
        val email = field(page, "Email address", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val password = field(page, "Password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val confirm = field(page, "Confirm password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)

        action(page, "Create account", true) {
            val cleanName = name.text.toString().trim()
            val cleanUser = username.text.toString().trim().removePrefix("@")
            val cleanEmail = email.text.toString().trim()
            val pass = password.text.toString()
            val confirmPass = confirm.text.toString()

            when {
                cleanName.isEmpty() || cleanUser.isEmpty() || cleanEmail.isEmpty() || pass.isEmpty() || confirmPass.isEmpty() ->
                    toast("Please complete every field.")
                cleanUser.length < 3 || !cleanUser.matches(Regex("[A-Za-z0-9_]+")) ->
                    toast("Username must be 3+ characters: letters, numbers or _.")
                !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                    toast("Enter a valid email address.")
                pass.length < 8 ->
                    toast("Password must be at least 8 characters.")
                pass != confirmPass ->
                    toast("Passwords do not match.")
                else -> toast("Looks good. Secure account creation will be enabled when the CHATBACK server is connected.")
            }
        }
        action(page, "Already have an account? Log in", false) { showLogin() }
        text(page, "By continuing, you agree to use CHATBACK respectfully.", 11, secondaryText, false, 8)
    }

    private fun showLogin() {
        val page = screen()
        back(page)
        brand(page)
        text(page, "Welcome back", 27, primaryText, true, 7)
        text(page, "Pick up where your conversations left off.", 14, secondaryText, false, 24)
        val identity = field(page, "Email or @username", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_NORMAL)
        val password = field(page, "Password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        action(page, "Log in", true) {
            if (identity.text.isNullOrBlank() || password.text.isNullOrBlank()) {
                toast("Enter your email or username and password.")
            } else {
                toast("Login will be available after secure CHATBACK authentication is connected.")
            }
        }
        action(page, "New to CHATBACK? Create account", false) { showRegister() }
    }

    private fun brand(parent: LinearLayout) {
        val mark = TextView(this).apply {
            text = "C"
            textSize = 27f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(backgroundColor)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(accent, accentSoft)
            ).apply { cornerRadius = dp(19).toFloat() }
        }
        parent.addView(mark, LinearLayout.LayoutParams(dp(62), dp(62)).apply {
            bottomMargin = dp(15)
        })
        text(parent, "CHATBACK", 28, accent, true, 3)
        text(parent, "CONNECT BEYOND", 10, accentSoft, true, 28)
    }

    private fun card(parent: LinearLayout): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(surfaceColor, 18)
        }
        parent.addView(box, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(22)
        })
        return box
    }

    private fun back(parent: LinearLayout) {
        val button = TextView(this).apply {
            text = "←  Back"
            textSize = 14f
            setTextColor(accentSoft)
            setPadding(0, dp(8), 0, dp(18))
            setOnClickListener { showWelcome() }
        }
        parent.addView(button, LinearLayout.LayoutParams(-1, -2))
    }

    private fun field(parent: LinearLayout, hintText: String, type: Int): EditText {
        val input = EditText(this).apply {
            hint = hintText
            inputType = type
            textSize = 15f
            setTextColor(primaryText)
            setHintTextColor(secondaryText)
            isSingleLine = true
            background = rounded(surfaceColor, 13)
            setPadding(dp(16), dp(13), dp(16), dp(13))
        }
        parent.addView(input, LinearLayout.LayoutParams(-1, dp(56)).apply {
            bottomMargin = dp(12)
        })
        return input
    }

    private fun action(parent: LinearLayout, label: String, primary: Boolean, onTap: () -> Unit) {
        val button = Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setTextColor(if (primary) backgroundColor else accentSoft)
            background = rounded(if (primary) accent else surfaceColor, 14)
            stateListAnimator = null
            setOnClickListener { onTap() }
        }
        parent.addView(button, LinearLayout.LayoutParams(-1, dp(54)).apply {
            bottomMargin = dp(12)
        })
    }

    private fun text(parent: LinearLayout, value: String, size: Int, color: Int, bold: Boolean, bottom: Int) {
        val label = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        parent.addView(label, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(bottom)
        })
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
