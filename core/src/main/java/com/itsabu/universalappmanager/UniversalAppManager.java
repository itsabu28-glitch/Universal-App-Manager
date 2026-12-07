package com.itsabu.universalappmanager;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Public entry point. Network work is backgrounded; callbacks are delivered on the main thread. */
public final class UniversalAppManager {
    private static final String PREFS_NAME = "uam_preferences";
    private static final String KEY_DONT_SHOW = "dont_show_welcome";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private UniversalAppManager() {}

    public interface ConfigCallback {
        void onLoaded(JSONObject config);
        void onError(Exception error);
    }

    public static void initialize(Context context, ConfigCallback callback) {
        if (context == null) {
            if (callback != null) MAIN.post(() -> callback.onError(new IllegalArgumentException("Context cannot be null")));
            return;
        }
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        final Context safeContext = app;
        EXECUTOR.execute(() -> {
            try {
                JSONObject config = ConfigClient.fetchConfigForPackage(safeContext, safeContext.getPackageName());
                if (callback != null) MAIN.post(() -> callback.onLoaded(config));
            } catch (Exception error) {
                if (callback != null) MAIN.post(() -> callback.onError(error));
            }
        });
    }

    /** Safe to call from any thread; popup UI is always created on the main thread. */
    public static void showWelcomeIfNeeded(Activity activity, JSONObject config) {
        if (activity == null) return;
        Runnable show = () -> WelcomePopup.showIfEnabled(activity, config);
        if (Looper.myLooper() == Looper.getMainLooper()) show.run();
        else activity.runOnUiThread(show);
    }

    public static boolean shouldShowWelcome(Context context) {
        return !prefs(context).getBoolean(KEY_DONT_SHOW, false);
    }

    public static void setDontShowWelcomeAgain(Context context, boolean dontShow) {
        prefs(context).edit().putBoolean(KEY_DONT_SHOW, dontShow).apply();
    }

    private static SharedPreferences prefs(Context context) {
        if (context == null) throw new IllegalArgumentException("Context cannot be null");
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        return app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
