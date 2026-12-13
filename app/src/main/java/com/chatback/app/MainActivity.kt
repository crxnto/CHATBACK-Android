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
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/**
 * CHATBACK tester preview.
 * Accounts and messages are stored locally on this device only.
 * This build intentionally does not pretend to provide network messaging.
 */
class MainActivity : Activity() {
    private val backgroundColor = Color.rgb(5, 8, 7)
    private val surfaceColor = Color.rgb(16, 25, 22)
    private val accent = Color.rgb(0, 214, 143)
    private val accentSoft = Color.rgb(128, 255, 208)
    private val primaryText = Color.rgb(240, 248, 244)
    private val secondaryText = Color.rgb(151, 170, 160)
    private val prefs by lazy { getSharedPreferences("chatback_tester", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = 0
        val activeEmail = prefs.getString("active_email", null)
        if (!activeEmail.isNullOrBlank()) showHome() else showWelcome()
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
            setPadding(dp(24), dp(22), dp(24), dp(28))
        }
        scroll.addView(content, ViewGroup.LayoutParams(-1, -2))
        setContentView(scroll)
        return content
    }

    private fun showWelcome() {
        val page = screen()
        page.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        brand(page)
        text(page, "Connect Beyond", 17, accentSoft, false, 16)
        text(page, "Your people.\\nYour conversations.", 30, primaryText, true, 12)
        text(page, "A calmer space to talk, share and build communities.", 14, secondaryText, false, 24)
        val panel = card(page)
        text(panel, "CHATBACK TESTER PREVIEW", 11, accent, true, 12)
        text(panel, "Explore the first working prototype.", 17, primaryText, true, 8)
        text(panel, "Create a local test account or enter demo mode to try the app screens.", 13, secondaryText, false, 4)
        action(page, "Create account", true) { showRegister() }
        action(page, "Log in", false) { showLogin() }
        action(page, "Explore demo mode", false) { enterDemo() }
        text(page, "TEST BUILD 0.1.0  ·  LOCAL DEMO", 10, secondaryText, false, 8)
        page.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
    }

