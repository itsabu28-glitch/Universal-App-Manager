package com.itsabu.universalappmanager;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Fetches per-package JSON from the public app registry, with bounded responses and offline cache. */
final class ConfigClient {
    private static final String BASE = "https://raw.githubusercontent.com/itsabu28-glitch/Universal-App-Manager/main/";
    private static final int MAX_BYTES = 262144;
    private static final String PREFS = "uam_remote_config";

    private ConfigClient() {}

    static JSONObject fetchConfigForPackage(Context context, String packageName) throws Exception {
        if (context == null) throw new IllegalArgumentException("Context cannot be null");
        if (packageName == null || packageName.trim().isEmpty()) {
            throw new IllegalArgumentException("Package name cannot be empty");
        }
        Context appContext = context.getApplicationContext();
        if (appContext == null) appContext = context;
        final Context safeContext = appContext;
        String key = "config_" + packageName;

        try {
            JSONObject registry = getJson("config/apps.json");
            if (registry.optInt("schemaVersion", -1) != 1) {
                throw new PermanentConfigException("Unsupported registry schema");
            }
            JSONArray apps = registry.optJSONArray("apps");
            if (apps == null) throw new PermanentConfigException("Registry apps missing");

            String path = null;
            String expectedFingerprint = "";
            for (int i = 0; i < apps.length(); i++) {
                JSONObject app = apps.optJSONObject(i);
                if (app != null && packageName.equals(app.optString("packageName"))) {
                    if (!app.optBoolean("enabled", false)) {
                        throw new NotRegisteredException("This package is disabled in the app registry");
                    }
                    path = app.optString("configPath", "");
                    expectedFingerprint = app.optString("expectedSigningCertificateSha256", "").trim();
                    break;
                }
            }
            if (path == null) throw new NotRegisteredException("This package is not registered");
            if (!path.matches("config/[A-Za-z0-9._/-]+\\.json") || path.contains("..")) {
                throw new PermanentConfigException("Invalid config path");
            }

            if (!expectedFingerprint.isEmpty()) {
                if (!expectedFingerprint.matches("(?i)[0-9a-f]{64}")) {
                    throw new SecurityException("Invalid registered signing certificate fingerprint");
                }
                final AppIdentity identity;
                try {
                    identity = AppIdentity.read(safeContext);
                } catch (Exception verificationError) {
                    throw new SecurityException("Unable to verify installed app signing certificate", verificationError);
                }
                if (!packageName.equals(identity.packageName)
                        || !IntegrityVerifier.equalsDigest(identity.signingCertificateSha256, expectedFingerprint)) {
                    throw new SecurityException("Installed app signing certificate does not match the registry");
                }
            }

            JSONObject config = getJson(path);
            try {
                ConfigValidator.validate(config);
            } catch (IllegalArgumentException invalid) {
                throw new PermanentConfigException("Remote configuration failed validation", invalid);
            }
            safeContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(key, config.toString()).apply();
            return config;
        } catch (NotRegisteredException | SecurityException | PermanentConfigException error) {
            // Stale cache must never bypass registry decisions, identity checks, or invalid server data.
            throw error;
        } catch (Exception networkOrTransientError) {
            String cached = safeContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getString(key, null);
            if (cached != null) {
                JSONObject config = new JSONObject(cached);
                ConfigValidator.validate(config);
                return config;
            }
            throw networkOrTransientError;
        }
    }

    private static JSONObject getJson(String path) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(BASE + path).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/json");
            int status = connection.getResponseCode();
            if (status >= 300 && status < 400) {
                throw new PermanentConfigException("Unexpected config redirect HTTP " + status);
            }
            if (status >= 400 && status < 500) {
                throw new PermanentConfigException("Config HTTP " + status);
            }
            if (status < 200 || status >= 300) {
                throw new IOException("Temporary config HTTP " + status);
            }

            try (InputStream input = connection.getInputStream();
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (output.size() + count > MAX_BYTES) {
                        throw new PermanentConfigException("Config response too large");
                    }
                    output.write(buffer, 0, count);
                }
                try {
                    return new JSONObject(new String(output.toByteArray(), StandardCharsets.UTF_8));
                } catch (JSONException invalidJson) {
                    throw new PermanentConfigException("Config response is not valid JSON", invalidJson);
                }
            }
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static final class NotRegisteredException extends Exception {
        NotRegisteredException(String message) { super(message); }
    }

    private static final class PermanentConfigException extends Exception {
        PermanentConfigException(String message) { super(message); }
        PermanentConfigException(String message, Throwable cause) { super(message, cause); }
    }
}
