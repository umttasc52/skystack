package com.app.skytack;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.app.skytack.R;

import java.io.IOException;
import java.net.InetSocketAddress;

public class MainActivity extends AppCompatActivity implements UtilsAwv.Listener {
    private WebServer androidWebServer;
    public UtilsAwv mwebView;
    public UtilsManager manager;
    public RelativeLayout relativeLayout;
    public Button btnNoInternetConnection;
    public Gdpr gdpr;
    public LifetimePurchaseManager purchases;
    private ConnectivityManager.NetworkCallback networkCallback;
    private boolean gamePageLoaded;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        init_screen();
        ErrorReporter.install(this);
        ErrorReporter.info("diagnostics", "SkyStack hata raporlama bağlantı testi: uygulama başlatıldı.");

        LinearLayout main = findViewById(R.id.main);
        main.setVisibility(View.INVISIBLE);

        startAndroidWebServer();

        mwebView = (UtilsAwv) findViewById(R.id.myWebView);
        mwebView.setListener(this, this);
        mwebView.addPermittedHostname("127.0.0.1");
        mwebView.setMixedContentAllowed(false);
        manager = new UtilsManager(this);
        manager.init();
        purchases = new LifetimePurchaseManager(this);
        manager.setNoAdsEntitlement(purchases.hasNoAds());
        mwebView.setManager(manager);

        gdpr = new Gdpr();
        // Load the app-specific ad units before UMP grants permission to request ads.
        manager.loadRemoteConfig(() -> {
            if (isFinishing() || manager == null) return;
            gdpr.make(this, () -> {
                if (manager != null) manager.startAdsIfAllowed();
            });
        });
relativeLayout = findViewById(R.id.relativeLayout);
        btnNoInternetConnection = findViewById(R.id.btnNoConnection);

