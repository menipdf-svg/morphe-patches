package app.morphe.patches.instagram.reels.noscroll

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM

private const val VIEW_PAGER_2 = "Landroidx/viewpager2/widget/ViewPager2;"

@Suppress("unused")
val disableReelsScrollPatch = bytecodePatch(
    name = "Disable Reels scrolling",
    description = "Watch a single Reel without being able to swipe to the next one. " +
        "Blocks touch input on every vertical ViewPager2."
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        fun Fingerprint.blockVerticalTouch() {
            val ownerField = classDef.fields.first { it.type == VIEW_PAGER_2 }

            method.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, ${ownerField.definingClass}->${ownerField.name}:$VIEW_PAGER_2
                    invoke-virtual { v0 }, $VIEW_PAGER_2->getOrientation()I
                    move-result v0
                    add-int/lit8 v0, v0, -0x1
                    if-nez v0, :horizontal
                    const/4 v0, 0x0
                    return v0
                    :horizontal
                    nop
                """
            )
        }

        PagerOnInterceptTouchEventFingerprint.blockVerticalTouch()
        PagerOnTouchEventFingerprint.blockVerticalTouch()
    }
}
