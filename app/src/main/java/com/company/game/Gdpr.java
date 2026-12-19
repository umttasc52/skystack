package com.company.game;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.Nullable;

import com.company.game.R;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;

public class Gdpr {
    private static final String TAG = "Gdpr";
    private Activity activity;
    private ConsentInformation consentInformation;
    private Runnable consentReadyCallback;
    private boolean callbackSent = false;

    public void make(Activity activity, Runnable onConsentReady) {
        this.activity = activity;
        this.consentReadyCallback = onConsentReady;

        if (!activity.getResources().getBoolean(R.bool.enable_gdpr)) {
            notifyIfAdsAllowed(true);
            return;
        }

        ConsentRequestParameters params = new ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(activity.getResources().getBoolean(R.bool.under_age))
                .build();

        consentInformation = UserMessagingPlatform.getConsentInformation(activity);
        consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                () -> {
                    if (!isActivityUsable()) return;
                    notifyIfAdsAllowed(false);
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                            activity,
                            this::onConsentFormFinished
                    );
                },
                error -> {
                    Log.w(TAG, "Consent info update failed: " + error.getMessage());
                    notifyIfAdsAllowed(false);
                }
        );
    }

    private void onConsentFormFinished(@Nullable FormError error) {
        if (error != null) {
            Log.w(TAG, "Consent form error: " + error.getMessage());
        }
        notifyIfAdsAllowed(false);
    }

    private void notifyIfAdsAllowed(boolean gdprDisabled) {
        if (callbackSent || !isActivityUsable()) return;
        if (gdprDisabled || (consentInformation != null && consentInformation.canRequestAds())) {
            callbackSent = true;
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
        activity = null;
        consentReadyCallback = null;
    }
}
