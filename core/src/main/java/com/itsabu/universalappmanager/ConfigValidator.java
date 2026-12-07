package com.itsabu.universalappmanager;

import org.json.JSONArray;
import org.json.JSONObject;

/** Strict validation for remotely supplied popup and update configuration. */
final class ConfigValidator {
    private static final int MAX_SOCIAL_LINKS = 10;
    private static final int MAX_URL_LENGTH = 2048;
    private ConfigValidator() {}

    static void validate(JSONObject config) {
        Object schema = config == null ? null : config.opt("schemaVersion");
        if (!(schema instanceof Number) || ((Number) schema).doubleValue() != 1.0d) {
            throw new IllegalArgumentException("Unsupported configuration schema");
        }
        optionalBoolean(config, "enabled", true);
        JSONObject popup = requiredObject(config, "popup");
        required(popup, "title", 120);
        required(popup, "message", 2000);
        optionalBoolean(popup, "enabled", true);
        optionalBoolean(popup, "showOnFirstLaunch", true);
        optionalBoolean(popup, "showAgainAfterClose", true);
        optionalBoolean(popup, "allowDontShowAgain", true);

        JSONObject profile = optionalObject(config, "profile");
        if (profile != null) {
            boundedOptional(profile, "displayName", 80);
            boundedOptional(profile, "description", 500);
            String avatar = optionalString(profile, "avatarUrl").trim();
            if (!avatar.isEmpty() && !isValidHttpsUrl(avatar)) {
                throw new IllegalArgumentException("Profile avatar must use a valid HTTPS URL");
            }
        }
        validateSocialLinks(optionalArray(config, "socialLinks"));
        validateUpdate(optionalObject(config, "update"));
    }

    private static void validateSocialLinks(JSONArray links) {
        if (links == null) return;
        if (links.length() > MAX_SOCIAL_LINKS) throw new IllegalArgumentException("Too many social links");
        for (int i = 0; i < links.length(); i++) {
            JSONObject link = links.optJSONObject(i);
            if (link == null) throw new IllegalArgumentException("Invalid social link");
            boundedOptional(link, "label", 40);
            boolean enabled = optionalBoolean(link, "enabled", false);
            String url = optionalString(link, "url").trim();
            if (url.isEmpty()) {
                if (enabled) throw new IllegalArgumentException("Enabled social links need a URL");
            } else if (!isValidHttpsUrl(url)) {
                throw new IllegalArgumentException("Social links must use a valid HTTPS URL");
            }
        }
    }

    private static void validateUpdate(JSONObject update) {
        if (update == null || !optionalBoolean(update, "enabled", false)) return;
        long latest = requiredVersionCode(update, "latestVersionCode");
        long minimum = requiredVersionCode(update, "minimumVersionCode");
        if (minimum > latest) throw new IllegalArgumentException("Invalid update version policy");
        if (!isValidHttpsUrl(optionalString(update, "downloadUrl").trim())) {
            throw new IllegalArgumentException("Enabled update policy requires a valid HTTPS download URL");
        }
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

    private static JSONObject requiredObject(JSONObject object, String key) {
        Object raw = object.opt(key);
        if (!(raw instanceof JSONObject)) throw new IllegalArgumentException("Invalid object field: " + key);
        return (JSONObject) raw;
    }

    private static JSONObject optionalObject(JSONObject object, String key) {
        if (!object.has(key)) return null;
        Object raw = object.opt(key);
        if (!(raw instanceof JSONObject)) throw new IllegalArgumentException("Invalid object field: " + key);
        return (JSONObject) raw;
    }

    private static JSONArray optionalArray(JSONObject object, String key) {
        if (!object.has(key)) return null;
        Object raw = object.opt(key);
        if (!(raw instanceof JSONArray)) throw new IllegalArgumentException("Invalid array field: " + key);
        return (JSONArray) raw;
    }

    private static void required(JSONObject object, String key, int maxLength) {
        Object raw = object.opt(key);
        if (!(raw instanceof String)) throw new IllegalArgumentException("Invalid field: " + key);
        String value = (String) raw;
        if (value.trim().isEmpty() || value.length() > maxLength) {
            throw new IllegalArgumentException("Invalid field: " + key);
        }
    }

    private static void boundedOptional(JSONObject object, String key, int maxLength) {
        String value = optionalString(object, key);
        if (value.length() > maxLength) throw new IllegalArgumentException("Field too long: " + key);
    }

    private static String optionalString(JSONObject object, String key) {
        if (!object.has(key)) return "";
        Object raw = object.opt(key);
        if (!(raw instanceof String)) throw new IllegalArgumentException("Invalid string field: " + key);
        return (String) raw;
    }

    private static boolean optionalBoolean(JSONObject object, String key, boolean defaultValue) {
        if (!object.has(key)) return defaultValue;
        Object raw = object.opt(key);
        if (!(raw instanceof Boolean)) throw new IllegalArgumentException("Invalid boolean field: " + key);
        return (Boolean) raw;
    }
}
