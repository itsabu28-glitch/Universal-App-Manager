package com.itsabu.universalappmanager;

import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;
import java.net.URISyntaxException;

/** Strict validation for remotely supplied popup configuration. */
final class ConfigValidator {
    private static final int MAX_SOCIAL_LINKS = 10;
    private static final int MAX_URL_LENGTH = 2048;

    private ConfigValidator() {}

    static void validate(JSONObject config) {
        if (config == null || config.optInt("schemaVersion", -1) != 1) {
            throw new IllegalArgumentException("Unsupported configuration schema");
        }
        JSONObject popup = config.optJSONObject("popup");
        if (popup == null) throw new IllegalArgumentException("Missing popup configuration");
        required(popup, "title", 120);
        required(popup, "message", 2000);

        JSONArray links = config.optJSONArray("socialLinks");
        if (links != null) {
            if (links.length() > MAX_SOCIAL_LINKS) throw new IllegalArgumentException("Too many social links");
            for (int i = 0; i < links.length(); i++) {
                JSONObject link = links.optJSONObject(i);
                if (link == null) throw new IllegalArgumentException("Invalid social link");
                if (link.optString("label", "").length() > 40) throw new IllegalArgumentException("Social link label is too long");
                String url = link.optString("url", "").trim();
                if (url.isEmpty()) {
                    if (link.optBoolean("enabled", false)) throw new IllegalArgumentException("Enabled social links need a URL");
                } else if (!isValidHttpsUrl(url)) {
                    throw new IllegalArgumentException("Social links must use a valid HTTPS URL");
                }
            }
        }
    }

    static boolean isValidHttpsUrl(String value) {
        if (value == null || value.isEmpty() || value.length() > MAX_URL_LENGTH) return false;
        try {
            URI uri = new URI(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null && !uri.getHost().isEmpty()
                    && uri.getUserInfo() == null;
        } catch (URISyntaxException error) {
            return false;
        }
    }

    private static void required(JSONObject object, String key, int maxLength) {
        String value = object.optString(key, null);
        if (value == null || value.trim().isEmpty() || value.length() > maxLength) {
            throw new IllegalArgumentException("Invalid field: " + key);
        }
    }
}
