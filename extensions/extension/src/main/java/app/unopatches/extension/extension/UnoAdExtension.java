package app.unopatches.extension.extension;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.VideoView;

/**
 * Runtime part of the UNO patches.
 *
 * <p>Two features are implemented here:</p>
 * <ul>
 *     <li><b>Dark Curtains</b> &mdash; the ad creative is hidden and the ad window is painted
 *     black, while the countdown and the close button stay visible and usable.</li>
 *     <li><b>Mute at sound</b> &mdash; the application audio stream is muted while an ad is on
 *     screen and restored afterwards.</li>
 * </ul>
 *
 * <p>Everything is guarded with try/catch, because a failure here must never crash the game.</p>
 */
public final class UnoAdExtension {

    private static final String TAG = "UNOPatches";

    /** Maximum depth of the view tree walk. */
    private static final int MAX_DEPTH = 32;

    /** Interval of the dialog watcher that restores the audio after the ad is closed. */
    private static final long WATCH_INTERVAL_MS = 500L;

    /** The watcher gives up after this time, so the audio can never stay muted forever. */
    private static final long WATCH_TIMEOUT_MS = 10 * 60 * 1000L;

    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static AudioManager audioManager;
    private static int savedVolume = -1;
    private static boolean muted;

    /** Last known activity, used when an ad event does not carry a context. */
    private static Context lastContext;

    private UnoAdExtension() {
    }

    /* ------------------------------------------------------------------ */
    /* Dark curtains                                                       */
    /* ------------------------------------------------------------------ */

    /**
     * Paints the ad window black and hides the ad creative.
     *
     * <p>Used for ad dialogs where the creative is a video or a web view. Image views are kept,
     * because they are used for the close button.</p>
     */
    public static void applyDarkCurtain(Dialog dialog) {
        applyDarkCurtain(dialog, null, null, false);
    }

    /**
     * Paints the ad window black and hides the ad creative.
     *
     * <p>Used for ad dialogs where the creative is an image view. The close button container and
     * the countdown view are kept, so the ad can still be closed the usual way.</p>
     */
    public static void applyDarkCurtain(Dialog dialog, View keepContainer, View keepCountDown) {
        applyDarkCurtain(dialog, keepContainer, keepCountDown, true);
    }

    /**
     * Paints the activity of a mediation network black and hides the ad creative.
     *
     * <p>Used for ads that are shown in an own activity, for example by the Google Mobile Ads SDK.
     * The ad view is added after the activity is created, so the curtain is applied a little later
     * and applied again, to also cover creatives that are loaded afterwards.</p>
     */
    public static void applyDarkCurtain(final android.app.Activity activity) {
        if (activity == null) return;

        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                paintBlack(activity);
            }
        }, 300L);

        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                paintBlack(activity);
            }
        }, 1500L);
    }

    private static void paintBlack(android.app.Activity activity) {
        try {
            Window window = activity.getWindow();
            if (window == null) return;

            View decor = window.getDecorView();
            decor.setBackgroundColor(Color.BLACK);

            hideCreative(decor, null, null, false, 0);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply the dark curtain", throwable);
        }
    }

    private static void applyDarkCurtain(
            Dialog dialog,
            View keepContainer,
            View keepCountDown,
            boolean hideImageViews
    ) {
        if (dialog == null) return;

        try {
            View root = contentRoot(dialog);
            if (root == null) return;

            // The window background is painted black, so the game is not visible behind the ad.
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            }
            root.setBackgroundColor(Color.BLACK);

            hideCreative(root, keepContainer, keepCountDown, hideImageViews, 0);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not apply the dark curtain", throwable);
        }
    }

    private static View contentRoot(Dialog dialog) {
        View content = dialog.findViewById(android.R.id.content);
        if (content != null) return content;

        Window window = dialog.getWindow();
        return window != null ? window.getDecorView() : null;
    }

    private static void hideCreative(
            View view,
            View keepContainer,
            View keepCountDown,
            boolean hideImageViews,
            int depth
    ) {
        if (view == null || depth > MAX_DEPTH) return;

        // The close button and the countdown are never hidden.
        if (view == keepContainer || view == keepCountDown) return;

        if (isMediaView(view)) {
            view.setVisibility(View.INVISIBLE);
            return;
        }

        if (hideImageViews && view instanceof ImageView) {
            view.setVisibility(View.INVISIBLE);
            return;
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) {
                hideCreative(
                        group.getChildAt(index),
                        keepContainer,
                        keepCountDown,
                        hideImageViews,
                        depth + 1
                );
            }
        }
    }

    private static boolean isMediaView(View view) {
        if (view instanceof VideoView
                || view instanceof WebView
                || view instanceof SurfaceView
                || view instanceof TextureView) {
            return true;
        }

        // Video players of other SDKs, for example the YouTube player.
        String name = view.getClass().getName();
        return name.contains("YouTubePlayerView") || name.contains("PlayerView");
    }

    /* ------------------------------------------------------------------ */
    /* Mute at sound                                                       */
    /* ------------------------------------------------------------------ */

    /** Remembers the activity, so ad events without a context can still mute the audio. */
    public static void setContext(Context context) {
        if (context != null) lastContext = context;
    }

    /** Mutes the application audio, for example when an ad dialog is created. */
    public static void muteAudio(Context context) {
        if (context != null) lastContext = context;

        Context target = context != null ? context : lastContext;
        if (target == null) return;

        try {
            if (audioManager == null) {
                audioManager = (AudioManager) target.getSystemService(Context.AUDIO_SERVICE);
                if (audioManager == null) return;
            }

            // Muting is idempotent, so the volume is only remembered once.
            if (!muted) {
                savedVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                muted = true;
            }

            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not mute the audio", throwable);
        }
    }

    /** Restores the application audio. */
    public static void unmuteAudio() {
        try {
            if (!muted) return;

            muted = false;
            if (audioManager == null || savedVolume < 0) return;

            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, savedVolume, 0);
            savedVolume = -1;
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not restore the audio", throwable);
        }
    }

    /**
     * Mutes the audio and restores it as soon as the ad dialog is gone.
     *
     * <p>Used for ad dialogs that do not report a close event to the application.</p>
     */
    public static void muteAudioAndWatchDialog(Dialog dialog) {
        if (dialog == null) return;

        try {
            muteAudio(dialog.getContext());
        } catch (Throwable throwable) {
            Log.w(TAG, "Could not mute the audio", throwable);
        }

        watchDialog(dialog, System.currentTimeMillis());
    }

    private static void watchDialog(final Dialog dialog, final long startedAt) {
        HANDLER.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (!dialog.isShowing()) {
                        unmuteAudio();
                        return;
                    }
                } catch (Throwable throwable) {
                    unmuteAudio();
                    return;
                }

                if (System.currentTimeMillis() - startedAt > WATCH_TIMEOUT_MS) {
                    unmuteAudio();
                    return;
                }

                HANDLER.postDelayed(this, WATCH_INTERVAL_MS);
            }
        }, WATCH_INTERVAL_MS);
    }
}
