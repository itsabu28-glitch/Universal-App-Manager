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
        if (popup == null) {
            throw new IllegalArgumentException("Missing popup configuration");
        }
        required(popup, "title", 120);
        required(popup, "message", 2000);

        JSONArray links = config.optJSONArray("socialLinks");
        if (links == null) return;
        if (links.length() > MAX_SOCIAL_LINKS) {
            throw new IllegalArgumentException("Too many social links");
        }

        for (int i = 0; i < links.length(); i++) {
            JSONObject link = links.optJSONObject(i);
            if (link == null) {
                throw new IllegalArgumentException("Invalid social link");
            }
            String label = link.optString("label", "");
            if (label.length() > 40) {
                throw new IllegalArgumentException("Social link label is too long");
            }

            String url = link.optString("url", "").trim();
            if (url.isEmpty()) {
                if (link.optBoolean("enabled", false)) {
                    throw new IllegalArgumentException("Enabled social links need a URL");
                }
                continue;
            }
            validateHttpsUrl(url);
        }
    }

    private static void validateHttpsUrl(String value) {
        if (value.length() > MAX_URL_LENGTH) {
            throw new IllegalArgumentException("Social link URL is too long");
        }
        try {
            URI uri = new URI(value);
            if (!"https".equalsIgnoreCase(uri.getScheme())
                    || uri.getHost() == null
                    || uri.getHost().isEmpty()
                    || uri.getUserInfo() != null) {
                throw new IllegalArgumentException("Social links must use a valid HTTPS URL");
            }
        } catch (URISyntaxException error) {
            throw new IllegalArgumentException("Invalid social link URL", error);
        }
    }

    private static void required(JSONObject object, String key, int maxLength) {
        String value = object.optString(key, null);
        if (value == null || value.trim().isEmpty() || value.length() > maxLength) {
            throw new IllegalArgumentException("Invalid field: " + key);
        }
    }
}
