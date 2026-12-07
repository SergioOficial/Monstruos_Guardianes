package de.limbusdev.guardianmonsters.fwmengine.world.ui

import com.badlogic.gdx.graphics.g2d.*
import com.badlogic.gdx.utils.ArrayMap
import de.limbusdev.guardianmonsters.enums.SkyDirection
import de.limbusdev.guardianmonsters.services.Services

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

}
