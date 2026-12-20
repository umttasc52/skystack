package com.app.skytack;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.ump.ConsentInformation;
import com.google.android.ump.UserMessagingPlatform;

public class PrivacyActivity extends AppCompatActivity {
    private WebView policyWebView;
    private Button privacyOptionsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().setStatusBarColor(android.graphics.Color.WHITE);
        setContentView(R.layout.privacy_policy);

        policyWebView = findViewById(R.id.privacy_webview);
        privacyOptionsButton = findViewById(R.id.privacy_options_button);

        policyWebView.getSettings().setJavaScriptEnabled(false);
        policyWebView.getSettings().setAllowFileAccess(false);
        policyWebView.getSettings().setAllowContentAccess(false);
        policyWebView.getSettings().setMixedContentMode(
                android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            policyWebView.getSettings().setSafeBrowsingEnabled(true);
        }

        policyWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !isAllowedPolicyUrl(request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return !isAllowedPolicyUrl(url);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) showOfflineFallback();
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onReceivedError(WebView view, int errorCode,
                                        String description, String failingUrl) {
                if (android.os.Build.VERSION.SDK_INT < 23) showOfflineFallback();
            }
        });

        policyWebView.loadUrl(ApiConfig.privacyUrl());

        ConsentInformation consentInformation =
                UserMessagingPlatform.getConsentInformation(this);
        privacyOptionsButton.setVisibility(
                consentInformation.getPrivacyOptionsRequirementStatus()
                        == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        ? View.VISIBLE : View.GONE);
        privacyOptionsButton.setOnClickListener(v ->
                UserMessagingPlatform.showPrivacyOptionsForm(this, error -> {
                    if (error != null) {
                        android.util.Log.w("PrivacyActivity",
                                "Privacy options error: " + error.getMessage());
                    }
                }));
    }

    private boolean isAllowedPolicyUrl(String value) {
        try {
            android.net.Uri uri = android.net.Uri.parse(value);
            return "https".equalsIgnoreCase(uri.getScheme())
                    && uri.getHost() != null
                    && uri.getHost().equalsIgnoreCase("mobilprof.store")
                    && uri.getUserInfo() == null;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private void showOfflineFallback() {
        if (policyWebView == null || isFinishing()) return;
        String policyUrl = ApiConfig.privacyUrl();
        String html = "<html><body><h3>SkyStack Gizlilik Politikası</h3>"
                + "<p>Gizlilik politikası şu anda yüklenemiyor. İnternet bağlantınızı kontrol edip "
                + "yeniden deneyin.</p><p><a href='" + policyUrl
                + "'>Gizlilik politikasını yeniden aç</a></p></body></html>";
        policyWebView.loadDataWithBaseURL(ApiConfig.BASE_URL + "/",
                html, "text/html", "UTF-8", null);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        if (policyWebView != null) {
            policyWebView.stopLoading();
            policyWebView.destroy();
            policyWebView = null;
        }
        super.onDestroy();
    }
}
