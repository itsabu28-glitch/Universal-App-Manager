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
        JSONObject update = config == null ? null : config.optJSONObject("update");
        if (update == null || !update.optBoolean("enabled", false)) {
            return new Result(Status.DISABLED, installedVersionCode, 0, "", "");
        }

        long latest = update.optLong("latestVersionCode", installedVersionCode);
        long minimum = update.optLong("minimumVersionCode", 0);
        if (latest < 0 || minimum < 0 || minimum > latest) {
            throw new IllegalArgumentException("Invalid update version policy");
        }

        String url = update.optString("downloadUrl", "").trim();
        if (!url.isEmpty() && !ConfigValidator.isValidHttpsUrl(url)) {
            throw new IllegalArgumentException("Update download URL must be a valid HTTPS URL");
        }
        Status status = installedVersionCode < minimum ? Status.MINIMUM_VERSION_REQUIRED
                : installedVersionCode < latest ? Status.UPDATE_AVAILABLE : Status.CURRENT;
        if (status != Status.CURRENT && url.isEmpty()) {
            throw new IllegalArgumentException("An update URL is required when an update is available");
        }

        String message = update.optString("message", "Update available");
        if (message.length() > 500) throw new IllegalArgumentException("Update message is too long");
        return new Result(status, latest, minimum, url, message);
    }
}
