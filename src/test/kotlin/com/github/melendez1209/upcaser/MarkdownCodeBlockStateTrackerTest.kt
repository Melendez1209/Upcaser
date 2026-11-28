package com.github.melendez1209.upcaser

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.ui.UIUtil

class MarkdownCodeBlockStateTrackerTest : BasePlatformTestCase() {

    private val settings: UpcaserSettings get() = UpcaserSettings.getInstance()
    private val tracker: MarkdownCodeBlockStateTracker get() = MarkdownCodeBlockStateTracker.getInstance()

    override fun setUp() {
        super.setUp()
        settings.setEnabled(true)
        settings.setAutoDisableInMarkdownCodeBlocks(true)
        settings.setAutoDisabledInMarkdownCodeBlock(false)
        tracker.resetForTesting()
        tracker.install()
    }

    override fun tearDown() {
        settings.setAutoDisabledInMarkdownCodeBlock(false)
        settings.setEnabled(true)
        settings.setAutoDisableInMarkdownCodeBlocks(true)
        tracker.resetForTesting()
        super.tearDown()
    }

    fun testCaretInsideFencedCodeBlockDisablesPluginAndStatusBar() {
        val text = "Before.\n\n```kotlin\nval x = 1\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        myFixture.editor.caretModel.moveToOffset(text.indexOf("val x") + 2)
        tracker.sync(project, myFixture.editor)

        assertTrue(settings.isUserEnabled)
        assertFalse(settings.isEnabled)
        assertTrue(settings.isAutoDisabledInMarkdownCodeBlock)
        assertEquals(
            MyBundle.message("statusbar.text.disabled"),
            UpcaserStatusBarWidget(project).getText()
        )
    }

    fun testLeavingCodeBlockRestoresPluginAndStatusBar() {
        val text = "Before.\n\n```kotlin\nval x = 1\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        myFixture.editor.caretModel.moveToOffset(text.indexOf("val x") + 2)
        tracker.sync(project, myFixture.editor)
        assertFalse(settings.isEnabled)

        myFixture.editor.caretModel.moveToOffset(text.length)
        tracker.sync(project, myFixture.editor)

        assertTrue(settings.isUserEnabled)
        assertTrue(settings.isEnabled)
        assertFalse(settings.isAutoDisabledInMarkdownCodeBlock)
        assertEquals(
            MyBundle.message("statusbar.text.enabled"),
            UpcaserStatusBarWidget(project).getText()
        )
    }

    fun testDoesNotRestoreWhenPluginWasAlreadyDisabledByTheUser() {
        val text = "Before.\n\n```kotlin\nval x = 1\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        settings.setEnabled(false)
        myFixture.editor.caretModel.moveToOffset(text.indexOf("val x") + 2)
        tracker.sync(project, myFixture.editor)

        assertFalse(settings.isUserEnabled)
        assertFalse(settings.isEnabled)

        myFixture.editor.caretModel.moveToOffset(text.length)
        tracker.sync(project, myFixture.editor)

        assertFalse(settings.isUserEnabled)
        assertFalse(settings.isEnabled)
    }

    fun testFeatureCanBeDisabled() {
        val text = "Before.\n\n```kotlin\nval x = 1\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        settings.setAutoDisableInMarkdownCodeBlocks(false)
        myFixture.editor.caretModel.moveToOffset(text.indexOf("val x") + 2)
        tracker.sync(project, myFixture.editor)

        assertTrue(settings.isEnabled)
        assertFalse(settings.isAutoDisabledInMarkdownCodeBlock)
    }

    fun testTypingInsideFencedCodeBlockIsNotCapitalisedOrSpaced() {
        val text = "```kotlin\nval x = 1.\n```\n"
        myFixture.configureByText("test.md", text)

        val endOfLine = text.indexOf('\n', text.indexOf("val x"))
        myFixture.editor.caretModel.moveToOffset(endOfLine)
        tracker.sync(project, myFixture.editor)
        for (character in " hello") {
            myFixture.type(character.toString())
            assertFalse("re-enabled after typing '$character'", settings.isEnabled)
        }

        assertTrue(settings.isAutoDisabledInMarkdownCodeBlock)
        assertEquals("```kotlin\nval x = 1. hello\n```\n", myFixture.editor.document.text)
    }

