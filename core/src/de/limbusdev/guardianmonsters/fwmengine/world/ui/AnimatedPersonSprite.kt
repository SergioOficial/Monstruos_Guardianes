package de.limbusdev.guardianmonsters.fwmengine.world.ui

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.*
import com.badlogic.gdx.utils.ArrayMap
import de.limbusdev.guardianmonsters.enums.SkyDirection
import de.limbusdev.guardianmonsters.services.Services
import de.limbusdev.guardianmonsters.fwmengine.player.PlayerAppearance
import de.limbusdev.utils.extensions.f

/**
 * Animated pixel character used by the overworld. Player-made characters use a generated
 * 16x24 pixel sprite so hair, clothing and skin selections are visible in the story.
 */
class AnimatedPersonSprite : Sprite
{
    private lateinit var animations: ArrayMap<SkyDirection, Animation<TextureRegion>>
    private lateinit var currentAnimation: Animation<TextureRegion>
    var currentFrameID: Int = 0
        private set
    val lastFrameID: Int get() = currentAnimation.keyFrames.size-1
    val currentFrame: TextureRegion get() = currentAnimation.keyFrames[currentFrameID]
    var visible: Boolean = false

    constructor(male: Boolean, index: Int) : super() {
        construct(Services.Media().getPersonAnimationSet(male, index))
    }

    constructor(name: String) : super() {
        construct(Services.Media().getPersonAnimationSet(name))
    }

    constructor(appearance: PlayerAppearance) : super() {
        construct(createPlayerAnimations(appearance.normalized()))
    }

    private fun construct(animationMap: ArrayMap<SkyDirection, Animation<TextureRegion>>) {
        visible = true
        animations = animationMap
        currentAnimation = animations.firstValue()
        changeState(SkyDirection.SSTOP)
        val keyFrame = currentAnimation.getKeyFrame(0f)
        setSize(keyFrame.regionWidth.f(), keyFrame.regionHeight.f())
        update(0f)
    }

    fun changeState(dir: SkyDirection) {
        currentAnimation = animations.get(dir)
        if(currentFrameID > currentAnimation.keyFrames.size - 1) currentFrameID = 0
        updateFrame()
    }

    fun update(elapsedTime: Float) {}
    fun updateAndDrawIfVisible(elapsedTime: Float, batch: Batch) {
        if (visible) { update(elapsedTime); draw(batch) }
    }
    fun toNextFrame() {
        currentFrameID++
        if(currentFrameID > lastFrameID) currentFrameID = 0
        updateFrame()
    }
    fun toPreviousFrame() {
        currentFrameID--
        if(currentFrameID < 0) currentFrameID = lastFrameID
        updateFrame()
    }
    fun resetAnimation() { currentFrameID = 0; updateFrame() }

    private fun updateFrame() {
        val keyFrame = currentAnimation.keyFrames[currentFrameID]
        setRegion(keyFrame, 0, 0, keyFrame.regionWidth, keyFrame.regionHeight)
    }

    companion object {
        private val generatedTextures = mutableListOf<Texture>()

        private fun createPlayerAnimations(profile: PlayerAppearance): ArrayMap<SkyDirection, Animation<TextureRegion>> {
            val pixmap = Pixmap(16, 24, Pixmap.Format.RGBA8888)
            pixmap.setBlending(Pixmap.Blending.None)
            pixmap.setColor(0f, 0f, 0f, 0f)
            pixmap.fill()
            val skin = arrayOf("F5CBA7", "D9A078", "A96F4D", "70452F")[profile.skinTone]
            val shirt = arrayOf("3978C6", "C94A50", "4D9A62", "8755B5")[profile.clothesStyle]
            val hair = arrayOf("493323", "25202A", "7B4329", "171717")[profile.hairStyle]
            fun color(hex: String) = Color.valueOf(hex)
            fun rect(x: Int, y: Int, w: Int, h: Int, hex: String) {
                pixmap.setColor(color(hex)); pixmap.fillRectangle(x, y, w, h)
            }
            // Legs and shoes
            rect(5, 1, 3, 5, "303747"); rect(9, 1, 3, 5, "303747")
            rect(4, 0, 4, 2, "202536"); rect(9, 0, 4, 2, "202536")
            // Arms and torso
            rect(3, 8, 3, 8, skin); rect(11, 8, 3, 8, skin)
            rect(4, 6, 9, 10, shirt)
            rect(5, 15, 7, 2, shirt)
            // Neck and face
            rect(7, 15, 3, 3, skin)
            rect(5, 17, 7, 6, skin)
            // Hair variants
            when(profile.hairStyle) {
                0 -> { rect(5, 21, 7, 3, hair); rect(5, 19, 2, 3, hair); rect(10, 19, 2, 3, hair) }
                1 -> { rect(5, 21, 7, 3, hair); rect(5, 23, 2, 1, hair); rect(7, 24, 2, 1, hair); rect(9, 23, 3, 1, hair) }
                2 -> { rect(5, 21, 7, 3, hair); rect(4, 15, 2, 7, hair); rect(11, 15, 2, 7, hair) }
                else -> { rect(5, 21, 7, 3, hair); rect(4, 22, 2, 2, hair); rect(7, 23, 2, 1, hair); rect(11, 22, 2, 2, hair) }
            }
            // Eyes and small shirt detail
            rect(6, 19, 1, 1, "252525"); rect(10, 19, 1, 1, "252525")
            rect(7, 10, 3, 1, "E8D58A")
            val texture = Texture(pixmap)
            texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
            generatedTextures.add(texture)
            pixmap.dispose()
            val frame = TextureRegion(texture)
            val map = ArrayMap<SkyDirection, Animation<TextureRegion>>()
            val directions = arrayOf(SkyDirection.N, SkyDirection.E, SkyDirection.S, SkyDirection.W,
                SkyDirection.NSTOP, SkyDirection.ESTOP, SkyDirection.SSTOP, SkyDirection.WSTOP)
            directions.forEach { dir -> map.put(dir, Animation(1f, frame)) }
            return map
        }

        fun disposeGeneratedTextures() {
            generatedTextures.forEach { runCatching { it.dispose() } }
            generatedTextures.clear()
        }
    }
}
