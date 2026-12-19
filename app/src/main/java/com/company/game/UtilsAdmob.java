package com.company.game;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.company.game.R;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class UtilsAdmob {
    protected boolean is_testing;
    protected String system = "00";
    protected boolean enable_banner = true;
    protected boolean enable_inter = true;
    protected boolean enable_reward = false;
    protected boolean banner_at_bottom = true;
    protected boolean banner_not_overlap = true;
    protected AdView mAdView;
    protected MainActivity activity;
    protected InterstitialAd mInterstitialAd;
    protected RewardedAd mRewardedAd;
    protected String is_rewarded = "no";
    private boolean adsInitializationStarted = false;
    private Boolean lastConsentAllowed = null;

    public void setContext(MainActivity act) {
        activity = act;
    }

    @SuppressLint("HardwareIds")
    @SuppressWarnings("deprecation")
    public void init() {
        if (activity == null) return;

        try {
            ApplicationInfo app = activity.getPackageManager().getApplicationInfo(
                    activity.getPackageName(), PackageManager.GET_META_DATA);
            system = app.metaData == null ? "00" : String.valueOf(app.metaData.getString("system"));
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("SkyStackAds", "App metadata unavailable", e);
            system = "00";
        }

        is_testing = activity.getResources().getBoolean(R.bool.is_testing);
        enable_banner = activity.getResources().getBoolean(R.bool.enable_banner);
        banner_at_bottom = activity.getResources().getBoolean(R.bool.banner_at_bottom);
        banner_not_overlap = activity.getResources().getBoolean(R.bool.banner_not_overlap);
        enable_inter = activity.getResources().getBoolean(R.bool.enable_inter);
        enable_reward = activity.getResources().getBoolean(R.bool.enable_reward);

        if (!Objects.equals(system, "CODE92")) {
            enable_banner = false;
            enable_inter = false;
            enable_reward = false;
        }

        if (is_testing) {
            List<String> testDevices = new ArrayList<>();
            testDevices.add(AdRequest.DEVICE_ID_EMULATOR);
            MobileAds.setRequestConfiguration(new RequestConfiguration.Builder()
                    .setTestDeviceIds(testDevices).build());
        }

        if (!enable_banner) hideBannerSpace();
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
                prepare_reward();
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
                mRewardedAd = null;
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
                prepare_reward();
            }
        }
    }

    private void hideBannerSpace() {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            AdView banner = activity.findViewById(R.id.adView);
            if (banner != null) banner.setVisibility(View.GONE);
        });
    }

    protected void show_banner(Boolean visible) {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            AdView banner = activity.findViewById(R.id.adView);
            if (banner != null) banner.setVisibility(visible ? View.VISIBLE : View.GONE);
        });
    }

    protected void prepare_banner() {
        if (!enable_banner || activity == null || activity.isFinishing()) return;
        mAdView = activity.findViewById(R.id.adView);
        if (mAdView == null) return;

        if (!banner_at_bottom) {
            LinearLayout main = activity.findViewById(R.id.main);
            if (main != null && main.indexOfChild(mAdView) > 0) {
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
        if (!enable_inter || activity == null || activity.isFinishing()) return;
        InterstitialAd.load(activity, activity.getString(R.string.id_inter),
                createAdRequest(), new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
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
                            }

                            @Override
                            public void onAdShowedFullScreenContent() {
                                mInterstitialAd = null;
                            }
                        });
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        mInterstitialAd = null;
                        Log.w("SkyStackAds", "Interstitial load failed: " + error.getMessage());
                    }
                });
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

    public void prepare_reward() {
        if (!enable_reward || activity == null || activity.isFinishing()) return;
        RewardedAd.load(activity, activity.getString(R.string.id_reward),
                createAdRequest(), new RewardedAdLoadCallback() {
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        mRewardedAd = null;
                        Log.w("SkyStackAds", "Rewarded load failed: " + error.getMessage());
                    }

                    @Override
                    public void onAdLoaded(@NonNull RewardedAd ad) {
                        mRewardedAd = ad;
                        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                mRewardedAd = null;
                                is_rewarded = "no";
                                prepare_reward();
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(AdError error) {
                                mRewardedAd = null;
                                is_rewarded = "no";
                            }
                        });
                    }
                });
    }

    public void show_reward() {
        if (activity == null || activity.isFinishing()
                || (activity.gdpr != null && !activity.gdpr.canRequestAds())) return;
        if (mRewardedAd == null) return;
        mRewardedAd.show(activity, new OnUserEarnedRewardListener() {
            @Override
            public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                is_rewarded = "yes";
                activity.runOnUiThread(() -> activity.reward(is_rewarded));
            }
        });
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
        mRewardedAd = null;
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
