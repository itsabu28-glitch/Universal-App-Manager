package com.itsabu.universalappmanager;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Public entry point for host applications.
 *
 * Call initialize(context) after the host Activity has been created.
 * Network work runs on a background thread; callbacks return on the main thread.
 */
public final class UniversalAppManager {
    private static final String PREFS_NAME = "uam_preferences";
    private static final String KEY_DONT_SHOW = "dont_show_welcome";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private UniversalAppManager() {
    }

    public interface ConfigCallback {
        void onLoaded(JSONObject config);
        void onError(Exception error);
    }

    public static void initialize(Context context, ConfigCallback callback) {
        EXECUTOR.execute(() -> {
            try {
                JSONObject config = ConfigClient.fetchDefaultConfig();
                if (callback != null) {
                    MAIN.post(() -> callback.onLoaded(config));
                }
            } catch (Exception error) {
                if (callback != null) {
                    MAIN.post(() -> callback.onError(error));
                }
            }
        });
    }

    public static boolean shouldShowWelcome(Context context) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return !prefs.getBoolean(KEY_DONT_SHOW, false);
    }

    public static void setDontShowWelcomeAgain(Context context, boolean dontShow) {
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_DONT_SHOW, dontShow).apply();
    }
}
