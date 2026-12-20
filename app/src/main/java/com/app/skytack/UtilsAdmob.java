package com.app.skytack;

import android.content.Context;
import android.net.ConnectivityManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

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
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UtilsAdmob {
    private static final String TAG = "SkyStackAds";
    private static final String CONFIG_URL = "https://mobilprof.store/api/v1/apps/skystack";
    private static final long MAX_RETRY_MS = 5 * 60_000L;

    protected boolean is_testing;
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

    private boolean adsInitializationStarted;
    private Boolean lastConsentAllowed;
    private boolean bannerLoading;
    private boolean interstitialLoading;
    private boolean pendingInterstitialShow;
    private int bannerRetryAttempt;
    private int interstitialRetryAttempt;
    private final Handler adRetryHandler = new Handler(Looper.getMainLooper());
    private final Runnable bannerRetry = this::prepare_banner;
    private final Runnable interstitialRetry = this::prepare_inter;

    public void setContext(MainActivity act) {
        activity = act;
    }

    public void init() {
        if (activity == null) return;
        is_testing = activity.getResources().getBoolean(R.bool.is_testing);
        enable_banner = activity.getResources().getBoolean(R.bool.enable_banner);
        banner_at_bottom = activity.getResources().getBoolean(R.bool.banner_at_bottom);
        banner_not_overlap = activity.getResources().getBoolean(R.bool.banner_not_overlap);
        enable_inter = activity.getResources().getBoolean(R.bool.enable_inter);

        if (is_testing) {
            List<String> testDevices = new ArrayList<>();
            testDevices.add(AdRequest.DEVICE_ID_EMULATOR);
            MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                    .setTestDeviceIds(testDevices).build());
        }
        Log.i(TAG, "Ad settings: banner=" + enable_banner + ", interstitial=" + enable_inter);
        if (!enable_banner) hideBannerSpace();
    }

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
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setUseCaches(false);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("Cache-Control", "no-cache");
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) {
                    throw new IllegalStateException("MobilProf API HTTP " + status);
                }
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                        connection.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }

                JSONObject root = new JSONObject(body.toString());
                if (!root.optBoolean("success")) {
                    throw new IllegalStateException("MobilProf API returned success=false");
                }
                JSONObject app = root.getJSONObject("data").getJSONObject("app");
                String packageName = app.optString("package_name", "").trim();
                if (!activity.getPackageName().equals(packageName)) {
                    throw new IllegalStateException("Package mismatch: API=" + packageName
                            + ", installed=" + activity.getPackageName());
                }
                JSONObject admob = app.optJSONObject("admob");
                if (admob == null) throw new IllegalStateException("API admob object is missing");

                bannerAdUnitId = cleanId(admob.optString("banner_id", ""));
                interstitialAdUnitId = cleanId(admob.optString("interstitial_id", ""));
                Log.i(TAG, "Remote config OK. Banner ID present=" + (bannerAdUnitId != null)
                        + ", Interstitial ID present=" + (interstitialAdUnitId != null));
            } catch (Exception error) {
                bannerAdUnitId = null;
                interstitialAdUnitId = null;
                Log.e(TAG, "Unable to load ad configuration from MobilProf", error);
                ErrorReporter.error("mobilprof_config", "Reklam ayarları API üzerinden alınamadı", error);
            } finally {
                if (connection != null) connection.disconnect();
                if (activity != null && !activity.isFinishing() && onComplete != null) {
                    new Handler(Looper.getMainLooper()).post(onComplete);
                }
            }
        });
    }

    private String cleanId(String value) {
        if (value == null) return null;
        String id = value.trim();
        return id.isEmpty() || "null".equalsIgnoreCase(id) ? null : id;
    }

    public void startAdsIfAllowed() {
        if (activity == null || activity.isFinishing() || adsInitializationStarted) return;
        if (activity.gdpr != null && !activity.gdpr.canRequestAds()) return;

        adsInitializationStarted = true;
        lastConsentAllowed = true;
        Log.i(TAG, "Initializing Google Mobile Ads SDK");
        MobileAds.initialize(activity, (InitializationStatus status) -> {
            if (activity == null || activity.isFinishing()) return;
            Log.i(TAG, "Google Mobile Ads SDK initialized");
            prepare_banner();
            prepare_inter();
        });
    }

    private AdRequest createAdRequest() {
        return new AdRequest.Builder().build();
    }

    public void refreshAdsForConsent() {
        if (activity == null || activity.isFinishing()) return;
        boolean allowed = activity.gdpr == null || activity.gdpr.canRequestAds();
        if (!allowed) {
            if (lastConsentAllowed == null || lastConsentAllowed) {
                show_banner(false);
                mInterstitialAd = null;
                pendingInterstitialShow = false;
            }
            lastConsentAllowed = false;
            return;
        }
        if (lastConsentAllowed == null || !lastConsentAllowed) {
            lastConsentAllowed = true;
            if (!adsInitializationStarted) startAdsIfAllowed();
            else {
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
            if (mAdView != null) mAdView.setVisibility(Boolean.TRUE.equals(visible) ? View.VISIBLE : View.GONE);
        });
    }

    protected void prepare_banner() {
        if (!enable_banner || activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())
                || bannerLoading) return;

        if (bannerAdUnitId == null) {
            Log.e(TAG, "Banner not requested: MobilProf banner_id is empty");
            ErrorReporter.warning("admob_banner", "MobilProf API yanıtında banner_id boş.");
            return;
        }
        LinearLayout main = activity.findViewById(R.id.main);
        if (main == null) {
            Log.e(TAG, "Banner not requested: main layout was not found");
            return;
        }

        if (mAdView == null) {
            mAdView = new AdView(activity);
            mAdView.setAdSize(AdSize.BANNER);
            mAdView.setAdUnitId(bannerAdUnitId);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            if (banner_at_bottom) main.addView(mAdView, params);
            else main.addView(mAdView, 0, params);

            mAdView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    bannerLoading = false;
                    bannerRetryAttempt = 0;
                    mAdView.setVisibility(View.VISIBLE);
                    Log.i(TAG, "Banner loaded successfully");
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError error) {
                    bannerLoading = false;
                    Log.e(TAG, "Banner load failed. code=" + error.getCode()
                            + ", domain=" + error.getDomain()
                            + ", message=" + error.getMessage());
                    ErrorReporter.error("admob_banner", "Banner yüklenemedi: " + error.getMessage(), null);
                    scheduleBannerRetry();
                }

                @Override
                public void onAdImpression() {
                    Log.i(TAG, "Banner impression recorded");
                }
            });
        }

        if (!banner_not_overlap) {
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) mAdView.getLayoutParams();
            if (params != null) {
                params.setMargins(0, -140, 0, 0);
                mAdView.setLayoutParams(params);
            }
        }
        mAdView.setVisibility(View.VISIBLE);
        bannerLoading = true;
        Log.i(TAG, "Requesting banner ad");
        mAdView.loadAd(createAdRequest());
    }

    private void scheduleBannerRetry() {
        if (!enable_banner || activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        int exponent = Math.min(bannerRetryAttempt++, 5);
        long delayMs = Math.min(30_000L << exponent, MAX_RETRY_MS);
        adRetryHandler.removeCallbacks(bannerRetry);
        Log.i(TAG, "Retrying banner in " + delayMs + " ms");
        adRetryHandler.postDelayed(bannerRetry, delayMs);
    }

    protected void prepare_inter() {
        if (!enable_inter || activity == null || activity.isFinishing()
                || interstitialLoading || mInterstitialAd != null
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        if (interstitialAdUnitId == null) {
            Log.e(TAG, "Interstitial not requested: MobilProf interstitial_id is empty");
            ErrorReporter.warning("admob_interstitial", "MobilProf API yanıtında interstitial_id boş.");
            return;
        }
        adRetryHandler.removeCallbacks(interstitialRetry);
        interstitialLoading = true;
        Log.i(TAG, "Requesting interstitial ad");
        InterstitialAd.load(activity, interstitialAdUnitId, createAdRequest(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
                        interstitialLoading = false;
                        if (activity == null || activity.isFinishing()
                                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) {
                            mInterstitialAd = null;
                            pendingInterstitialShow = false;
                            return;
                        }
                        interstitialRetryAttempt = 0;
                        mInterstitialAd = ad;
                        Log.i(TAG, "Interstitial loaded successfully");
                        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                mInterstitialAd = null;
                                prepare_inter();
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError error) {
                                mInterstitialAd = null;
                                Log.e(TAG, "Interstitial show failed: " + error.getMessage());
                                ErrorReporter.error("admob_interstitial", "Interstitial gösterilemedi: " + error.getMessage(), null);
                                scheduleInterstitialRetry();
                            }

                            @Override
                            public void onAdShowedFullScreenContent() {
                                mInterstitialAd = null;
                            }
                        });
                        if (pendingInterstitialShow) {
                            pendingInterstitialShow = false;
                            showLoadedInterstitial();
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        interstitialLoading = false;
                        mInterstitialAd = null;
                        Log.e(TAG, "Interstitial load failed. code=" + error.getCode()
                                + ", domain=" + error.getDomain()
                                + ", message=" + error.getMessage());
                        ErrorReporter.error("admob_interstitial", "Interstitial yüklenemedi: " + error.getMessage(), null);
                        scheduleInterstitialRetry();
                    }
                });
    }

    private void scheduleInterstitialRetry() {
        if (!enable_inter || activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        int exponent = Math.min(interstitialRetryAttempt++, 5);
        long delayMs = Math.min(30_000L << exponent, MAX_RETRY_MS);
        adRetryHandler.removeCallbacks(interstitialRetry);
        Log.i(TAG, "Retrying interstitial in " + delayMs + " ms");
        adRetryHandler.postDelayed(interstitialRetry, delayMs);
    }

    public void show_inter() {
        if (activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        if (mInterstitialAd == null) {
            pendingInterstitialShow = true;
            Log.i(TAG, "Interstitial requested before ready; showing when load completes");
            if (!interstitialLoading) prepare_inter();
            return;
        }
        showLoadedInterstitial();
    }

    private void showLoadedInterstitial() {
        if (activity == null || activity.isFinishing() || mInterstitialAd == null) return;
        InterstitialAd ad = mInterstitialAd;
        mInterstitialAd = null;
        ad.show(activity);
    }

    public void on_pause() {
        if (mAdView != null && enable_banner) mAdView.pause();
    }

    public void on_resume() {
        if (mAdView != null && enable_banner) mAdView.resume();
    }

    public void on_destroy() {
        adRetryHandler.removeCallbacksAndMessages(null);
        if (mAdView != null) {
            mAdView.destroy();
            mAdView = null;
        }
        mInterstitialAd = null;
        pendingInterstitialShow = false;
        interstitialLoading = false;
        bannerLoading = false;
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