    fun testCaretListenerDisablesPluginWithoutManualSync() {
        val text = "Before.\n\n```kotlin\nval x = 1\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        myFixture.editor.caretModel.moveToOffset(text.indexOf("val x") + 2)

        assertTrue(settings.isUserEnabled)
        assertFalse(settings.isEnabled)
        assertTrue(settings.isAutoDisabledInMarkdownCodeBlock)
    }

    fun testEmptyCodeBlockIsDetected() {
        val text = "Before.\n\n```kotlin\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        val emptyLine = text.indexOf('\n', text.indexOf("```kotlin")) + 1
        myFixture.editor.caretModel.moveToOffset(emptyLine)
        tracker.sync(project, myFixture.editor)

        assertTrue(settings.isUserEnabled)
        assertFalse(settings.isEnabled)
    }

    fun testBlankLineInsideCodeBlockIsDetected() {
        val text = "Before.\n\n```\nline1\n\nline2\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        val blankLine = text.indexOf('\n', text.indexOf("line1")) + 1
        myFixture.editor.caretModel.moveToOffset(blankLine)
        tracker.sync(project, myFixture.editor)

        assertFalse(settings.isEnabled)
        assertTrue(settings.isAutoDisabledInMarkdownCodeBlock)
    }

    fun testTypingAnOpeningFenceEnablesDetection() {
        myFixture.configureByText("test.md", "Before.\n\n")
        myFixture.editor.caretModel.moveToOffset(myFixture.editor.document.textLength)

        myFixture.type("```kotlin\n")
        UIUtil.dispatchAllInvocationEvents()

        assertTrue(settings.isUserEnabled)
        assertFalse(
            "document=${myFixture.editor.document.text} enabled=${settings.isEnabled}",
            settings.isEnabled
        )
        assertTrue(settings.isAutoDisabledInMarkdownCodeBlock)
    }

    fun testCaretOnFenceMarkerDoesNotDisablePlugin() {
        val text = "Before.\n\n```kotlin\nval x = 1\n```\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        myFixture.editor.caretModel.moveToOffset(text.indexOf("```") + 1)
        tracker.sync(project, myFixture.editor)

        assertTrue(settings.isEnabled)
        assertFalse(settings.isAutoDisabledInMarkdownCodeBlock)
    }

    fun testTypingAtSeveralOffsetsKeepsPluginOff() {
        val cases = listOf(
            "Before.\n\n```kotlin\nabc\n```\n\nAfter.\n" to "abc",
            "Before.\n\n```java\nint x = 1;\n```\n\nAfter.\n" to "int x = 1;",
            "Before.\n\n    abc\n\nAfter.\n" to "abc",
            "Before.\n\n> ```kotlin\n> code here\n> ```\n\nAfter.\n" to "code here",
            "Before.\n\n- item\n\n  ```kotlin\n  code here\n  ```\n\nAfter.\n" to "code here"
        )
        val failures = mutableListOf<String>()
        for ((text, content) in cases) {
            val contentStart = text.indexOf(content)
            for (offset in contentStart until contentStart + content.length) {
                myFixture.configureByText("test.md", text)
                myFixture.editor.caretModel.moveToOffset(offset)
                tracker.sync(project, myFixture.editor)
                if (!settings.isAutoDisabledInMarkdownCodeBlock) {
                    continue
                }
                myFixture.type("x")
                if (settings.isEnabled) {
                    failures.add("$text:$offset")
                }
            }
        }
        assertTrue("re-enabled at $failures", failures.isEmpty())
    }

    fun testIndentedCodeBlockIsDetected() {
        val text = "Before.\n\n    val x = 1\n\nAfter.\n"
        myFixture.configureByText("test.md", text)

        myFixture.editor.caretModel.moveToOffset(text.indexOf("val x") + 2)
        tracker.sync(project, myFixture.editor)

        assertFalse(settings.isEnabled)
        assertTrue(settings.isAutoDisabledInMarkdownCodeBlock)
    }

    fun testInlineCodeSpanIsNotTreatedAsACodeBlock() {
        val text = "This is `inline code` text.\n"
        myFixture.configureByText("test.md", text)

        myFixture.editor.caretModel.moveToOffset(text.indexOf("inline") + 2)
        tracker.sync(project, myFixture.editor)

        assertTrue(settings.isEnabled)
        assertFalse(settings.isAutoDisabledInMarkdownCodeBlock)
    }
}
