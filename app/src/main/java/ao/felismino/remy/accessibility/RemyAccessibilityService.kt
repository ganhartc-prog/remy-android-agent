package ao.felismino.remy.accessibility

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Consented screen access. The user must enable this manually in Android
 * Settings; the app can never enable it. Password fields are never read,
 * typed into, or returned. Every use is approval-gated in RemyTools.
 */
class RemyAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // We read the tree on demand only; no background collection.
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    /** Visible texts on the current screen, password fields excluded. */
    fun readScreenTexts(maxItems: Int = 80): List<String> {
        val root = rootInActiveWindow ?: return emptyList()
        val texts = mutableListOf<String>()
        collect(root, texts, maxItems)
        return texts.distinct()
    }

    private fun collect(node: AccessibilityNodeInfo, out: MutableList<String>, max: Int) {
        if (out.size >= max) return
        if (!node.isPassword) {
            val label = node.text?.toString()?.trim()
                ?: node.contentDescription?.toString()?.trim()
            if (!label.isNullOrEmpty()) out += label
        }
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { collect(it, out, max) }
        }
    }

    /** Clicks the first clickable node whose text matches [target]. */
    fun clickByText(target: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val node = findByText(root, target.trim()) ?: return false
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isClickable &&
                current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            ) {
                return true
            }
            current = current.parent
        }
        return false
    }

    private fun findByText(
        node: AccessibilityNodeInfo,
        target: String
    ): AccessibilityNodeInfo? {
        if (!node.isPassword) {
            val label = node.text?.toString()?.trim()
                ?: node.contentDescription?.toString()?.trim()
            if (label != null && label.equals(target, ignoreCase = true)) return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findByText(child, target)?.let { return it }
        }
        return null
    }

    /** Types into the focused editable field; refuses password fields. */
    fun typeText(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val focused = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
        if (focused.isPassword || !focused.isEditable) return false
        val args = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
                text
            )
        }
        return focused.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    fun globalAction(action: Int): Boolean = performGlobalAction(action)

    fun longPressByText(target: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val node = findByText(root, target.trim()) ?: return false
        var current: AccessibilityNodeInfo? = node
        while (current != null) {
            if (current.isLongClickable &&
                current.performAction(AccessibilityNodeInfo.ACTION_LONG_CLICK)
            ) return true
            current = current.parent
        }
        return false
    }

    /** Swipe gesture in a direction: cima, baixo, esquerda, direita. */
    fun swipe(direction: String): Boolean {
        val metrics = resources.displayMetrics
        val w = metrics.widthPixels.toFloat()
        val h = metrics.heightPixels.toFloat()
        val (x1, y1, x2, y2) = when (direction.lowercase()) {
            "cima" -> listOf(w / 2, h * 0.75f, w / 2, h * 0.25f)
            "baixo" -> listOf(w / 2, h * 0.25f, w / 2, h * 0.75f)
            "esquerda" -> listOf(w * 0.85f, h / 2, w * 0.15f, h / 2)
            "direita" -> listOf(w * 0.15f, h / 2, w * 0.85f, h / 2)
            else -> return false
        }
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 350))
            .build()
        return dispatchGesture(gesture, null, null)
    }

    data class ScreenElement(val index: Int, val label: String, val clickable: Boolean, val editable: Boolean)

    @Volatile private var lastSnapshot: List<ScreenElement> = emptyList()

    /** Numbered actionable elements; snapshot kept for live validation. */
    fun readElements(maxItems: Int = 60): List<ScreenElement> {
        val root = rootInActiveWindow ?: return emptyList()
        val out = mutableListOf<ScreenElement>()
        collectElements(root, out, maxItems)
        lastSnapshot = out
        return out
    }

    private fun collectElements(node: AccessibilityNodeInfo, out: MutableList<ScreenElement>, max: Int) {
        if (out.size >= max) return
        if (!node.isPassword) {
            val label = node.text?.toString()?.trim()
                ?: node.contentDescription?.toString()?.trim()
            if (!label.isNullOrEmpty() && (node.isClickable || node.isEditable || node.isLongClickable)) {
                out += ScreenElement(out.size + 1, label, node.isClickable, node.isEditable)
            }
        }
        for (i in 0 until node.childCount) node.getChild(i)?.let { collectElements(it, out, max) }
    }

    /**
     * Clicks element [index] from the last snapshot only if the live tree
     * still has the same label at that position; verifies screen change.
     */
    fun clickElement(index: Int): String {
        val expected = lastSnapshot.firstOrNull { it.index == index }
            ?: return "Elemento $index não existe na última leitura. Lê o ecrã outra vez."
        val before = readScreenTexts().joinToString("|")
        val live = readElements()
        val current = live.firstOrNull { it.index == index }
        if (current == null || !current.label.equals(expected.label, ignoreCase = true)) {
            return "O ecrã mudou desde a leitura (elemento $index já não é '${expected.label}'). Lê o ecrã outra vez."
        }
        if (!clickByText(expected.label)) return "Não consegui tocar em '${expected.label}'."
        Thread.sleep(600)
        val after = readScreenTexts().joinToString("|")
        return if (after != before) "Toquei em '${expected.label}' e o ecrã mudou."
        else "Toquei em '${expected.label}', mas o ecrã parece igual."
    }

    /** Screenshot as JPEG base64 (downscaled), or null. Approval-gated by caller. */
    fun screenshotBase64(): String? {
        if (android.os.Build.VERSION.SDK_INT < 30) return null
        val latch = java.util.concurrent.CountDownLatch(1)
        var result: String? = null
        takeScreenshot(
            android.view.Display.DEFAULT_DISPLAY,
            { command -> Thread(command).start() },
            object : TakeScreenshotCallback {
                override fun onSuccess(screenshot: ScreenshotResult) {
                    try {
                        val buffer = screenshot.hardwareBuffer
                        val bitmap = android.graphics.Bitmap.wrapHardwareBuffer(buffer, screenshot.colorSpace)
                        if (bitmap != null) {
                            val scaled = android.graphics.Bitmap.createScaledBitmap(
                                bitmap, bitmap.width / 2, bitmap.height / 2, true)
                            val out = java.io.ByteArrayOutputStream()
                            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, out)
                            result = android.util.Base64.encodeToString(out.toByteArray(), android.util.Base64.NO_WRAP)
                        }
                        buffer.close()
                    } catch (_: Exception) {
                    } finally { latch.countDown() }
                }
                override fun onFailure(errorCode: Int) { latch.countDown() }
            }
        )
        latch.await(10, java.util.concurrent.TimeUnit.SECONDS)
        return result
    }

    companion object {
        @Volatile
        var instance: RemyAccessibilityService? = null
            private set

        fun isEnabled(): Boolean = instance != null
    }
}