    private fun showRegister() {
        val page = screen()
        back(page)
        brand(page)
        text(page, "Create your account", 26, primaryText, true, 7)
        text(page, "This creates a test account on this device only.", 13, secondaryText, false, 20)
        val name = field(page, "Display name", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val username = field(page, "@username", InputType.TYPE_CLASS_TEXT)
        val email = field(page, "Email address", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val password = field(page, "Password (8+ characters)", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val confirm = field(page, "Confirm password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)

        action(page, "Create test account", true) {
            val cleanName = name.text.toString().trim()
            val cleanUser = username.text.toString().trim().removePrefix("@").lowercase()
            val cleanEmail = email.text.toString().trim().lowercase()
            val pass = password.text.toString()
            val confirmPass = confirm.text.toString()
            when {
                cleanName.isEmpty() || cleanUser.isEmpty() || cleanEmail.isEmpty() || pass.isEmpty() || confirmPass.isEmpty() ->
                    toast("Please complete every field.")
                cleanUser.length < 3 || !cleanUser.matches(Regex("[a-z0-9_]+")) ->
                    toast("Username must be 3+ characters: letters, numbers or _.")
                !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                    toast("Enter a valid email address.")
                pass.length < 8 -> toast("Password must be at least 8 characters.")
                pass != confirmPass -> toast("Passwords do not match.")
                prefs.contains("password_$cleanEmail") -> toast("That email already has a local test account.")
                prefs.contains("email_for_$cleanUser") -> toast("That username is already taken on this device.")
                else -> {
                    prefs.edit()
                        .putString("password_$cleanEmail", hash(pass))
                        .putString("display_$cleanEmail", cleanName)
                        .putString("username_$cleanEmail", cleanUser)
                        .putString("email_for_$cleanUser", cleanEmail)
                        .putString("active_email", cleanEmail)
                        .apply()
                    showHome()
                    toast("Local test account created. Welcome to CHATBACK!")
                }
            }
        }
        action(page, "Already registered? Log in", false) { showLogin() }
        text(page, "Use a test password only. This preview is not connected to a server.", 11, secondaryText, false, 8)
    }

    private fun showLogin() {
        val page = screen()
        back(page)
        brand(page)
        text(page, "Welcome back", 27, primaryText, true, 7)
        text(page, "Log in to your local test account.", 14, secondaryText, false, 22)
        val identity = field(page, "Email or @username", InputType.TYPE_CLASS_TEXT)
        val password = field(page, "Password", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        action(page, "Log in", true) {
            val rawIdentity = identity.text.toString().trim().removePrefix("@").lowercase()
            val email = if (rawIdentity.contains("@")) rawIdentity else prefs.getString("email_for_$rawIdentity", null)
            val enteredHash = hash(password.text.toString())
            if (email.isNullOrBlank() || prefs.getString("password_$email", null) != enteredHash) {
                toast("Account not found or password is incorrect on this device.")
            } else {
                prefs.edit().putString("active_email", email).apply()
                showHome()
            }
        }
        action(page, "New to CHATBACK? Create account", false) { showRegister() }
        text(page, "Accounts are stored locally for testing only.", 11, secondaryText, false, 8)
    }

    private fun enterDemo() {
        prefs.edit()
            .putString("active_email", "demo@chatback.local")
            .putString("display_demo@chatback.local", "Tester")
            .apply()
        showHome()
    }

    private fun showHome() {
        val page = screen()
        val email = prefs.getString("active_email", "demo@chatback.local") ?: "demo@chatback.local"
        val name = prefs.getString("display_$email", "Tester") ?: "Tester"
        rowHeader(page, "CHATBACK", "Log out") {
            prefs.edit().remove("active_email").apply()
            showWelcome()
        }
        text(page, "Good to see you, $name", 25, primaryText, true, 5, Gravity.START)
        text(page, "Your conversations start here.", 14, secondaryText, false, 18, Gravity.START)

        val notice = card(page)
        text(notice, "TEST MODE  ·  DEVICE ONLY", 11, accent, true, 8, Gravity.START)
        text(notice, "You can create accounts, log in, open chats and send messages in this preview. Messages are saved on this phone and will not sync to another tester yet.", 13, secondaryText, false, 2, Gravity.START)

        text(page, "MESSAGES", 11, accentSoft, true, 10, Gravity.START)
        conversation(page, "CHATBACK Team", "Your tester space is ready.", "team", "CB") {
            showChat("CHATBACK Team", "team")
        }
        conversation(page, "Mika Santos", "Hey! Welcome to CHATBACK.", "mika", "MS") {
            showChat("Mika Santos", "mika")
        }
        conversation(page, "Project Lounge", "A place for community ideas.", "lounge", "PL") {
            showChat("Project Lounge", "lounge")
        }
        text(page, "TESTER CHECKLIST", 11, accentSoft, true, 10, Gravity.START)
        val checklist = card(page)
        text(checklist, "1. Create a local account\\n2. Log out and log back in\\n3. Open each sample chat\\n4. Send and reopen messages", 13, secondaryText, false, 0, Gravity.START)
        action(page, "Back to welcome", false) {
            prefs.edit().remove("active_email").apply()
            showWelcome()
        }
    }

    private fun showChat(title: String, chatId: String) {
        val page = screen()
        back(page) { showHome() }
        text(page, title, 24, primaryText, true, 4, Gravity.START)
        text(page, "Local preview conversation", 12, accentSoft, false, 14, Gravity.START)
        val history = card(page)
        val stored = prefs.getString("messages_$chatId", null)
        val messages = try { JSONArray(stored ?: "[]") } catch (_: Exception) { JSONArray() }
        if (messages.length() == 0) {
            val sample = if (chatId == "team") "Welcome to the CHATBACK tester build. Try sending a message below." else if (chatId == "mika") "Hey! Welcome to CHATBACK. What do you think of the first preview?" else "Share your ideas for CHATBACK communities here."
            bubble(history, sample, false)
        } else {
            for (i in 0 until messages.length()) {
                val item = messages.optJSONObject(i) ?: continue
                bubble(history, item.optString("text"), item.optBoolean("mine"))
            }
        }
        val composer = field(page, "Write a test message...", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
        action(page, "Send message", true) {
            val message = composer.text.toString().trim()
            if (message.isEmpty()) {
                toast("Type a message first.")
            } else {
                val updated = try { JSONArray(prefs.getString("messages_$chatId", "[]") ?: "[]") } catch (_: Exception) { JSONArray() }
                updated.put(JSONObject().put("text", message).put("mine", true))
                prefs.edit().putString("messages_$chatId", updated.toString()).apply()
                showChat(title, chatId)
            }
        }
        text(page, "Messages are saved locally on this device. Real-time delivery is not enabled yet.", 11, secondaryText, false, 8)
    }

    private fun bubble(parent: LinearLayout, message: String, mine: Boolean) {
        val item = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(if (mine) backgroundColor else primaryText)
            setPadding(dp(14), dp(11), dp(14), dp(11))
            background = rounded(if (mine) accent else Color.rgb(30, 43, 38), 15)
        }
        val holder = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (mine) Gravity.END else Gravity.START
            setPadding(0, dp(4), 0, dp(4))
            addView(item, LinearLayout.LayoutParams(-2, -2).apply { width = -1; weight = 0f })
        }
        parent.addView(holder, LinearLayout.LayoutParams(-1, -2))
    }

    private fun conversation(parent: LinearLayout, title: String, subtitle: String, id: String, initials: String, onTap: () -> Unit) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(13), dp(14), dp(13))
            background = rounded(surfaceColor, 15)
            isClickable = true
            isFocusable = true
            setOnClickListener { onTap() }
        }
        val avatar = TextView(this).apply {
            text = initials
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(backgroundColor)
            background = rounded(accent, 30)
        }
        item.addView(avatar, LinearLayout.LayoutParams(dp(44), dp(44)))
        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        text(details, title, 15, primaryText, true, 3, Gravity.START)
        text(details, subtitle, 12, secondaryText, false, 0, Gravity.START)
        item.addView(details, LinearLayout.LayoutParams(0, -2, 1f))
        parent.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }

    private fun rowHeader(parent: LinearLayout, title: String, actionLabel: String, onTap: () -> Unit) {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        text(header, title, 19, accent, true, 0, Gravity.START)
        val spacer = View(this)
        header.addView(spacer, LinearLayout.LayoutParams(0, 1, 1f))
        val logout = TextView(this).apply {
            text = actionLabel
            textSize = 13f
            setTextColor(accentSoft)
            setPadding(dp(8), dp(8), 0, dp(8))
            setOnClickListener { onTap() }
        }
        header.addView(logout)
        parent.addView(header, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(22) })
    }