        btnNoInternetConnection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkConnection(null);
            }
        });
        // Use a stable loopback port so WebView localStorage keeps the same origin
        // across app launches and the game's best score remains persistent.
        registerNetworkCallback();
        checkConnection(null);

        manager.splash(true);
    }

    @SuppressWarnings("deprecation")
    private void init_screen() {
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    public void onPurchaseEntitlementUpdated() {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                if (manager != null && purchases != null) {
                    manager.setNoAdsEntitlement(purchases.hasNoAds());
                }
                checkConnection(null);
            }
        });
    }

    public void checkConnection(Bundle savedInstanceState){
        if (localPort <= 0) startAndroidWebServer();
        String url = "http://127.0.0.1:"+localPort+"/index.html";
        // Free users require internet. Users with a locally verified lifetime entitlement
        // may launch and play offline because all game assets are bundled in the app.
        boolean isConnected = localPort > 0
                && (isInternetAvailable() || (purchases != null && purchases.canPlayOffline()));

        if (isConnected){
            // Network callbacks can fire repeatedly (available + capabilities changed).
            // Do not reload the game when the local asset-server URL is already open.
            if (!gamePageLoaded || !url.equals(mwebView.getUrl())) {
                gamePageLoaded = true;
                mwebView.loadUrl(url);
            }
            mwebView.setVisibility(View.VISIBLE);
            relativeLayout.setVisibility(View.GONE);
        }
        else{
            mwebView.setVisibility(View.GONE);
            relativeLayout.setVisibility(View.VISIBLE);
        }
    }

    private void registerNetworkCallback() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null || networkCallback != null) return;

        networkCallback = new ConnectivityManager.NetworkCallback() {
            private void refreshConnectionState() {
                runOnUiThread(() -> {
                    if (!isFinishing() && mwebView != null && relativeLayout != null) {
                        checkConnection(null);
                    }
                });
            }

            @Override
            public void onAvailable(Network network) {
                refreshConnectionState();
            }

            @Override
            public void onLost(Network network) {
                refreshConnectionState();
            }

            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
                refreshConnectionState();
            }
        };

        NetworkRequest request = new NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build();
        try {
            cm.registerNetworkCallback(request, networkCallback);
        } catch (RuntimeException error) {
            Log.w("SkyStack", "Network monitoring could not be registered", error);
            networkCallback = null;
        }
    }

    private void unregisterNetworkCallback() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null && networkCallback != null) {
            try {
                cm.unregisterNetworkCallback(networkCallback);
            } catch (IllegalArgumentException ignored) {
            }
            networkCallback = null;
        }
    }

    public boolean isConnectionAvailable(){
        return isInternetAvailable();
    }

    @SuppressWarnings("deprecation")
    public boolean isInternetAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            android.net.Network activeNetwork = cm.getActiveNetwork();
            android.net.Network[] networks = cm.getAllNetworks();

            // First accept any network Android has positively validated.
            for (android.net.Network network : networks) {
                android.net.NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
                if (capabilities != null
                        && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                    return true;
                }
            }

            // Some devices temporarily omit VALIDATED after returning from Play Billing.
            // Do not show the offline screen if the active network still advertises internet.
            if (activeNetwork != null) {
                android.net.NetworkCapabilities capabilities = cm.getNetworkCapabilities(activeNetwork);
                return capabilities != null
                        && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            }
            return false;
        }
        android.net.NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }
    int localPort = 0;
    private boolean startAndroidWebServer() {
        if (androidWebServer == null) {
            localPort = 0;

            try {
                AssetManager assetManager = getAssets();
                AndroidFile assetRoot = new AndroidFile("game");
                assetRoot.setAssetManager(assetManager);
                androidWebServer = new WebServer(new InetSocketAddress("127.0.0.1", 8765), assetRoot);
                localPort = androidWebServer.getLocalPort();
                return true;
            }
            catch (Exception e) {
                Log.e("SkyStack", "The local asset server could not start.", e);
            }
        }
        return false;
    }

    private boolean stopAndroidWebServer() {
        if (androidWebServer != null) {
            androidWebServer.stop();
            return true;
        }
        return false;
    }

    public class WebServer extends NanoHTTPD
    {
        public WebServer(InetSocketAddress localAddr, AndroidFile wwwroot) throws IOException {
            super(localAddr, wwwroot);
        }

        public WebServer(int port, AndroidFile wwwroot ) throws IOException {
            super(port, wwwroot);
        }

        /*
        @Override
        public Response serve(String uri, Method method,
                              Map<String, String> header, Map<String, String> parameters,
                              Map<String, String> files) {

            return NanoHTTPD.newFixedLengthResponse(am);
        }

         */
    }

    @SuppressLint("NewApi")
    @Override
    protected void onResume() {
        super.onResume();
        if (mwebView != null) mwebView.onResume();
        if (manager != null) {
            manager.on_resume();
            manager.refreshAdsForConsent();
            if (purchases != null) purchases.restore();
        }
    }

    @SuppressLint("NewApi")
    @Override
    protected void onPause() {
        if (mwebView != null) mwebView.onPause();
        if (manager != null) manager.on_pause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkCallback();
        if (mwebView != null) mwebView.onDestroy();
        if (gdpr != null) gdpr.onDestroy();
        if (manager != null) manager.on_destroy();
        if (purchases != null) purchases.destroy();

        stopAndroidWebServer();
        androidWebServer = null;
        localPort = 0;

        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (mwebView != null) mwebView.onActivityResult(requestCode, resultCode, intent);
}

    @SuppressLint("MissingSuperCall")
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        openQuitDialog();
        /*if (!mwebView.onBackPressed()) { return; }
super.onBackPressed();*/
    }

    public void reward(String state){
        if (mwebView != null) mwebView.loadUrl("javascript:gradle.reward('"+state+"')");
    }

    public void openQuitDialog() {
        androidx.appcompat.app.AlertDialog.Builder alert;
        alert = new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this);
        alert.setTitle(getString(R.string.app_name));
        alert.setIcon(R.drawable.about_icon);
        alert.setMessage(getString(R.string.sure_quit));

        alert.setPositiveButton(R.string.exit, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int whichButton) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    finishAndRemoveTask();
                }
                else {
                    finish();
                }
            }
        });

        alert.setNegativeButton(getString(R.string.cancel), new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        alert.show();
    }

    @Override
    public void onPageStarted(String url, Bitmap favicon) {

    }

    @Override
    public void onPageFinished(String url) {
}

    @Override
    public void onPageError(int errorCode, String description, String failingUrl) {
}

    @Override
    public void onDownloadRequested(String url, String suggestedFilename, String mimeType, long contentLength, String contentDisposition, String userAgent) { }

    @Override
    public void onExternalPageRequest(String url) {
        if (url == null || isFinishing()) return;
        try {
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme();
            if (scheme == null || uri.getUserInfo() != null) return;

            Intent intent;
            if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                if (uri.getHost() == null) return;
                intent = new Intent(Intent.ACTION_VIEW, uri);
            } else if ("tel".equalsIgnoreCase(scheme)) {
                intent = new Intent(Intent.ACTION_DIAL, uri);
            } else if ("mailto".equalsIgnoreCase(scheme) || "sms".equalsIgnoreCase(scheme)) {
                intent = new Intent(Intent.ACTION_SENDTO, uri);
            } else if ("market".equalsIgnoreCase(scheme)) {
                intent = new Intent(Intent.ACTION_VIEW, uri);
            } else {
                // Never forward javascript:, file:, content: or unknown schemes.
                return;
            }
            startActivity(intent);
        } catch (ActivityNotFoundException | IllegalArgumentException error) {
            Log.w("SkyStack", "No application can handle external URL", error);
        }
    }

    @Override
    public void onLowMemory() {
        Log.d("TAG_MEMORY", "Memory is Low");
        super.onLowMemory();
    }

}
