package com.company.game;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.Nullable;

import com.company.R;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;

public class Gdpr {
    private static final String TAG = "Gdpr";
    private boolean underAge = false;
    private ConsentInformation consentInformation;
    private Activity activity;

    public void make(Activity activity) {
        if (!activity.getResources().getBoolean(R.bool.enable_gdpr)) {
            return;
        }

        this.activity = activity;
        underAge = activity.getResources().getBoolean(R.bool.under_age);

        ConsentRequestParameters params = new ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(underAge)
                .build();

        consentInformation = UserMessagingPlatform.getConsentInformation(activity);
        consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                () -> {
                    if (this.activity == null || this.activity.isFinishing()) return;
                    if (consentInformation.isConsentFormAvailable()) {
                        loadForm();
                    }
                },
                formError -> Log.w(TAG, "Consent information update failed: " + formError.getMessage())
        );
    }

    private void loadForm() {
        UserMessagingPlatform.loadConsentForm(
                activity,
                form -> {
                    if (activity == null || activity.isFinishing()) return;
                    if (consentInformation.getConsentStatus() == ConsentInformation.ConsentStatus.REQUIRED) {
                        form.show(activity, this::onFormDismissed);
                    }
                },
                error -> Log.w(TAG, "Consent form load failed: " + error.getMessage())
        );
    }

    private void onFormDismissed(@Nullable FormError error) {
        if (error != null) {
            Log.w(TAG, "Consent form dismissed with error: " + error.getMessage());
        }
        // Do not reload automatically: the UMP SDK retains the user's consent state.
    }

    public void showPrivacyOptionsForm() {
        if (activity == null || activity.isFinishing() || consentInformation == null) return;
        UserMessagingPlatform.showPrivacyOptionsForm(activity, error -> {
            if (error != null) {
                Log.w(TAG, "Privacy options form failed: " + error.getMessage());
            }
        });
    }

    public void onDestroy() {
        activity = null;
    }
}
