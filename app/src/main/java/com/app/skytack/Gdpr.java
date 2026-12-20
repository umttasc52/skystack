package com.app.skytack;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.app.skytack.R;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;

public class Gdpr {
    private static final String TAG = "Gdpr";
    private static final long INITIAL_RETRY_MS = 30_000L;
    private static final long MAX_RETRY_MS = 5 * 60_000L;

    private Activity activity;
    private ConsentInformation consentInformation;
    private Runnable consentReadyCallback;
    private boolean callbackSent = false;
    private boolean requestInFlight = false;
    private int retryAttempt = 0;
    private final Handler retryHandler = new Handler(Looper.getMainLooper());
    private final Runnable retryRunnable = () -> {
        if (isActivityUsable() && !callbackSent) requestConsentInfo();
    };

    public void make(Activity activity, Runnable onConsentReady) {
        this.activity = activity;
        this.consentReadyCallback = onConsentReady;
        ErrorReporter.info("ad_diagnostics", "GDPR/UMP izin kontrolü başlatıldı.");

        if (!activity.getResources().getBoolean(R.bool.enable_gdpr)) {
            notifyIfAdsAllowed(true);
            return;
        }

        consentInformation = UserMessagingPlatform.getConsentInformation(activity);
        requestConsentInfo();
    }

    private void requestConsentInfo() {
        if (!isActivityUsable() || requestInFlight || callbackSent) return;

        ConsentRequestParameters params = new ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(
                        activity.getResources().getBoolean(R.bool.under_age))
                .build();

        requestInFlight = true;
        consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                () -> {
                    requestInFlight = false;
                    retryAttempt = 0;
                    retryHandler.removeCallbacks(retryRunnable);
                    if (!isActivityUsable()) return;

                    ErrorReporter.info("ad_diagnostics",
                            "UMP izin bilgisi alındı. canRequestAds="
                                    + consentInformation.canRequestAds());
                    notifyIfAdsAllowed(false);
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                            activity, this::onConsentFormFinished);
                },
                error -> {
                    requestInFlight = false;
                    Log.w(TAG, "Consent info update failed: " + error.getMessage());
                    ErrorReporter.warning("ad_diagnostics",
                            "UMP izin bilgisi alınamadı: " + error.getMessage());

                    // Previously stored consent may still permit ads while the refresh fails.
                    notifyIfAdsAllowed(false);
                    if (!callbackSent) scheduleRetry();
                }
        );
    }

    private void scheduleRetry() {
        if (!isActivityUsable() || callbackSent) return;
        int exponent = Math.min(retryAttempt++, 4);
        long delay = Math.min(INITIAL_RETRY_MS * (1L << exponent), MAX_RETRY_MS);
        retryHandler.removeCallbacks(retryRunnable);
        retryHandler.postDelayed(retryRunnable, delay);
        Log.i(TAG, "Retrying UMP consent update in " + delay + " ms");
    }

    private void onConsentFormFinished(@Nullable FormError error) {
        if (error != null) {
            Log.w(TAG, "Consent form error: " + error.getMessage());
            ErrorReporter.warning("ad_diagnostics",
                    "UMP izin formu hatası: " + error.getMessage());
        }
        notifyIfAdsAllowed(false);
        if (!callbackSent) scheduleRetry();
    }

    private void notifyIfAdsAllowed(boolean gdprDisabled) {
        if (callbackSent || !isActivityUsable()) return;
        if (gdprDisabled || (consentInformation != null && consentInformation.canRequestAds())) {
            callbackSent = true;
            retryHandler.removeCallbacks(retryRunnable);
            ErrorReporter.info("ad_diagnostics",
                    "Reklam isteğine izin verildi; SDK başlatma callback'i çalıştırılıyor.");
            if (consentReadyCallback != null) consentReadyCallback.run();
        }
    }

    public boolean canRequestAds() {
        if (activity == null) return false;
        return !activity.getResources().getBoolean(R.bool.enable_gdpr)
                || (consentInformation != null && consentInformation.canRequestAds());
    }

    public boolean isPrivacyOptionsRequired() {
        return consentInformation != null
                && consentInformation.getPrivacyOptionsRequirementStatus()
                == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
    }

    public void showPrivacyOptionsForm() {
        if (!isActivityUsable() || consentInformation == null || !isPrivacyOptionsRequired()) return;
        UserMessagingPlatform.showPrivacyOptionsForm(activity, error -> {
            if (error != null) Log.w(TAG, "Privacy options error: " + error.getMessage());
            if (activity instanceof MainActivity) {
                MainActivity mainActivity = (MainActivity) activity;
                if (mainActivity.manager != null) mainActivity.manager.refreshAdsForConsent();
            }
        });
    }

    private boolean isActivityUsable() {
        return activity != null && !activity.isFinishing()
                && (android.os.Build.VERSION.SDK_INT < 17 || !activity.isDestroyed());
    }

    public void onDestroy() {
        retryHandler.removeCallbacksAndMessages(null);
        activity = null;
        consentReadyCallback = null;
    }
}