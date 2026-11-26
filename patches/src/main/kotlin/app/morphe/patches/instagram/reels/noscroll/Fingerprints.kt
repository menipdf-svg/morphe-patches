package app.morphe.patches.instagram.reels.noscroll

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * The Reels pager wrapper class (obfuscated, e.g. LX/091c;), found by a string unique to it.
 */
private object ClipsViewPagerImplClassFingerprint : Fingerprint(
    filters = listOf(
        string("ClipsViewPagerImpl_getViewAtIndex")
    )
)

/**
 * Static method of the Reels pager wrapper that decides whether the vertical ViewPager2
 * accepts touch input (calls ViewPager2.setUserInputEnabled).
 */
internal object ReelsPagerUserInputFingerprint : Fingerprint(
    classFingerprint = ClipsViewPagerImplClassFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "Landroidx/viewpager2/widget/ViewPager2;",
            name = "setUserInputEnabled",
            parameters = listOf("Z"),
            returnType = "V"
        )
    )
)
