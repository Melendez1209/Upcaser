package com.github.melendez1209.upcaser

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.extensions.PluginId
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import org.intellij.plugins.markdown.lang.MarkdownElementTypes
import org.intellij.plugins.markdown.lang.MarkdownLanguage
import org.intellij.plugins.markdown.lang.MarkdownTokenTypes

/**
 * Detects whether the caret is inside a Markdown code block, either a fenced block
 * (``` or ~~~) or an indented block.
 *
 * The detector only reports a positive result when the Markdown plugin is installed and
 * enabled, so a missing optional dependency never breaks the rest of Upcaser.
 */
object MarkdownCodeBlockDetector {

    private const val MARKDOWN_PLUGIN_ID = "org.intellij.plugins.markdown"

    /**
     * Tells whether [editor] currently has its caret inside a Markdown code block.
     */
    fun isCaretInMarkdownCodeBlock(project: Project, editor: Editor): Boolean {
        if (!isMarkdownPluginAvailable()) {
            return false
        }

        val document = editor.document
        val psiDocumentManager = PsiDocumentManager.getInstance(project)
        // Committing during a write action can observe a half-updated document, which
        // would make the caret look as if it had left the code block.
        if (!psiDocumentManager.isCommitted(document) &&
            !ApplicationManager.getApplication().isWriteAccessAllowed
        ) {
            psiDocumentManager.commitDocument(document)
        }

        val file = psiDocumentManager.getPsiFile(document) ?: return false
        val offset = editor.caretModel.offset
        return isOffsetInsideCodeBlock(file, offset) ||
                (offset > 0 && isOffsetInsideCodeBlock(file, offset - 1))
    }

    /**
     * Tells whether [offset] in [file] belongs to a Markdown code block.
     */
    fun isOffsetInsideCodeBlock(file: PsiFile, offset: Int): Boolean {
        if (file.language != MarkdownLanguage.INSTANCE || offset < 0 || offset > file.textLength) {
            return false
        }

        val elementAtOffset = file.findElementAt(offset)
        if (elementAtOffset != null && isInsideCodeBlock(elementAtOffset)) {
            return true
        }

        // At the end of the block content, `findElementAt` may return the closing fence.
        // Checking the previous character as well keeps the detection stable there.
        if (offset == 0) {
            return false
        }
        val elementBeforeOffset = file.findElementAt(offset - 1)
        return elementBeforeOffset != null && isInsideCodeBlock(elementBeforeOffset)
    }

    private fun isInsideCodeBlock(start: PsiElement): Boolean {
        var current: PsiElement? = start
        while (current != null && current !is PsiFile) {
            val node = current.node ?: return false
            val elementType = node.elementType

            // The content of a fenced block is wrapped in CODE_FENCE_CONTENT. Blank lines
            // and the line breaks around the content are plain whitespace children of
            // CODE_FENCE, so they count as inside the block as well.
            if (elementType == MarkdownTokenTypes.CODE_FENCE_CONTENT ||
                elementType == MarkdownElementTypes.CODE_BLOCK
            ) {
                return true
            }
            if (elementType == MarkdownElementTypes.CODE_FENCE) {
                // The fence markers themselves and the info string are not inside the
                // code block. Everything else directly below CODE_FENCE is spacing that
                // belongs to the block (including blank lines).
                val startType = start.node?.elementType
                return startType != MarkdownTokenTypes.CODE_FENCE_START &&
                        startType != MarkdownTokenTypes.FENCE_LANG &&
                        startType != MarkdownTokenTypes.CODE_FENCE_END
            }

            current = current.parent
        }
        return false
    }

    /**
     * Tells whether the Markdown plugin is installed and enabled, i.e. whether the
     * Markdown code block detection can work at all.
     */
    fun isMarkdownPluginAvailable(): Boolean {
        val plugin = PluginManagerCore.getPlugin(PluginId.getId(MARKDOWN_PLUGIN_ID))
        return plugin != null && plugin.isEnabled
    }
}
