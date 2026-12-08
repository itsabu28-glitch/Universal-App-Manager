package com.itsabu.universalappmanager;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

import org.json.JSONObject;

/**
 * Optional APK-patching entry point.
 *
 * Register this provider in the host manifest to initialize UAM automatically,
 * without editing or guessing the host app's launcher Activity Smali.
 */
public final class AutoInitProvider extends ContentProvider
        implements Application.ActivityLifecycleCallbacks {
    private Activity resumedActivity;
    private JSONObject loadedConfig;
    private boolean popupAttempted;

    @Override
    public boolean onCreate() {
        if (getContext() == null) return false;
        android.content.Context appContext = getContext().getApplicationContext();
        if (!(appContext instanceof Application)) return false;

        Application application = (Application) appContext;
        application.registerActivityLifecycleCallbacks(this);
        UniversalAppManager.initialize(application, new UniversalAppManager.ConfigCallback() {
            @Override
            public void onLoaded(JSONObject config) {
                loadedConfig = config;
                showWhenReady();
            }

            @Override
            public void onError(Exception error) {
                // Remote configuration is optional; never block the host app startup.
            }
        });
        return true;
    }

    private void showWhenReady() {
        Activity activity = resumedActivity;
        JSONObject config = loadedConfig;
        if (popupAttempted || activity == null || config == null
                || activity.isFinishing() || activity.isDestroyed()) return;

        // One attempt per process prevents repeated dialogs on Activity navigation.
        popupAttempted = true;
        UniversalAppManager.showWelcomeIfNeeded(activity, config);
    }

    @Override public void onActivityResumed(Activity activity) {
        resumedActivity = activity;
        showWhenReady();
    }

    @Override public void onActivityPaused(Activity activity) {
        if (resumedActivity == activity) resumedActivity = null;
    }

    @Override public void onActivityDestroyed(Activity activity) {
        if (resumedActivity == activity) resumedActivity = null;
    }

    @Override public void onActivityCreated(Activity activity, android.os.Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, android.os.Bundle state) {}
    @Override public void onActivityStopped(Activity activity) {}

    @Override public Cursor query(Uri uri, String[] projection, String selection,
                                 String[] selectionArgs, String sortOrder) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection,
                                String[] selectionArgs) { return 0; }
}
