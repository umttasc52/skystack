package com.app.skytack;

import android.content.Context;

/**
 * Single source of truth for the public MobilProf API configuration.
 * Do not put credentials or private server secrets in this class.
 */
public final class ApiConfig {
    public static final String BASE_URL = "https://mobilprof.store";
    public static final String APP_SLUG = "skystack";
    public static final String EXPECTED_PACKAGE = "com.app.skytack";

    public static final int CONNECT_TIMEOUT_MS = 10_000;
    public static final int READ_TIMEOUT_MS = 10_000;
    public static final int MAX_RESPONSE_BYTES = 256 * 1024;

    public static final String PREFS_NAME = "mobilprof_api_cache";
    public static final String KEY_LAST_GOOD_APP_CONFIG = "last_good_app_config";

    private ApiConfig() {}

    public static String appConfigUrl() {
        return BASE_URL + "/api/v1/apps/" + APP_SLUG;
    }

    public static String productsUrl() {\n        return BASE_URL + "/api/v1/apps/" + APP_SLUG + "/products";\n    }\n\n    public static String purchaseUrl() {
        return BASE_URL + "/api/v1/apps/" + APP_SLUG + "/purchase";
    }

    public static String restoreUrl() {
        return BASE_URL + "/api/v1/apps/" + APP_SLUG + "/restore";
    }

    public static String errorsUrl() {
        return BASE_URL + "/api/v1/apps/" + APP_SLUG + "/errors";
    }

    public static String privacyUrl() {
        return BASE_URL + "/privacy/" + APP_SLUG;
    }

    public static String termsUrl() {
        return BASE_URL + "/terms/" + APP_SLUG;
    }

    public static boolean isExpectedPackage(Context context) {
        return context != null && EXPECTED_PACKAGE.equals(context.getPackageName());
    }
}
