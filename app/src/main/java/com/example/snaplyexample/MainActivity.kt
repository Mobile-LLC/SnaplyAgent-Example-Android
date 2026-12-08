package com.example.snaplyexample

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.snaply.agent.CaptureResult
import com.snaply.agent.LiveSession
import com.snaply.agent.Snaply
import com.snaply.agent.SnaplyCallbacks
import com.snaply.agent.SnaplyException
import com.snaply.agent.SnaplyMessagesUnreadListener
import com.snaply.agent.SnaplyRedaction
import com.snaply.agent.SnaplyUser
import com.snaply.agent.snaplyRedact

/**
 * A complete Snaply integration in one file.
 *
 * The screen itself is deliberately plain — a fake order with a failed payment, which is the
 * situation someone actually contacts support about. Everything the SDK offers is called from
 * [onCreate] or from one of the buttons below.
 */
class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var home: View
    private lateinit var messagesButton: Button
    private var language = "en"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // The look of every hidden area. Set it BEFORE the views are marked: a mark takes the
        // style that is current when snaplyRedact() runs.
        Snaply.setRedactionStyle(SnaplyRedaction(color = 0xFF1B5E20.toInt(), label = "HIDDEN", labelColor = 0xFFFFFFFF.toInt()))
        // The colour of the Messages screen: a colour resource of this app.
        Snaply.messages.setColor(R.color.snaply_brand)

        home = buildLayout()
        setContentView(home)

        // 1. Listen before you initialise. A consent request can arrive as soon as the device is
        //    registered, and callbacks attached afterwards would miss it.
        Snaply.on(object : SnaplyCallbacks {
            override fun onRequestShown() = show("Support asked to see your screen…")
            override fun onAllowed(capture: CaptureResult) = show("Screenshot shared ✓")
            override fun onDenied() = show("You declined the request.")
            override fun onExpired() = show("The request expired.")
            override fun onError(error: Exception) {
                // A SnaplyException carries the reason: `code` (e.g. invalid_key) and the HTTP `status`.
                if (error is SnaplyException) show("Snaply error ${error.code} (${error.status}): ${error.message}")
                else show("Snaply error: ${error.message}")
            }
            override fun onRemoteControl(active: Boolean) = show(if (active) "Support is controlling this app." else "Remote control ended.")
            override fun onLiveView(active: Boolean) = show(if (active) "Support is watching this screen live." else "Live view ended.")
            override fun onLiveEnded(session: LiveSession) = show("Live session ${session.sessionId} ended.")
        })

        // 2. Initialise with YOUR key from the Snaply console (Products → your product → API key).
        //    `user` is optional: pass it when you know who this is, and call Snaply.identify(...)
        //    later if they sign in after launch. Without it the device stays anonymous and support
        //    finds it by the support code instead.
        //    `language` is the language of the SDK's own screens ("en", "hy", "ru"); the SDK never
        //    guesses it from the phone. `collectVendorId` sends the Android ID; it is on by default,
        //    and then your Play Data-safety form must declare it. Pass false to leave it out.
        Snaply.init(
            context = this,
            key = SnaplyKey,
            user = SnaplyUser(id = "usr_20481", name = "Maya Kowalski"),
            collectVendorId = true,
            language = language,
        )

        // How many conversations hold a reply the person has not read — for a badge. Called once the
        // number is known, then at every change.
        Snaply.onMessagesUnread(SnaplyMessagesUnreadListener { count -> messagesButton.text = "Messages ($count unread)" })

        show("Connected — this device is now visible in the console.")
    }

    private fun show(message: String) = runOnUiThread { status.text = message }

    private fun button(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { onClick() }
    }

    private fun buildLayout(): View {
        status = TextView(this).apply {
            text = "Connecting…"
            textSize = 13f
            gravity = Gravity.CENTER
        }
        messagesButton = button("Messages") { Snaply.openMessages(this) }
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)

            addView(TextView(this@MainActivity).apply {
                text = "Acme Delivery"
                textSize = 22f
                gravity = Gravity.CENTER
            })
            addView(TextView(this@MainActivity).apply {
                text = "Order #8412 · Margherita pizza · 2"
                textSize = 13f
                gravity = Gravity.CENTER
            })
            // The one line that matters most in this file.
            //
            // The SDK auto-redacts PASSWORD fields and nothing else. A card number is not a
            // password, so without snaplyRedact() it would be captured in full. Mark anything you
            // would not want a support agent to read: card numbers, addresses, medical details,
            // another customer's data on screen.
            //
            // The box is painted on the device BEFORE the image is encoded, so the real pixels
            // never leave the phone — this is not a server-side blur that could be undone.
            addView(EditText(this@MainActivity).apply {
                setText("4242 4242 4242 4242")
                hint = "Card number"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
                snaplyRedact()
            })
            addView(TextView(this@MainActivity).apply {
                text = "Payment failed — card declined (402)"
                textSize = 13f
                gravity = Gravity.CENTER
            })

            // 3. What the person reads out to the agent so support can find this device. The code
            //    exists while the device is anonymous (before identify, or after reset).
            addView(button("Show support code") {
                Snaply.showSupportCode()
                show("Support code: ${Snaply.supportCode() ?: "none — a user is signed in"}")
            })

            // 4. Attach the signed-in user, and detach them again.
            addView(button("Sign in") {
                // identitySignature is made by YOUR server — lowercase hex of HMAC-SHA256 over
                // id + "." + phone with the workspace's server key. The key never goes into the app.
                // Null is fine unless the workspace turned on "Only pop verified devices".
                Snaply.identify(id = "usr_20481", name = "Maya Kowalski", phone = "+14155550142", identitySignature = null)
                show("Signed in as Maya Kowalski.")
            })
            addView(button("Sign out") {
                Snaply.reset()
                show("Signed out.")
            })

            // 5. Is support watching or driving the app right now? Ask before anything you would
            //    rather not show or do meanwhile. Safe from any thread.
            addView(button("Is support here?") {
                show("Live view: ${Snaply.isLiveViewActive} · Remote control: ${Snaply.isRemoteControlActive} · Unread messages: ${Snaply.messagesUnread}")
            })

            // 6. Switch the SDK's own screens to another language while the app runs.
            addView(button("Switch language (en / hy)") {
                language = if (language == "en") "hy" else "en"
                Snaply.setLanguage(language)
                show("Snaply speaks \"$language\".")
            })

            // 7. Messages: opened over your app by the SDK, or shown as a screen of your own.
            addView(messagesButton)
            addView(button("Messages in this screen") {
                setContentView(Snaply.messagesView(this@MainActivity, Runnable { setContentView(home) }))
            })

            // 8. Disconnect the SDK. Call Snaply.init again to bring it back.
            addView(button("A Compose screen") {
                startActivity(android.content.Intent(this@MainActivity, ComposeActivity::class.java))
            })
            addView(button("Stop Snaply") {
                Snaply.stop()
                show("Snaply stopped.")
            })
            addView(status)
        }
        return ScrollView(this).apply { addView(column) }
    }

    private companion object {
        /**
         * Replace with your own key from the Snaply console.
         *
         * It is not a secret — it identifies the workspace, is visible in any shipped app, and is
         * matched against your allowed package names on the server, so a copy of it is useless
         * from another app. Committing it is fine; this placeholder exists only so the example
         * fails with a clear message rather than silently talking to someone else's workspace.
         */
        const val SnaplyKey = "snap_live_REPLACE_WITH_YOUR_KEY"
    }
}
