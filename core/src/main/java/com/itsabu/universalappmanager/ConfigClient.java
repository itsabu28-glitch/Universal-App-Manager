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
import java.util.HashSet;
import java.util.Set;

/** Fetches per-package JSON from the public app registry, with bounded responses and offline cache. */
final class ConfigClient {
    private static final String BASE = "https://raw.githubusercontent.com/itsabu28-glitch/Universal-App-Manager/main/";
    private static final int MAX_BYTES = 262144;
    private static final long MAX_STALE_CACHE_AGE_MS = 7L * 24 * 60 * 60 * 1000;
    private static final String PREFS = "uam_remote_config";
    private static final String CACHE_TIME_SUFFIX = "_saved_at";
    private static final String PACKAGE_PATTERN = "[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+";

    private ConfigClient() {}

    static JSONObject fetchConfigForPackage(Context context, String packageName) throws Exception {
        if (context == null) throw new IllegalArgumentException("Context cannot be null");
        if (packageName == null || !packageName.matches(PACKAGE_PATTERN)) {
            throw new IllegalArgumentException("Invalid Android package name");
        }
        Context appContext = context.getApplicationContext();
        if (appContext == null) appContext = context;
        final Context safeContext = appContext;
        String key = "config_" + packageName;

        try {
            RegistryEntry entry = resolveRegistryEntry(getJson("config/apps.json"), packageName);
            if (!entry.expectedFingerprint.isEmpty()) {
                final AppIdentity identity;
                try {
                    identity = AppIdentity.read(safeContext);
                } catch (Exception verificationError) {
                    throw new SecurityException("Unable to verify installed app signing certificate", verificationError);
                }
                if (!packageName.equals(identity.packageName)
                        || !IntegrityVerifier.equalsDigest(identity.signingCertificateSha256, entry.expectedFingerprint)) {
                    throw new SecurityException("Installed app signing certificate does not match the registry");
                }
            }

            JSONObject config = validateRemoteConfig(getJson(entry.configPath));
            safeContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString(key, config.toString())
                    .putLong(key + CACHE_TIME_SUFFIX, System.currentTimeMillis())
                    .apply();
            return config;
        } catch (NotRegisteredException | SecurityException | PermanentConfigException error) {
            // Stale cache must never bypass registry decisions, identity checks, or invalid server data.
            throw error;
        } catch (IOException networkOrTransientError) {
            android.content.SharedPreferences prefs =
                    safeContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String cached = prefs.getString(key, null);
            long savedAt = prefs.getLong(key + CACHE_TIME_SUFFIX, 0L);
            if (cached != null && isCacheFresh(savedAt, System.currentTimeMillis())) {
                JSONObject config = new JSONObject(cached);
                ConfigValidator.validate(config);
                return config;
            }
            throw networkOrTransientError;
        }
    }

    static JSONObject validateRemoteConfig(JSONObject config) throws PermanentConfigException {
        try {
            ConfigValidator.validate(config);
            return config;
        } catch (IllegalArgumentException invalid) {
            throw new PermanentConfigException("Remote configuration failed validation", invalid);
        }
    }

    static boolean isCacheFresh(long savedAtMillis, long nowMillis) {
        if (savedAtMillis <= 0 || nowMillis < savedAtMillis) return false;
        return nowMillis - savedAtMillis <= MAX_STALE_CACHE_AGE_MS;
    }

    static boolean isTransientHttpStatus(int status) {
        return status == 408 || status == 425 || status == 429 || status >= 500;
    }

    static RegistryEntry resolveRegistryEntry(JSONObject registry, String packageName) throws Exception {
        Object schema = registry == null ? null : registry.opt("schemaVersion");
        if (!(schema instanceof Number) || ((Number) schema).doubleValue() != 1.0d) {
            throw new PermanentConfigException("Unsupported registry schema");
        }
        Object rawApps = registry.opt("apps");
        if (!(rawApps instanceof JSONArray)) throw new PermanentConfigException("Registry apps missing or invalid");

        JSONArray apps = (JSONArray) rawApps;
        RegistryEntry found = null;
        Set<String> seenIds = new HashSet<>();
        Set<String> seenPackages = new HashSet<>();
        for (int i = 0; i < apps.length(); i++) {
            Object rawEntry = apps.opt(i);
            if (!(rawEntry instanceof JSONObject)) throw new PermanentConfigException("Invalid registry entry");
            JSONObject app = (JSONObject) rawEntry;
            String id = requiredString(app, "id");
            String registeredPackage = requiredString(app, "packageName");
            Object rawEnabled = app.opt("enabled");
            if (!(rawEnabled instanceof Boolean)) throw new PermanentConfigException("Invalid registry enabled flag");
            String path = requiredString(app, "configPath");
            String fingerprint = optionalString(app, "expectedSigningCertificateSha256").trim();

            if (!id.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,63}")) {
                throw new PermanentConfigException("Invalid registry entry id");
            }
            if (!registeredPackage.matches(PACKAGE_PATTERN)) {
                throw new PermanentConfigException("Invalid registered Android package name");
            }
            if (!path.matches("config/[A-Za-z0-9._/-]+\\.json") || path.contains("..")) {
                throw new PermanentConfigException("Invalid config path");
            }
            if (!fingerprint.isEmpty() && !fingerprint.matches("(?i)[0-9a-f]{64}")) {
                throw new PermanentConfigException("Invalid registered signing certificate fingerprint");
            }
            if (!seenIds.add(id)) throw new PermanentConfigException("Duplicate registry entry id");
            if (!seenPackages.add(registeredPackage)) {
                throw new PermanentConfigException("Duplicate package registration");
            }
            if (!packageName.equals(registeredPackage)) continue;
            if (!((Boolean) rawEnabled)) throw new NotRegisteredException("This package is disabled in the app registry");
            found = new RegistryEntry(id, path, fingerprint);
        }
        if (found == null) throw new NotRegisteredException("This package is not registered");
        return found;
    }

    private static String requiredString(JSONObject object, String key) throws PermanentConfigException {
        Object raw = object.opt(key);
        if (!(raw instanceof String) || ((String) raw).trim().isEmpty()) {
            throw new PermanentConfigException("Missing or invalid registry field: " + key);
        }
        return ((String) raw).trim();
    }

    private static String optionalString(JSONObject object, String key) throws PermanentConfigException {
        if (!object.has(key)) return "";
        Object raw = object.opt(key);
        if (!(raw instanceof String)) throw new PermanentConfigException("Invalid registry field: " + key);
        return (String) raw;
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
            if (status >= 400 && status < 500 && !isTransientHttpStatus(status)) {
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

    static final class RegistryEntry {
        final String id;
        final String configPath;
        final String expectedFingerprint;
        RegistryEntry(String id, String configPath, String expectedFingerprint) {
            this.id = id;
            this.configPath = configPath;
            this.expectedFingerprint = expectedFingerprint;
        }
    }

    private static final class NotRegisteredException extends Exception {
        NotRegisteredException(String message) { super(message); }
    }

    static final class PermanentConfigException extends Exception {
        PermanentConfigException(String message) { super(message); }
        PermanentConfigException(String message, Throwable cause) { super(message, cause); }
    }
}
