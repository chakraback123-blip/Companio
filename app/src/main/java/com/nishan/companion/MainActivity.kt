package com.nishan.companion

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Intent
import android.view.View
import android.view.animation.LinearInterpolator
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.nishan.companion.databinding.ActivityMainBinding
import com.nishan.companion.VideoEditorDemoActivity

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private var listening = false
    private var pulse: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        adapter = ChatAdapter(messages)
        b.chatList.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        b.chatList.adapter = adapter

        b.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        b.sendButton.setOnClickListener { sendTyped() }
        b.micButton.setOnClickListener { toggleListening() }
        b.videoEditorButton.setOnClickListener {
            startActivity(Intent(this, VideoEditorDemoActivity::class.java))
        }

        pulse = ObjectAnimator.ofPropertyValuesHolder(
            b.pulseRing,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.6f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.6f),
            PropertyValuesHolder.ofFloat(View.ALPHA, 0.6f, 0f)
        ).apply {
            duration = 1200
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
    }

    override fun onResume() {
        super.onResume()
        val name = companionName()
        b.titleText.text = name
        if (messages.isEmpty()) {
            addMessage("Hi, I'm $name. Voice is coming in Phase 3. For now, type below.", false)
        }
    }

    private fun companionName(): String =
        getSharedPreferences("companion_prefs", MODE_PRIVATE)
            .getString("companion_name", "Nova") ?: "Nova"

    private fun sendTyped() {
        val t = b.inputBox.text.toString().trim()
        if (t.isEmpty()) return
        b.inputBox.setText("")
        addMessage(t, true)
        // Placeholder reply. The real AI brain arrives in Phase 4.
        addMessage("(Phase 1 demo) I received: \"$t\". I can't act on it yet.", false)
    }

    private fun toggleListening() {
        listening = !listening
        if (listening) {
            b.pulseRing.visibility = View.VISIBLE
            pulse?.start()
            b.statusText.text = "Listening animation demo (real listening is Phase 3)"
        } else {
            pulse?.cancel()
            b.pulseRing.visibility = View.INVISIBLE
            b.statusText.text = "Tap the mic to talk"
        }
    }

    private fun addMessage(text: String, fromUser: Boolean) {
        messages.add(ChatMessage(text, fromUser))
        adapter.notifyItemInserted(messages.size - 1)
        b.chatList.scrollToPosition(messages.size - 1)
    }
}
