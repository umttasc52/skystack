package com.app.skytack;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Central HTTP transport for every MobilProf request made by the Android app.
 * All endpoints must use HTTPS and the configured MobilProf host.
 */
public final class MobilProfApi {
    private MobilProfApi() {}

    public static JSONObject getJson(String endpoint) throws IOException, JSONException {
        return requestJson("GET", endpoint, null);
    }

    public static JSONObject postJson(String endpoint, JSONObject payload)
            throws IOException, JSONException {
        if (payload == null) throw new IllegalArgumentException("payload must not be null");
        return requestJson("POST", endpoint, payload);
    }

    private static JSONObject requestJson(String method, String endpoint, JSONObject payload)
            throws IOException, JSONException {
        if (endpoint == null || endpoint.trim().isEmpty()) {
            throw new IllegalArgumentException("endpoint must not be empty");
        }

        URL url = new URL(endpoint);
        if (!"https".equalsIgnoreCase(url.getProtocol())
                || !url.getHost().equalsIgnoreCase("mobilprof.store")
                || url.getUserInfo() != null) {
            throw new IOException("Rejected non-MobilProf API URL");
        }

        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(ApiConfig.CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(ApiConfig.READ_TIMEOUT_MS);
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Cache-Control", "no-cache");
            connection.setRequestProperty("Pragma", "no-cache");

            if (payload != null) {
                byte[] body = payload.toString().getBytes(StandardCharsets.UTF_8);
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                connection.setFixedLengthStreamingMode(body.length);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body);
                    output.flush();
                }
            }

            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String response = stream == null ? "" : readLimited(stream);

            if (status < 200 || status >= 300) {
                throw new IOException("MobilProf HTTP " + status
                        + (response.isEmpty() ? "" : ": " + response));
            }
            if (response.trim().isEmpty()) {
                throw new IOException("MobilProf returned an empty response");
            }
            return new JSONObject(response);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String readLimited(InputStream input) throws IOException {
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int total = 0;
            int count;
            while ((count = stream.read(buffer)) != -1) {
                total += count;
                if (total > ApiConfig.MAX_RESPONSE_BYTES) {
                    throw new IOException("MobilProf response exceeds size limit");
                }
                output.write(buffer, 0, count);
            }
            return output.toString(StandardCharsets.UTF_8.name());
        }
    }
}
