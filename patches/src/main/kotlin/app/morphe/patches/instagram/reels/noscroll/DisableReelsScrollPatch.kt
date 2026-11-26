package app.morphe.patches.instagram.reels.noscroll

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

@Suppress("unused")
val disableReelsScrollPatch = bytecodePatch(
    name = "Disable Reels scrolling",
    description = "Watch a single Reel without being able to swipe to the next one. " +
        "Only affects the Reels viewer pager."
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ReelsPagerUserInputFingerprint.let {
            val index = it.instructionMatches.first().index
            val enabledRegister = it.method.getInstruction<FiveRegisterInstruction>(index).registerD

            // Force ViewPager2.setUserInputEnabled(false) for the Reels pager only.
            it.method.addInstruction(index, "const/4 v$enabledRegister, 0x0")
        }
    }
}
