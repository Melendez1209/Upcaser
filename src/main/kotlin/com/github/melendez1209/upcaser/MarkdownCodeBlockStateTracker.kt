package com.github.melendez1209.upcaser

import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.event.CaretEvent
import com.intellij.openapi.editor.event.CaretListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.WindowManager
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Keeps the plugin switched off while the caret is inside a Markdown code block.
 *
 * The automatic closure is only applied when the user had enabled Upcaser, and it is
 * undone when the caret leaves the code block. A manual toggle cancels the automatic
 * restoration, so the plugin never contradicts an explicit user decision.
 */
@Service(Service.Level.APP)
class MarkdownCodeBlockStateTracker : Disposable {

    private val installed = AtomicBoolean(false)

    /** Whether a deferred synchronisation has already been scheduled. */
    private val pendingSync = AtomicBoolean(false)

    /** Whether the caret was inside a Markdown code block during the previous update. */
    @Volatile
    private var wasInMarkdownCodeBlock = false

    fun install() {
        if (!installed.compareAndSet(false, true)) {
            return
        }

        EditorFactory.getInstance().eventMulticaster.addCaretListener(caretListener, this)
    }

    override fun dispose() {
        if (installed.compareAndSet(true, false)) {
            // The listener is registered with `this` as its parent disposable, so the
            // platform has already detached it by now.
            wasInMarkdownCodeBlock = false
        }
    }

    /**
     * Requests a synchronisation. While a write action is running the document and its
     * PSI are not reliable yet, so the check is deferred until the write action has
     * finished. This makes detection work for code blocks that are typed or edited.
     */
    fun requestSync(project: Project, editor: Editor) {
        if (!ApplicationManager.getApplication().isWriteAccessAllowed) {
            sync(project, editor)
            return
        }

        if (!pendingSync.compareAndSet(false, true)) {
            return
        }
        ApplicationManager.getApplication().invokeLater {
            pendingSync.set(false)
            if (!project.isDisposed) {
                sync(project, editor)
            }
        }
    }

    /**
     * Synchronises the effective state with the current caret position.
     */
    fun sync(project: Project, editor: Editor) {
        if (project.isDisposed) {
            return
        }

        val settings = UpcaserSettings.getInstance()
        val featureEnabled = settings.isAutoDisableInMarkdownCodeBlocksEnabled
        val inMarkdownCodeBlock =
            featureEnabled && MarkdownCodeBlockDetector.isCaretInMarkdownCodeBlock(project, editor)

        // While a write action is running the document and the PSI can be half-updated.
        // Do not turn the plugin back on from such a transient observation. Entering a
        // code block must still work when the block itself has just been typed.
        if (!inMarkdownCodeBlock && wasInMarkdownCodeBlock &&
            ApplicationManager.getApplication().isWriteAccessAllowed
        ) {
            return
        }

        if (inMarkdownCodeBlock) {
            if (!wasInMarkdownCodeBlock && settings.isUserEnabled) {
                settings.setAutoDisabledInMarkdownCodeBlock(true)
                updateStatusBar(project)
            }
        } else if (wasInMarkdownCodeBlock && settings.isAutoDisabledInMarkdownCodeBlock) {
            settings.setAutoDisabledInMarkdownCodeBlock(false)
            updateStatusBar(project)
        }

        wasInMarkdownCodeBlock = inMarkdownCodeBlock
    }

    /**
     * Clears the remembered caret position. Only used by tests, which reuse the same
     * application service across test methods.
     */
    internal fun resetForTesting() {
        wasInMarkdownCodeBlock = false
    }

    /**
     * Re-evaluates every open editor. Used when a relevant setting changes, for example
     * when the user disables this feature while the caret is still inside a code block.
     */
    fun syncAllOpenEditors() {
        for (editor in EditorFactory.getInstance().allEditors) {
            val project = editor.project ?: continue
            sync(project, editor)
        }
    }

    private fun updateStatusBar(project: Project) {
        WindowManager.getInstance().getStatusBar(project)
            ?.updateWidget(UpcaserStatusBarWidget.ID)
    }

    private val caretListener = object : CaretListener {
        override fun caretPositionChanged(event: CaretEvent) {
            val editor = event.editor
            val project = editor.project ?: return
            requestSync(project, editor)
        }
    }

    companion object {
        fun getInstance(): MarkdownCodeBlockStateTracker =
            ApplicationManager.getApplication().getService(MarkdownCodeBlockStateTracker::class.java)
    }
}
