package com.itsabu.universalappmanager;

import org.json.JSONArray;
import org.json.JSONObject;

/** Strict validation for remotely supplied popup and update configuration. */
final class ConfigValidator {
    private static final int MAX_SOCIAL_LINKS = 10;
    private static final int MAX_URL_LENGTH = 2048;
    private ConfigValidator() {}

    static void validate(JSONObject config) {
        if (config == null || config.optInt("schemaVersion", -1) != 1) throw new IllegalArgumentException("Unsupported configuration schema");
        JSONObject popup = config.optJSONObject("popup");
        if (popup == null) throw new IllegalArgumentException("Missing popup configuration");
        required(popup, "title", 120);
        required(popup, "message", 2000);

        JSONObject profile = config.optJSONObject("profile");
        if (profile != null) {
            boundedOptional(profile, "displayName", 80);
            boundedOptional(profile, "description", 500);
            String avatar = profile.optString("avatarUrl", "").trim();
            if (!avatar.isEmpty() && !isValidHttpsUrl(avatar)) throw new IllegalArgumentException("Profile avatar must use a valid HTTPS URL");
        }
        validateSocialLinks(config.optJSONArray("socialLinks"));
        validateUpdate(config.optJSONObject("update"));
    }

    private static void validateSocialLinks(JSONArray links) {
        if (links == null) return;
        if (links.length() > MAX_SOCIAL_LINKS) throw new IllegalArgumentException("Too many social links");
        for (int i = 0; i < links.length(); i++) {
            JSONObject link = links.optJSONObject(i);
            if (link == null) throw new IllegalArgumentException("Invalid social link");
            boundedOptional(link, "label", 40);
            String url = link.optString("url", "").trim();
            if (url.isEmpty()) {
                if (link.optBoolean("enabled", false)) throw new IllegalArgumentException("Enabled social links need a URL");
            } else if (!isValidHttpsUrl(url)) throw new IllegalArgumentException("Social links must use a valid HTTPS URL");
        }
    }

    private static void validateUpdate(JSONObject update) {
        if (update == null || !update.optBoolean("enabled", false)) return;
        long latest = requiredVersionCode(update, "latestVersionCode");
        long minimum = requiredVersionCode(update, "minimumVersionCode");
        if (minimum > latest) throw new IllegalArgumentException("Invalid update version policy");
        if (!isValidHttpsUrl(update.optString("downloadUrl", "").trim())) throw new IllegalArgumentException("Enabled update policy requires a valid HTTPS download URL");
        boundedOptional(update, "message", 500);
    }

    static long requiredVersionCode(JSONObject object, String key) {
        Object raw = object == null ? null : object.opt(key);
        if (!(raw instanceof Number)) throw new IllegalArgumentException("Missing or invalid version code: " + key);
        double value = ((Number) raw).doubleValue();
        long result = ((Number) raw).longValue();
        if (Double.isNaN(value) || Double.isInfinite(value) || value != (double) result || result < 0) {
            throw new IllegalArgumentException("Invalid version code: " + key);
        }
        return result;
    }

    static boolean isValidHttpsUrl(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_URL_LENGTH) return false;
        try {
            java.net.URI uri = new java.net.URI(value);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && !uri.getHost().isEmpty() && uri.getUserInfo() == null;
        } catch (java.net.URISyntaxException error) {
            return false;
        }
    }

    private static void required(JSONObject object, String key, int maxLength) {
        String value = object.optString(key, null);
        if (value == null || value.trim().isEmpty() || value.length() > maxLength) throw new IllegalArgumentException("Invalid field: " + key);
    }

    private static void boundedOptional(JSONObject object, String key, int maxLength) {
        if (object.optString(key, "").length() > maxLength) throw new IllegalArgumentException("Field too long: " + key);
    }
}
