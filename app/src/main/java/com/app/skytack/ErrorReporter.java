package com.app.skytack;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ErrorReporter {
    private static final String TAG = "SkyStackErrors";
    private static final String ENDPOINT = "https://mobilprof.store/api/v1/apps/skystack/errors";
    private static final String PACKAGE = "com.app.skytack";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static volatile Thread.UncaughtExceptionHandler previousHandler;
    private static volatile String versionName = "unknown";

    private ErrorReporter() {}

    public static void install(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            versionName = info.versionName != null ? info.versionName : "unknown";
        } catch (PackageManager.NameNotFoundException ignored) {
            versionName = "unknown";
        }
        if (previousHandler != null) return;
        previousHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            reportFatal(thread, error);
            if (previousHandler != null) previousHandler.uncaughtException(thread, error);
        });
    }

    public static void warning(String source, String message) {
        report("warning", source, message, "");
    }

    public static void error(String source, String message, Throwable error) {
        report("error", source, message, stack(error));
    }

    private static void reportFatal(Thread thread, Throwable error) {
        send("fatal", "uncaught_exception", thread.getName() + ": " + error, stack(error));
    }

    private static void report(String level, String source, String message, String trace) {
        if (message == null || message.trim().isEmpty()) return;
        executor.execute(() -> send(level, source, message, trace));
    }

    private static void send(String level, String source, String message, String trace) {
        HttpURLConnection connection = null;
        try {
            JSONObject json = new JSONObject();
            json.put("package_name", PACKAGE);
            json.put("level", level);
            json.put("source", source);
            json.put("message", message);
            json.put("stack", trace);
            json.put("version", versionName);
            json.put("device", Build.MANUFACTURER + " " + Build.MODEL + " / Android " + Build.VERSION.SDK_INT);
            connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            byte[] body = json.toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(body.length);
            try (OutputStream out = connection.getOutputStream()) { out.write(body); }
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) Log.w(TAG, "Error upload HTTP " + status);
        } catch (Exception uploadError) {
            Log.w(TAG, "Unable to upload diagnostic", uploadError);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String stack(Throwable error) {
        if (error == null) return "";
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        String value = writer.toString();
        return value.length() > 6500 ? value.substring(0, 6500) : value;
    }
}
