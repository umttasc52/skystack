package com.app.skytack;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.app.skytack.R;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.UserMessagingPlatform;

public class PrivacyActivity extends AppCompatActivity {
    private static final String POLICY_URL =
            "https://mobilprof.store/privacy/skystack/skystack.php";
    private WebView policyWebView;
    private Button privacyOptionsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Keep the privacy page fully opaque and hide the status bar so the game
        // behind the previous Activity cannot show through at the top.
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
                return !isPolicyHost(request.getUrl().getHost())
                        || !"https".equalsIgnoreCase(request.getUrl().getScheme());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                android.net.Uri uri = android.net.Uri.parse(url);
                return !isPolicyHost(uri.getHost()) || !"https".equalsIgnoreCase(uri.getScheme());
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) showOfflineFallback();
            }

            @Override
            @SuppressWarnings("deprecation")
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                if (android.os.Build.VERSION.SDK_INT < 23) showOfflineFallback();
            }
        });

        policyWebView.loadUrl(POLICY_URL);

        ConsentInformation consentInformation =
                UserMessagingPlatform.getConsentInformation(this);
        privacyOptionsButton.setVisibility(
                consentInformation.getPrivacyOptionsRequirementStatus()
                        == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                        ? View.VISIBLE : View.GONE);
        privacyOptionsButton.setOnClickListener(v ->
                UserMessagingPlatform.showPrivacyOptionsForm(this, error -> {
                    if (error != null) android.util.Log.w("PrivacyActivity",
                            "Privacy options error: " + error.getMessage());
                }));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private boolean isPolicyHost(String host) {
        return host != null && host.equalsIgnoreCase("mobilprof.store");
    }

    private void showOfflineFallback() {
        String html = "<html><body><h3>SkyStack Gizlilik Politikası</h3>"
                + "<p>Gizlilik politikası şu anda yüklenemiyor. İnternet bağlantınızı kontrol edip "
                + "yeniden deneyin.</p><p><a href='" + POLICY_URL + "'>Gizlilik politikasını aç</a></p>"
                + "</body></html>";
        policyWebView.loadDataWithBaseURL("https://mobilprof.store/", html,
                "text/html", "UTF-8", null);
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
