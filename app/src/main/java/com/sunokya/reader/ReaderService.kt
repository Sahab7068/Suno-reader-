package com.sunokya.reader

import android.annotation.SuppressLint
import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import kotlin.math.hypot

class ReaderService : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var lensView: TextView? = null
    private var closeView: ImageView? = null
    private var tts: TextToSpeech? = null
    private var lensParams: WindowManager.LayoutParams? = null
    private var lastAppliedLanguage: ReadingLanguage? = null
    private var lastAppliedSpeed: ReadingSpeed? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        running = this
        _isRunningFlow.value = true
        _isLensVisibleFlow.value = false

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                applyVoicePreferences(force = true)
            }
        }
        showLens()
    }

    /**
     * Applies user's chosen language and reading speed, selecting the highest-quality
     * installed voice with preference for offline voices.
     */
    private fun applyVoicePreferences(force: Boolean = false) {
        val engine = tts ?: return
        val prefs = (application as? ChatReaderApp)?.preferences
        val settings = prefs?.voiceSettings?.value ?: VoiceSettings()

        if (!force && lastAppliedLanguage == settings.language && lastAppliedSpeed == settings.speed) {
            return
        }

        lastAppliedLanguage = settings.language
        lastAppliedSpeed = settings.speed

        engine.language = Locale.forLanguageTag(settings.language.tag)
        engine.setSpeechRate(settings.speed.rate)
        engine.setPitch(1.0f)

        runCatching {
            var bestVoice: Voice? = null
            var bestScore = -1
            val voices = engine.voices ?: return
            for (voice in voices) {
                if (voice.locale.language != settings.language.langCode) continue
                val features = voice.features
                if (features != null && features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) {
                    continue
                }
                val countryBonus = if (
                    voice.locale.country.equals(
                        Locale.forLanguageTag(settings.language.tag).country,
                        ignoreCase = true
                    )
                ) 2 else 0
                val offlineBonus = if (voice.isNetworkConnectionRequired) 0 else 1
                val score = voice.quality * 2 + countryBonus + offlineBonus
                if (score > bestScore) {
                    bestVoice = voice
                    bestScore = score
                }
            }
            if (bestVoice != null) {
                engine.voice = bestVoice
            }
        }
    }

    fun speakPreview(text: String) {
        applyVoicePreferences(force = true)
        val cleaned = EMOJI_SYMBOL_REGEX.replace(text, " ").trim()
        if (cleaned.isNotEmpty()) {
            tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun showLens() {
        if (lensView != null) return
        val wm = windowManager ?: return

        // Restores the classic floating magnifying glass icon circled in Screenshot 1.
        val badge = TextView(this).apply {
            text = "\uD83D\uDD0D"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 34f)
            includeFontPadding = false
            setShadowLayer(6f, 0f, 3f, Color.argb(90, 0, 0, 0))
            val padPx = dp(4)
            setPadding(padPx, padPx, padPx, padPx)
            contentDescription = getString(R.string.cd_lens_overlay)
        }

        val params = createOverlayParams(
            width = WindowManager.LayoutParams.WRAP_CONTENT,
            height = WindowManager.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = dp(200)
        }

        badge.setOnTouchListener(object : View.OnTouchListener {
            private var downX = 0f
            private var downY = 0f
            private var startX = 0
            private var startY = 0
            private var dragging = false

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                val p = lensParams ?: return false
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.rawX
                        downY = event.rawY
                        startX = p.x
                        startY = p.y
                        dragging = false
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - downX).toInt()
                        val dy = (event.rawY - downY).toInt()
                        if (!dragging && hypot(dx.toDouble(), dy.toDouble()) < dp(8)) {
                            return true
                        }
                        if (!dragging) {
                            dragging = true
                            v.animate().scaleX(1.14f).scaleY(1.14f).setDuration(110).start()
                            showCloseTarget()
                        }
                        p.x = startX + dx
                        p.y = startY + dy
                        safeUpdateView(badge, p)
                        val hoveringClose = isOverCloseTarget(event)
                        closeView?.background = createCloseBackground(hoveringClose)
                        closeView?.scaleX = if (hoveringClose) 1.12f else 1.0f
                        closeView?.scaleY = if (hoveringClose) 1.12f else 1.0f
                    }

                    MotionEvent.ACTION_UP -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(110).start()
                        if (dragging) {
                            val shouldRemove = isOverCloseTarget(event)
                            hideCloseTarget()
                            if (shouldRemove) {
                                removeLens()
                                return true
                            }
                            val location = IntArray(2)
                            badge.getLocationOnScreen(location)
                            val centerX = location[0] + badge.width / 2
                            val centerY = location[1] + badge.height / 2
                            val screenWidth = getScreenWidthPx(wm)
                            p.x = if (centerX < screenWidth / 2) 0 else screenWidth - badge.width
                            safeUpdateView(badge, p)
                            readAt(centerX, centerY)
                        }
                    }

                    MotionEvent.ACTION_CANCEL -> {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(110).start()
                        hideCloseTarget()
                    }
                }
                return true
            }
        })

        val added = runCatching { wm.addView(badge, params) }.isSuccess
        if (added) {
            lensView = badge
            lensParams = params
            _isLensVisibleFlow.value = true
        }
    }

    private fun showCloseTarget() {
        if (closeView != null) return
        val wm = windowManager ?: return
        val sizePx = dp(72)
        val padPx = dp(20)

        val target = ImageView(this).apply {
            setImageResource(R.drawable.ic_close_overlay)
            setPadding(padPx, padPx, padPx, padPx)
            background = createCloseBackground(active = false)
            elevation = dp(10).toFloat()
            contentDescription = getString(R.string.cd_close_overlay)
        }

        val params = createOverlayParams(width = sizePx, height = sizePx).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = dp(48)
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }

        if (runCatching { wm.addView(target, params) }.isSuccess) {
            closeView = target
        }
    }

    private fun isOverCloseTarget(event: MotionEvent): Boolean {
        val target = closeView ?: return false
        if (target.width == 0) return false
        val location = IntArray(2)
        target.getLocationOnScreen(location)
        val dx = event.rawX - location[0] - target.width / 2f
        val dy = event.rawY - location[1] - target.height / 2f
        return hypot(dx.toDouble(), dy.toDouble()) < dp(64)
    }

    private fun hideCloseTarget() {
        val target = closeView ?: return
        closeView = null
        runCatching { windowManager?.removeView(target) }
    }

    private fun removeLens() {
        tts?.stop()
        val view = lensView
        lensView = null
        lensParams = null
        _isLensVisibleFlow.value = false
        if (view != null) {
            runCatching { windowManager?.removeView(view) }
        }
        Toast.makeText(this, getString(R.string.toast_lens_removed), Toast.LENGTH_LONG).show()
    }

    private fun readAt(x: Int, y: Int) {
        var foundText: String? = null
        val activeWindows = runCatching { windows }.getOrNull().orEmpty()
        for (window in activeWindows) {
            if (window.type != AccessibilityWindowInfo.TYPE_APPLICATION) continue
            foundText = findDeepestText(window.root, x, y)
            if (foundText != null) break
        }
        if (foundText == null) {
            Toast.makeText(this, getString(R.string.toast_no_text), Toast.LENGTH_SHORT).show()
            return
        }
        applyVoicePreferences(force = false)
        // Strip emoji and symbols so TTS doesn't read them aloud by name.
        val cleaned = EMOJI_SYMBOL_REGEX.replace(foundText, " ").trim()
        if (cleaned.isNotEmpty()) {
            tts?.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
        }
    }

    private fun findDeepestText(node: AccessibilityNodeInfo?, x: Int, y: Int): String? {
        if (node == null || !node.isVisibleToUser) return null
        for (i in node.childCount - 1 downTo 0) {
            val childText = findDeepestText(node.getChild(i), x, y)
            if (childText != null) return childText
        }
        val bounds = Rect()
        node.getBoundsInScreen(bounds)
        if (!bounds.contains(x, y) || node.isPassword) return null
        val candidate = node.text ?: node.contentDescription
        val value = candidate?.toString()?.trim().orEmpty()
        return value.ifEmpty { null }
    }

    private fun createOverlayParams(width: Int, height: Int): WindowManager.LayoutParams {
        return WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
    }

    private fun createCloseBackground(active: Boolean): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(
                if (active) Color.parseColor("#D32F2F") else Color.parseColor("#CC292524")
            )
            setStroke(dp(2), Color.parseColor("#80FFFFFF"))
        }
    }

    private fun getScreenWidthPx(wm: WindowManager): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            wm.maximumWindowMetrics.bounds.width()
        } else {
            resources.displayMetrics.widthPixels
        }
    }

    private fun safeUpdateView(view: View, params: WindowManager.LayoutParams) {
        runCatching { windowManager?.updateViewLayout(view, params) }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Text is read on demand when the user drags and releases the magnifying glass.
    }

    override fun onInterrupt() {
        tts?.stop()
    }

    override fun onDestroy() {
        running = null
        _isRunningFlow.value = false
        _isLensVisibleFlow.value = false
        hideCloseTarget()
        val view = lensView
        lensView = null
        lensParams = null
        if (view != null) {
            runCatching { windowManager?.removeView(view) }
        }
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }

    companion object {
        private const val UTTERANCE_ID = "chat_reader_msg"
        private val EMOJI_SYMBOL_REGEX = Regex("[\\p{So}\\p{Cs}\\uFE0F\\u200D]")

        @Volatile
        var running: ReaderService? = null
            private set

        private val _isRunningFlow = MutableStateFlow(false)
        val isRunningFlow: StateFlow<Boolean> = _isRunningFlow.asStateFlow()

        private val _isLensVisibleFlow = MutableStateFlow(false)
        val isLensVisibleFlow: StateFlow<Boolean> = _isLensVisibleFlow.asStateFlow()
    }
}
