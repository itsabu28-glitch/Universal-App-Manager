package com.itsabu.universalappmanager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Minimal HTTPS client for public GitHub Raw JSON configuration. */
final class ConfigClient {
    private static final String CONFIG_URL =
            "https://raw.githubusercontent.com/itsabu28-glitch/Universal-App-Manager/main/config/default.json";

    private ConfigClient() {
    }

    static JSONObject fetchDefaultConfig() throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(CONFIG_URL).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.setUseCaches(false);
            connection.setRequestProperty("Accept", "application/json");

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IllegalStateException("Config server returned HTTP " + status);
            }

            try (InputStream input = connection.getInputStream();
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }
                String json = new String(output.toByteArray(), StandardCharsets.UTF_8);
                return new JSONObject(json);
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