    private fun brand(parent: LinearLayout) {
        val mark = TextView(this).apply {
            text = "C"
            textSize = 27f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(backgroundColor)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(accent, accentSoft)).apply {
                cornerRadius = dp(19).toFloat()
            }
        }
        parent.addView(mark, LinearLayout.LayoutParams(dp(62), dp(62)).apply { bottomMargin = dp(15) })
        text(parent, "CHATBACK", 28, accent, true, 3)
        text(parent, "CONNECT BEYOND", 10, accentSoft, true, 24)
    }

    private fun card(parent: LinearLayout): LinearLayout {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            background = rounded(surfaceColor, 18)
        }
        parent.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(18) })
        return box
    }

    private fun back(parent: LinearLayout, onTap: () -> Unit = { showWelcome() }) {
        val button = TextView(this).apply {
            text = "←  Back"
            textSize = 14f
            setTextColor(accentSoft)
            setPadding(0, dp(8), 0, dp(18))
            setOnClickListener { onTap() }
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
        parent.addView(input, LinearLayout.LayoutParams(-1, dp(56)).apply { bottomMargin = dp(12) })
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
        parent.addView(button, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(10) })
    }

    private fun text(parent: LinearLayout, value: String, size: Int, color: Int, bold: Boolean, bottom: Int, gravityValue: Int = Gravity.CENTER) {
        val label = TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            gravity = gravityValue
            if (bold) typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        parent.addView(label, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(bottom) })
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun hash(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
