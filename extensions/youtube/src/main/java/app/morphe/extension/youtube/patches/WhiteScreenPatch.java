package app.morphe.extension.youtube.patches;

import android.graphics.Color;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewParent;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Shows a plain white background instead of every video and every image.
 * Audio and everything else keep working as usual.
 * <p>
 * Videos are drawn by a {@link SurfaceView} or a {@link TextureView}. The patch calls
 * {@link #onVideoViewCreated(View)} right after every one of them is constructed:
 * <ul>
 *   <li>A SurfaceView shows its video in a separate surface below the app window, so a white
 *       drawable in the view overlay (drawn in the window, over the hole the view punches) hides it.</li>
 *   <li>A TextureView draws its video as a layer of the window. Its layer paint gets a color filter
 *       that turns every pixel white.</li>
 *   <li>The parent of the video view (the player area) gets a white background,
 *       so the bars around a video that does not fill the player are white too.</li>
 * </ul>
 * Images are replaced by URL with a white image.
 */
@SuppressWarnings("unused")
public final class WhiteScreenPatch {

    private static final boolean WHITE_SCREEN_ENABLED = Settings.WHITE_SCREEN.get();

    /**
     * A plain white PNG, stored in this repository.
     */
    private static final String WHITE_IMAGE_URL =
            "https://raw.githubusercontent.com/menipdf-svg/morphe-patches/main/assets/white-screen/white.png";

    /**
     * Turns every color white and keeps the alpha.
     */
    private static final ColorMatrixColorFilter WHITE_COLOR_FILTER = new ColorMatrixColorFilter(new float[]{
            0, 0, 0, 0, 255,
            0, 0, 0, 0, 255,
            0, 0, 0, 0, 255,
            0, 0, 0, 1, 0,
    });

    /**
     * Video views that already got the white cover.
     */
    private static final Set<View> coveredVideoViews =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    /**
     * Injection point. Called off the main thread and by multiple threads at the same time.
     *
     * @param originalURL Every image URL the app loads.
     */
    public static String overrideImageURL(String originalURL) {
        if (!WHITE_SCREEN_ENABLED || originalURL == null || originalURL.isEmpty()) {
            return originalURL;
        }

        return WHITE_IMAGE_URL;
    }

    /**
     * Injection point. Called right after a {@link SurfaceView} or a {@link TextureView}
     * constructor returns, for every instance of any class.
     */
    public static void onVideoViewCreated(@Nullable View videoView) {
        if (!WHITE_SCREEN_ENABLED || videoView == null) {
            return;
        }

        try {
            if (!coveredVideoViews.add(videoView)) {
                return;
            }

            final ColorDrawable whiteCover;
            if (videoView instanceof TextureView textureView) {
                // A TextureView does not draw its overlay, but it draws its layer with this paint.
                Paint whitePaint = new Paint();
                whitePaint.setColorFilter(WHITE_COLOR_FILTER);
                textureView.setLayerPaint(whitePaint);
                whiteCover = null;
            } else {
                whiteCover = new ColorDrawable(Color.WHITE);
                whiteCover.setBounds(0, 0, Math.max(0, videoView.getWidth()), Math.max(0, videoView.getHeight()));
                videoView.getOverlay().add(whiteCover);
            }

            videoView.addOnLayoutChangeListener((view, left, top, right, bottom,
                                                 oldLeft, oldTop, oldRight, oldBottom) -> {
                if (whiteCover != null) {
                    whiteCover.setBounds(0, 0, right - left, bottom - top);
                }
                whitenParent(view);
            });

            videoView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View view) {
                    whitenParent(view);
                }

                @Override
                public void onViewDetachedFromWindow(View view) {
                }
            });

            if (videoView.isAttachedToWindow()) {
                whitenParent(videoView);
            }

            Logger.printDebug(() -> "Covered video view: " + videoView.getClass().getName());
        } catch (Exception ex) {
            Logger.printException(() -> "onVideoViewCreated failure", ex);
        }
    }

    /**
     * The parent of a video view is the player area. A white background there
     * also hides the black bars around a video that does not fill the player.
     */
    private static void whitenParent(View videoView) {
        try {
            ViewParent parent = videoView.getParent();
            if (!(parent instanceof View parentView) || parentView.getId() == android.R.id.content) {
                return;
            }

            Drawable background = parentView.getBackground();
            if (background instanceof ColorDrawable colorDrawable
                    && colorDrawable.getColor() == Color.WHITE) {
                return;
            }

            parentView.setBackgroundColor(Color.WHITE);
        } catch (Exception ex) {
            Logger.printException(() -> "whitenParent failure", ex);
        }
    }

    /**
     * Injection point. Replaces {@link SurfaceView#setZOrderMediaOverlay(boolean)}.
     * A SurfaceView above the window cannot be covered, so it always stays below it.
     */
    public static void setZOrderMediaOverlay(SurfaceView surfaceView, boolean isMediaOverlay) {
        surfaceView.setZOrderMediaOverlay(!WHITE_SCREEN_ENABLED && isMediaOverlay);
    }

    /**
     * Injection point. Replaces {@link SurfaceView#setZOrderOnTop(boolean)}.
     * A SurfaceView above the window cannot be covered, so it always stays below it.
     */
    public static void setZOrderOnTop(SurfaceView surfaceView, boolean onTop) {
        surfaceView.setZOrderOnTop(!WHITE_SCREEN_ENABLED && onTop);
    }
}
