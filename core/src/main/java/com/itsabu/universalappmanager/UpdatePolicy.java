package com.itsabu.universalappmanager;

import org.json.JSONObject;

/** Evaluates update metadata only. The host app remains responsible for its update UX and installation. */
public final class UpdatePolicy {
    public enum Status { DISABLED, CURRENT, UPDATE_AVAILABLE, MINIMUM_VERSION_REQUIRED }

    public static final class Result {
        public final Status status;
        public final long latestVersionCode;
        public final long minimumVersionCode;
        public final String downloadUrl;
        public final String message;

        private Result(Status status, long latest, long minimum, String url, String message) {
            this.status = status;
            this.latestVersionCode = latest;
            this.minimumVersionCode = minimum;
            this.downloadUrl = url;
            this.message = message;
        }
    }

    private UpdatePolicy() {}

    public static Result evaluate(JSONObject config, long installedVersionCode) {
        if (installedVersionCode < 0) throw new IllegalArgumentException("Installed version code cannot be negative");
        if (config == null || !readBoolean(config, "enabled", true)) {
            return new Result(Status.DISABLED, installedVersionCode, 0, "", "");
        }

        if (!config.has("update")) {
            return new Result(Status.DISABLED, installedVersionCode, 0, "", "");
        }
        Object rawUpdate = config.opt("update");
        if (!(rawUpdate instanceof JSONObject)) throw new IllegalArgumentException("Update policy must be an object");
        JSONObject update = (JSONObject) rawUpdate;
        if (!readBoolean(update, "enabled", false)) {
            return new Result(Status.DISABLED, installedVersionCode, 0, "", "");
        }

        long latest = ConfigValidator.requiredVersionCode(update, "latestVersionCode");
        long minimum = ConfigValidator.requiredVersionCode(update, "minimumVersionCode");
        if (minimum > latest) throw new IllegalArgumentException("Invalid update version policy");

        String url = readString(update, "downloadUrl", "").trim();
        if (!ConfigValidator.isValidHttpsUrl(url)) {
            throw new IllegalArgumentException("Update download URL must be a valid HTTPS URL");
        }
        String message = readString(update, "message", "Update available");
        if (message.length() > 500) throw new IllegalArgumentException("Update message is too long");

        Status status = installedVersionCode < minimum ? Status.MINIMUM_VERSION_REQUIRED
                : installedVersionCode < latest ? Status.UPDATE_AVAILABLE : Status.CURRENT;
        return new Result(status, latest, minimum, url, message);
    }

    private static boolean readBoolean(JSONObject object, String key, boolean defaultValue) {
        if (!object.has(key)) return defaultValue;
        Object raw = object.opt(key);
        if (!(raw instanceof Boolean)) throw new IllegalArgumentException("Invalid boolean field: " + key);
        return (Boolean) raw;
    }

    private static String readString(JSONObject object, String key, String defaultValue) {
        if (!object.has(key)) return defaultValue;
        Object raw = object.opt(key);
        if (!(raw instanceof String)) throw new IllegalArgumentException("Invalid string field: " + key);
        return (String) raw;
    }
}
