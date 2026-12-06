package de.limbusdev.guardianmonsters.fwmengine.world.ui.widgets

import com.badlogic.gdx.scenes.scene2d.Group
import com.badlogic.gdx.scenes.scene2d.ui.Image
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.utils.Align
import de.limbusdev.guardianmonsters.scene2d.LabelLayout
import de.limbusdev.guardianmonsters.scene2d.Scene2DLayout
import de.limbusdev.guardianmonsters.scene2d.makeImage
import de.limbusdev.guardianmonsters.scene2d.makeLabel
import de.limbusdev.guardianmonsters.services.Services
import de.limbusdev.guardianmonsters.ui.Constant
import ktx.actors.txt
import ktx.style.get

/**
 * Dialogue panel sized for the 428x240 world HUD.
 *
 * Long dialogue lines are split into readable pages so neither the text nor
 * the speaker name can escape the parchment panel or the screen.
 */
class ConversationWidget(skin: Skin = Services.UI().defaultSkin) : Group()
{
    private val conversationTextLabel: Label
    private val conversationTitleLabel: Label
    private var textSections: List<String> = listOf("")
    private var currentSection = -1
    private val nameBGImg: Image
    private val conversationBGImg: Image

    init
    {
        val panelWidth = (Constant.WIDTHf - 24f).coerceAtLeast(200f)
        val panelX = (Constant.WIDTHf - panelWidth) / 2f

        conversationBGImg = makeImage(
            skin["label-bg-paper-sand"],
            Scene2DLayout(panelWidth, 78f, panelX, 6f),
            this
        )
        nameBGImg = makeImage(
            skin["label-bg-paper-sand"],
            Scene2DLayout(240f, 22f, panelX + 8f, 88f),
            this
        )

        // The widget slides up from below the screen when a conversation starts.
        setPosition(0f, -112f)

        conversationTextLabel = makeLabel(
            style = skin["default"],
            text = "",
            layout = LabelLayout(
                panelWidth - 32f, 58f,
                panelX + 16f, 16f,
                Align.bottomLeft, Align.topLeft, true
            ),
            parent = this
        ).apply {
            setWrap(true)
            setAlignment(Align.topLeft)
            setFontScale(1.05f)
        }

        conversationTitleLabel = makeLabel(
            style = skin["default"],
            text = "",
            layout = LabelLayout(
                224f, 16f,
                panelX + 16f, 91f,
                Align.bottomLeft, Align.topLeft
            ),
            parent = this
        ).apply {
            setFontScale(1.0f)
            setAlignment(Align.left)
        }
    }

    fun setContent(mainText: String = "", title: String = "")
    {
        currentSection = -1
        textSections = paginateSections(mainText)
        conversationTitleLabel.txt = title.take(26)

        nameBGImg.isVisible = title.isNotBlank()
        conversationTitleLabel.isVisible = title.isNotBlank()

        nextSection()
    }

    /**
     * Keeps explicit '|' dialogue breaks and also paginates very long lines.
     * Each page is deliberately short enough to fit inside the dialogue box.
     */
    private fun paginateSections(text: String): List<String>
    {
        val pages = mutableListOf<String>()
        val maxCharacters = 110

        text.split("|").forEach { section ->
            val words = section.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (words.isEmpty())
            {
                pages.add("")
            }
            else
            {
                var page = StringBuilder()
                for (word in words)
                {
                    val extra = if (page.isEmpty()) word.length else word.length + 1
                    if (page.isNotEmpty() && page.length + extra > maxCharacters)
                    {
                        pages.add(page.toString())
                        page = StringBuilder()
                    }
                    if (page.isNotEmpty()) page.append(' ')
                    page.append(word)
                }
                if (page.isNotEmpty()) pages.add(page.toString())
            }
        }

        return pages.ifEmpty { listOf("") }
    }

    /** @return false if the last page is already being shown. */
    fun nextSection(): Boolean
    {
        when (currentSection)
        {
            -1 -> currentSection = 0
            textSections.size - 1 -> {
                currentSection = -1
                return false
            }
            else -> currentSection++
        }

        conversationTextLabel.txt = textSections[currentSection]
        return true
    }
}