package app.morphe.patches.instagram.reels.noscroll

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

private const val VIEW_PAGER_2 = "Landroidx/viewpager2/widget/ViewPager2;"
private const val RECYCLER_VIEW = "Landroidx/recyclerview/widget/RecyclerView;"

/**
 * The internal RecyclerView of ViewPager2 (obfuscated name, e.g. LX/01qG;).
 * Matched by shape: extends RecyclerView and holds a reference to the owning ViewPager2.
 */
internal object PagerOnInterceptTouchEventFingerprint : Fingerprint(
    name = "onInterceptTouchEvent",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    custom = { _, classDef ->
        classDef.superclass == RECYCLER_VIEW &&
            classDef.fields.any { it.type == VIEW_PAGER_2 }
    }
)

internal object PagerOnTouchEventFingerprint : Fingerprint(
    name = "onTouchEvent",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
    custom = { _, classDef ->
        classDef.superclass == RECYCLER_VIEW &&
            classDef.fields.any { it.type == VIEW_PAGER_2 }
    }
)
