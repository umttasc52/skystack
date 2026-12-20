package com.app.skytack;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.app.skytack.R;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public class UtilsAdmob {
    protected boolean is_testing;
    private static final String CONFIG_URL = "https://mobilprof.store/api/v1/apps/skystack";
    private String bannerAdUnitId;
    private String interstitialAdUnitId;
    private final ExecutorService configExecutor = Executors.newSingleThreadExecutor();
    protected boolean enable_banner = true;
    protected boolean enable_inter = true;
    protected boolean banner_at_bottom = true;
    protected boolean banner_not_overlap = true;
    protected AdView mAdView;
    protected MainActivity activity;
    protected InterstitialAd mInterstitialAd;
    private boolean adsInitializationStarted = false;
    private Boolean lastConsentAllowed = null;
    private final Handler adRetryHandler = new Handler(Looper.getMainLooper());
    private boolean interstitialLoading = false;
    private int interstitialRetryAttempt = 0;
    private final Runnable interstitialRetry = () -> {
        if (activity != null && !activity.isFinishing()
                && (activity.gdpr == null || activity.gdpr.canRequestAds())) {
            prepare_inter();
        }
    };

    public void setContext(MainActivity act) {
        activity = act;
    }

    @SuppressLint("HardwareIds")
    @SuppressWarnings("deprecation")
    public void init() {
        if (activity == null) return;

        is_testing = activity.getResources().getBoolean(R.bool.is_testing);
        enable_banner = activity.getResources().getBoolean(R.bool.enable_banner);
        banner_at_bottom = activity.getResources().getBoolean(R.bool.banner_at_bottom);
        banner_not_overlap = activity.getResources().getBoolean(R.bool.banner_not_overlap);
        enable_inter = activity.getResources().getBoolean(R.bool.enable_inter);
 
        bannerAdUnitId = activity.getString(R.string.id_banner);
        interstitialAdUnitId = activity.getString(R.string.id_inter);

        if (is_testing) {
            List<String> testDevices = new ArrayList<>();
            testDevices.add(AdRequest.DEVICE_ID_EMULATOR);
            MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                    .setTestDeviceIds(testDevices).build());
        }

        if (!enable_banner) hideBannerSpace();
    }

    /**
     * Reads this app's public configuration from MobilProf. Local resource IDs remain
     * the fallback when the endpoint is unavailable or returns a different package.
     */
    public void loadRemoteConfig(Runnable onComplete) {
        if (activity == null) {
            if (onComplete != null) onComplete.run();
            return;
        }
        configExecutor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(CONFIG_URL).openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setUseCaches(true);
                connection.setRequestProperty("Accept", "application/json");
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) {
                    throw new IllegalStateException("MobilProf API HTTP " + status);
                }
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), java.nio.charset.StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }
                JSONObject root = new JSONObject(body.toString());
                if (!root.optBoolean("success")) throw new IllegalStateException("MobilProf API response unsuccessful");
                JSONObject app = root.getJSONObject("data").getJSONObject("app");
                if (!activity.getPackageName().equals(app.optString("package_name"))) {
                    throw new IllegalStateException("MobilProf package name does not match this app");
                }
                JSONObject admob = app.optJSONObject("admob");
                if (admob != null) {
                    String banner = admob.optString("banner_id", "");
                    String interstitial = admob.optString("interstitial_id", "");
                    if (!banner.isEmpty()) bannerAdUnitId = banner;
                    if (!interstitial.isEmpty()) interstitialAdUnitId = interstitial;
                }
                Log.i("SkyStackAds", "MobilProf remote ad configuration loaded");
            } catch (Exception error) {
                Log.w("SkyStackAds", "Remote config unavailable; using local ad IDs", error);
            } finally {
                if (connection != null) connection.disconnect();
                if (activity != null && !activity.isFinishing() && onComplete != null) {
                    new Handler(Looper.getMainLooper()).post(onComplete);
                }
            }
        });
    }

    public void startAdsIfAllowed() {
        if (activity == null || activity.isFinishing() || adsInitializationStarted) return;
        if (activity.gdpr != null && !activity.gdpr.canRequestAds()) return;

        adsInitializationStarted = true;
        lastConsentAllowed = true;
        MobileAds.initialize(activity, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus status) {
                if (activity == null || activity.isFinishing()) return;
                prepare_banner();
                prepare_inter();
            }
        });
    }

    private AdRequest createAdRequest() {
        // UMP writes the consent signals used by the Google Mobile Ads SDK.
        return new AdRequest.Builder().build();
    }

    public void refreshAdsForConsent() {
        if (activity == null || activity.isFinishing()) return;
        boolean allowed = activity.gdpr == null || activity.gdpr.canRequestAds();
        if (!allowed) {
            if (lastConsentAllowed == null || lastConsentAllowed) {
                show_banner(false);
                mInterstitialAd = null;
            }
            lastConsentAllowed = false;
            return;
        }
        if (lastConsentAllowed == null || !lastConsentAllowed) {
            lastConsentAllowed = true;
            if (!adsInitializationStarted) {
                startAdsIfAllowed();
            } else {
                prepare_banner();
                prepare_inter();
            }
        }
    }

    private void hideBannerSpace() {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            if (mAdView != null) mAdView.setVisibility(View.GONE);
        });
    }

    protected void show_banner(Boolean visible) {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            if (mAdView != null) mAdView.setVisibility(visible ? View.VISIBLE : View.GONE);
        });
    }

    protected void prepare_banner() {
        if (!enable_banner || activity == null || activity.isFinishing()) return;
        LinearLayout main = activity.findViewById(R.id.main);
        if (main == null) return;

        if (mAdView == null) {
            if (bannerAdUnitId == null || bannerAdUnitId.trim().isEmpty()) {
                Log.w("SkyStackAds", "Banner ad unit ID is empty; banner was not created");
                return;
            }
            mAdView = new AdView(activity);
            mAdView.setAdSize(AdSize.BANNER);
            mAdView.setAdUnitId(bannerAdUnitId);
            mAdView.setId(R.id.adView);
            LinearLayout.LayoutParams bannerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            bannerParams.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            main.addView(mAdView, bannerParams);
        }

        if (!banner_at_bottom) {
            if (main.indexOfChild(mAdView) > 0) {
                main.removeView(mAdView);
                main.addView(mAdView, 0);
            }
        }

        if (!banner_not_overlap) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) mAdView.getLayoutParams();
            if (params != null) {
                params.setMargins(0, -140, 0, 0);
                mAdView.setLayoutParams(params);
            }
        }

        mAdView.setVisibility(View.VISIBLE);
        mAdView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError error) {
                Log.w("SkyStackAds", "Banner load failed: " + error.getMessage());
            }
        });
        mAdView.loadAd(createAdRequest());
    }

    protected void prepare_inter() {
        if (!enable_inter || activity == null || activity.isFinishing()
                || interstitialLoading || mInterstitialAd != null
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        adRetryHandler.removeCallbacks(interstitialRetry);
        interstitialLoading = true;
        String adUnitId = interstitialAdUnitId;
        if (adUnitId == null || adUnitId.isEmpty()) {
            interstitialLoading = false;
            return;
        }
        InterstitialAd.load(activity, adUnitId,
                createAdRequest(), new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
                        interstitialLoading = false;
                        if (activity == null || activity.isFinishing()
                                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) {
                            mInterstitialAd = null;
                            return;
                        }
                        interstitialRetryAttempt = 0;
                        mInterstitialAd = ad;
                        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                mInterstitialAd = null;
                                prepare_inter();
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError error) {
                                mInterstitialAd = null;
                                Log.w("SkyStackAds", "Interstitial show failed: " + error.getMessage());
                                scheduleInterstitialRetry();
                            }

                            @Override
                            public void onAdShowedFullScreenContent() {
                                mInterstitialAd = null;
                            }
                        });
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        interstitialLoading = false;
                        mInterstitialAd = null;
                        Log.w("SkyStackAds", "Interstitial load failed: " + error.getMessage());
                        scheduleInterstitialRetry();
                    }
                });
    }

    private void scheduleInterstitialRetry() {
        if (!enable_inter || activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        int exponent = Math.min(interstitialRetryAttempt++, 5);
        long delayMs = Math.min(30_000L << exponent, 5 * 60_000L);
        adRetryHandler.removeCallbacks(interstitialRetry);
        adRetryHandler.postDelayed(interstitialRetry, delayMs);
    }

    public void show_inter() {
        if (activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        if (mInterstitialAd == null) {
            Log.d("SkyStackAds", "Interstitial is not ready");
            return;
        }
        mInterstitialAd.show(activity);
    }

    public void on_pause() {
        if (mAdView != null && enable_banner) mAdView.pause();
    }

    public void on_resume() {
        if (mAdView != null && enable_banner) mAdView.resume();
    }

    public void on_destroy() {
        if (mAdView != null) {
            mAdView.destroy();
            mAdView = null;
        }
        mInterstitialAd = null;
        interstitialLoading = false;
        adRetryHandler.removeCallbacks(interstitialRetry);
        configExecutor.shutdownNow();
        activity = null;
    }

    @SuppressWarnings("deprecation")
    public boolean isConnectionAvailable() {
        if (activity == null) return false;
        ConnectivityManager cm = (ConnectivityManager) activity.getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm != null && cm.getActiveNetworkInfo() != null
                && cm.getActiveNetworkInfo().isConnectedOrConnecting();
    }
}
