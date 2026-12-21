package com.app.skytack;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UtilsAdmob {
    private static final String TAG = "SkyStackAds";
    private static final long MAX_RETRY_MS = 5 * 60_000L;

    protected boolean is_testing;
    private String bannerAdUnitId;
    private String interstitialAdUnitId;
    private final ExecutorService configExecutor = Executors.newSingleThreadExecutor();
    protected boolean enable_banner = true;
    protected boolean enable_inter = true;
    private boolean bannerEnabledByConfig = true;
    private boolean interstitialEnabledByConfig = true;
    protected boolean banner_at_bottom = true;
    protected boolean banner_not_overlap = true;
    protected AdView mAdView;
    protected MainActivity activity;
    protected InterstitialAd mInterstitialAd;

    private boolean noAdsEntitlement;
    private boolean adsInitializationStarted;
    private Boolean lastConsentAllowed;
    private boolean bannerLoading;
    private boolean interstitialLoading;
    private boolean bannerConfigWarningSent;
    private boolean interstitialConfigWarningSent;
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
        bannerEnabledByConfig = enable_banner;
        interstitialEnabledByConfig = enable_inter;

        if (is_testing) {
            List<String> testDevices = new ArrayList<>();
            testDevices.add(AdRequest.DEVICE_ID_EMULATOR);
            MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                    .setTestDeviceIds(testDevices).build());
        }
        Log.i(TAG, "Ad settings: banner=" + enable_banner + ", interstitial=" + enable_inter);
        if (!enable_banner) hideBannerSpace();
    }

    /**
     * Loads the current app configuration. The last validated response is retained
     * locally so a temporary network/API outage does not erase working ad settings.
     */
    public void loadRemoteConfig(Runnable onComplete) {
        final MainActivity target = activity;
        if (target == null || target.isFinishing()) {
            if (onComplete != null) new Handler(Looper.getMainLooper()).post(onComplete);
            return;
        }

        try {
            configExecutor.execute(() -> {
                JSONObject config = null;
                Exception networkError = null;
                try {
                    JSONObject response = MobilProfApi.getJson(ApiConfig.appConfigUrl());
                    validateAndApplyResponse(response, target);
                    config = response;
                    target.getSharedPreferences(ApiConfig.PREFS_NAME, Context.MODE_PRIVATE)
                            .edit()
                            .putString(ApiConfig.KEY_LAST_GOOD_APP_CONFIG, response.toString())
                            .apply();
                    Log.i(TAG, "Remote app configuration loaded and cached");
                    ErrorReporter.info("ad_diagnostics", "MobilProf reklam yapılandırması alındı. Banner=" + (bannerAdUnitId != null) + ", Interstitial=" + (interstitialAdUnitId != null));
                } catch (Exception error) {
                    networkError = error;
                    Log.w(TAG, "Live MobilProf config unavailable; checking last known-good config", error);
                    SharedPreferences preferences = target.getSharedPreferences(
                            ApiConfig.PREFS_NAME, Context.MODE_PRIVATE);
                    String cached = preferences.getString(ApiConfig.KEY_LAST_GOOD_APP_CONFIG, null);
                    if (cached != null && !cached.trim().isEmpty()) {
                        try {
                            JSONObject cachedResponse = new JSONObject(cached);
                            validateAndApplyResponse(cachedResponse, target);
                            config = cachedResponse;
                            Log.i(TAG, "Using last known-good MobilProf configuration");
                        } catch (Exception cacheError) {
                            Log.e(TAG, "Cached MobilProf configuration is invalid", cacheError);
                        }
                    }
                }

                if (config == null) {
                    bannerAdUnitId = null;
                    interstitialAdUnitId = null;
                    ErrorReporter.error("mobilprof_config",
                            "Canlı ve önbelleğe alınmış MobilProf yapılandırması kullanılamadı",
                            networkError);
                } else if (networkError != null) {
                    ErrorReporter.warning("mobilprof_config",
                            "MobilProf bağlantısı başarısız; son geçerli yapılandırma kullanıldı.");
                }

                if (onComplete != null) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (activity == target && !target.isFinishing()
                                && (android.os.Build.VERSION.SDK_INT < 17 || !target.isDestroyed())) {
                            onComplete.run();
                        }
                    });
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            Log.w(TAG, "Configuration executor is already closed");
        }
    }

    private void validateAndApplyResponse(JSONObject root, Context context) throws Exception {
        if (root == null || !root.optBoolean("success", false)) {
            throw new IllegalStateException("MobilProf response success flag is false or missing");
        }
        JSONObject data = root.optJSONObject("data");
        JSONObject app = data == null ? null : data.optJSONObject("app");
        if (app == null) throw new IllegalStateException("MobilProf data.app is missing");

        String slug = app.optString("slug", "").trim();
        if (!ApiConfig.APP_SLUG.equals(slug)) {
            throw new IllegalStateException("MobilProf app slug does not match this application");
        }
        String packageName = app.optString("package_name", "").trim();
        if (!context.getPackageName().equals(packageName)
                || !ApiConfig.EXPECTED_PACKAGE.equals(packageName)) {
            throw new IllegalStateException("MobilProf package name does not match installed application");
        }

        JSONObject billing = app.optJSONObject("billing");
        if (billing != null && activity != null && activity.purchases != null) {
            activity.purchases.setProductId(billing.optString("product_id", "skystack_no_ads"));
        }

        JSONObject admob = app.optJSONObject("admob");
        if (admob == null) throw new IllegalStateException("MobilProf data.app.admob is missing");

        String banner = cleanAdUnitId(admob.optString("banner_id", null));
        String interstitial = cleanAdUnitId(admob.optString("interstitial_id", null));
        bannerAdUnitId = banner;
        interstitialAdUnitId = interstitial;
        bannerConfigWarningSent = false;
        interstitialConfigWarningSent = false;
    }

    private String cleanAdUnitId(String value) {
        if (value == null) return null;
        String id = value.trim();
        if (id.isEmpty() || "null".equalsIgnoreCase(id)) return null;
        if (!id.matches("^ca-app-pub-[0-9]{16}/[0-9]{10}$")) {
            throw new IllegalArgumentException("MobilProf returned an invalid AdMob ad unit ID");
        }
        return id;
    }

    public void setNoAdsEntitlement(boolean enabled) {
        noAdsEntitlement = enabled;
        enable_banner = !enabled && bannerEnabledByConfig;
        enable_inter = !enabled && interstitialEnabledByConfig;

        if (enabled) {
            adRetryHandler.removeCallbacksAndMessages(null);
            mInterstitialAd = null;
            interstitialLoading = false;
            bannerLoading = false;
            if (mAdView != null) {
                FrameLayout slot = activity == null ? null : activity.findViewById(R.id.banner_container);
                if (slot != null) slot.removeView(mAdView);
                mAdView.destroy();
                mAdView = null;
            }
            hideBannerSpace();
            return;
        }

        // Restore the configured ad switches if entitlement state is refreshed.
        // A previously granted entitlement must not permanently disable ads if a
        // later verified state says the user is not entitled.
        if (adsInitializationStarted && activity != null && !activity.isFinishing()
                && (activity.gdpr == null || activity.gdpr.canRequestAds())) {
            prepare_banner();
            prepare_inter();
        }
    }

    public void startAdsIfAllowed() {
        if (noAdsEntitlement) return;
        if (activity == null || activity.isFinishing() || adsInitializationStarted) return;
        if (activity.gdpr != null && !activity.gdpr.canRequestAds()) {
            ErrorReporter.warning("ad_diagnostics", "SDK başlatılmadı: GDPR/UMP reklam isteğine henüz izin vermiyor.");
            return;
        }

        adsInitializationStarted = true;
        lastConsentAllowed = true;
        Log.i(TAG, "Initializing Google Mobile Ads SDK");
        ErrorReporter.info("ad_diagnostics", "Google Mobile Ads SDK başlatılıyor.");
        MobileAds.initialize(activity, (InitializationStatus status) -> {
            if (activity == null || activity.isFinishing()) return;
            Log.i(TAG, "Google Mobile Ads SDK initialized");
            ErrorReporter.info("ad_diagnostics", "Google Mobile Ads SDK başlatıldı. Adapter durumları: " + status.getAdapterStatusMap());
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
            FrameLayout slot = activity.findViewById(R.id.banner_container);
            if (slot != null) slot.setVisibility(View.GONE);
        });
    }

    protected void show_banner(Boolean visible) {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            if (mAdView != null) {
                boolean show = Boolean.TRUE.equals(visible);
                mAdView.setVisibility(show ? View.VISIBLE : View.GONE);
                FrameLayout slot = activity.findViewById(R.id.banner_container);
                if (slot != null) slot.setVisibility(show ? View.VISIBLE : View.GONE);
            }
        });
    }

    protected void prepare_banner() {
        if (noAdsEntitlement || !enable_banner || activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())
                || bannerLoading) return;

        if (bannerAdUnitId == null) {
            if (!bannerConfigWarningSent) {
                bannerConfigWarningSent = true;
                Log.w(TAG, "Banner not requested: MobilProf banner_id is empty");
                ErrorReporter.warning("ad_diagnostics", "Banner isteği gönderilmedi: reklam birimi kimliği boş.");
                ErrorReporter.warning("admob_banner", "MobilProf API yanıtında banner_id boş.");
            }
            hideBannerSpace();
            return;
        }

        FrameLayout bannerSlot = activity.findViewById(R.id.banner_container);
        if (bannerSlot == null) {
            Log.e(TAG, "Banner not requested: banner container was not found");
            ErrorReporter.error("ad_diagnostics", "Banner isteği gönderilmedi: banner_container bulunamadı.", null);
            return;
        }

        if (mAdView == null) {
            mAdView = new AdView(activity);
            int widthDp = (int) (activity.getResources().getDisplayMetrics().widthPixels
                    / activity.getResources().getDisplayMetrics().density);
            AdSize adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                    activity, Math.max(1, widthDp));
            mAdView.setAdSize(adaptiveSize);
            mAdView.setAdUnitId(bannerAdUnitId);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    android.view.Gravity.CENTER);
            bannerSlot.addView(mAdView, params);

            mAdView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    bannerLoading = false;
                    bannerRetryAttempt = 0;
                    if (mAdView != null) mAdView.setVisibility(View.VISIBLE);
                    FrameLayout slot = activity.findViewById(R.id.banner_container);
                    if (slot != null) slot.setVisibility(View.VISIBLE);
                    Log.i(TAG, "Adaptive anchored banner loaded successfully");
                    ErrorReporter.info("ad_diagnostics", "Uyarlanabilir alt banner başarıyla yüklendi.");
                }

                @Override
                public void onAdFailedToLoad(@NonNull LoadAdError error) {
                    bannerLoading = false;
                    if (mAdView != null) mAdView.setVisibility(View.GONE);
                    FrameLayout slot = activity.findViewById(R.id.banner_container);
                    if (slot != null) slot.setVisibility(View.GONE);
                    Log.e(TAG, "Banner load failed. code=" + error.getCode()
                            + ", domain=" + error.getDomain()
                            + ", message=" + error.getMessage());
                    ErrorReporter.error("admob_banner",
                            "Banner yüklenemedi. code=" + error.getCode() + ", domain=" + error.getDomain() + ", message=" + error.getMessage(), null);
                    scheduleBannerRetry();
                }

                @Override
                public void onAdImpression() {
                    Log.i(TAG, "Banner impression recorded");
                }
            });
        }
        mAdView.setVisibility(View.GONE);
        bannerLoading = true;
        Log.i(TAG, "Requesting banner ad");
        ErrorReporter.info("ad_diagnostics", "Banner reklam isteği Google'a gönderildi.");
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
        if (noAdsEntitlement || !enable_inter || activity == null || activity.isFinishing()
                || interstitialLoading || mInterstitialAd != null
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        if (interstitialAdUnitId == null) {
            if (!interstitialConfigWarningSent) {
                interstitialConfigWarningSent = true;
                Log.w(TAG, "Interstitial not requested: MobilProf interstitial_id is empty");
                ErrorReporter.warning("ad_diagnostics", "Interstitial isteği gönderilmedi: reklam birimi kimliği boş.");
                ErrorReporter.warning("admob_interstitial",
                        "MobilProf API yanıtında interstitial_id boş.");
            }
            return;
        }

        adRetryHandler.removeCallbacks(interstitialRetry);
        interstitialLoading = true;
        Log.i(TAG, "Requesting interstitial ad");
        ErrorReporter.info("ad_diagnostics", "Interstitial reklam isteği Google'a gönderildi.");
        InterstitialAd.load(activity, interstitialAdUnitId, createAdRequest(),
                new InterstitialAdLoadCallback() {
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
                        Log.i(TAG, "Interstitial loaded successfully");
                        ErrorReporter.info("ad_diagnostics", "Interstitial reklamı başarıyla yüklendi.");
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
                                ErrorReporter.error("admob_interstitial",
                                        "Interstitial gösterilemedi: " + error.getMessage(), null);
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
                        Log.e(TAG, "Interstitial load failed. code=" + error.getCode()
                                + ", domain=" + error.getDomain()
                                + ", message=" + error.getMessage());
                        ErrorReporter.error("admob_interstitial",
                                "Interstitial yüklenemedi. code=" + error.getCode() + ", domain=" + error.getDomain() + ", message=" + error.getMessage(), null);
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

    /**
     * Never queue a fullscreen ad for a later moment. If it is not ready at the
     * gameplay event, skip it and preload for the next eligible event.
     */
    public void show_inter() {
        if (noAdsEntitlement || activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        if (mInterstitialAd == null) {
            Log.i(TAG, "Interstitial not ready; skipping this opportunity");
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
