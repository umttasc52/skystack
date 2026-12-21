package com.app.skytack;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONObject;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ErrorReporter {
    private static final String TAG = "SkyStackErrors";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Object RATE_LOCK = new Object();
    private static final long RATE_WINDOW_MS = 60_000L;
    private static final int MAX_NON_FATAL_PER_WINDOW = 20;

    private static long rateWindowStartedAt;
    private static int reportsInWindow;
    private static volatile Thread.UncaughtExceptionHandler previousHandler;
    private static volatile String versionName = "unknown";
    private static volatile String packageName = ApiConfig.EXPECTED_PACKAGE;

    private ErrorReporter() {}

    public static void install(Context context) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        packageName = appContext.getPackageName();
        try {
            PackageInfo info = appContext.getPackageManager().getPackageInfo(packageName, 0);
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

    public static void info(String source, String message) {
        // Informational diagnostics belong in logcat, not in the remote error table.
        if (message != null) Log.i(TAG, (source == null ? "android" : source) + ": " + message);
    }

    public static void warning(String source, String message) {
        report("warning", source, message, "");
    }

    public static void error(String source, String message, Throwable error) {
        report("error", source, message, stack(error));
    }

    private static void reportFatal(Thread thread, Throwable error) {
        String exceptionType = error == null ? "Unknown" : error.getClass().getName();
        send("fatal", "uncaught_exception", exceptionType, stack(error));
    }

    private static void report(String level, String source, String message, String trace) {
        if (message == null || message.trim().isEmpty() || !allowRemoteReport()) return;
        try {
            executor.execute(() -> send(level, source, message, trace));
        } catch (RuntimeException rejected) {
            Log.w(TAG, "Diagnostic queue is unavailable", rejected);
        }
    }

    private static boolean allowRemoteReport() {
        synchronized (RATE_LOCK) {
            long now = SystemClock.elapsedRealtime();
            if (now - rateWindowStartedAt >= RATE_WINDOW_MS || now < rateWindowStartedAt) {
                rateWindowStartedAt = now;
                reportsInWindow = 0;
            }
            if (reportsInWindow >= MAX_NON_FATAL_PER_WINDOW) {
                Log.w(TAG, "Remote diagnostic rate limit reached; report skipped");
                return false;
            }
            reportsInWindow++;
            return true;
        }
    }

    private static void send(String level, String source, String message, String trace) {
        try {
            JSONObject json = new JSONObject();
            json.put("package_name", packageName);
            json.put("level", level);
            json.put("source", sanitize(source == null ? "android" : source, 120));
            json.put("message", sanitize(message, 1000));
            json.put("stack", sanitize(trace == null ? "" : trace, 4000));
            json.put("version", sanitize(versionName, 80));
            json.put("android_sdk", Build.VERSION.SDK_INT);

            JSONObject response = MobilProfApi.postJson(ApiConfig.errorsUrl(), json);
            if (!response.optBoolean("success", false)) {
                Log.w(TAG, "MobilProf did not accept diagnostic report");
            }
        } catch (Exception uploadError) {
            Log.w(TAG, "Unable to upload diagnostic", uploadError);
        }
    }

    private static String sanitize(String value, int maxLength) {
        if (value == null) return "";
        String safe = value.replaceAll("(?i)(authorization|access[_-]?token|refresh[_-]?token|purchase[_-]?token|api[_-]?key|password|secret)(\\s*[:=]\\s*)[^\\s,;]+", "$1$2[REDACTED]");
        safe = safe.replaceAll("(?i)([?&](?:token|key|password|secret|email|phone)=)[^&\\s]+", "$1[REDACTED]");
        safe = safe.replaceAll("[\\p{Cntrl}&&[^\\r\\n\\t]]", "");
        return safe.length() > maxLength ? safe.substring(0, maxLength) : safe;
    }

    private static String stack(Throwable error) {
        if (error == null) return "";
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return sanitize(writer.toString(), 4000);
    }
}