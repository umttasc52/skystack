package com.app.skytack;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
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
        //mwebView.setVisibility(View.INVISIBLE);

        relativeLayout = findViewById(R.id.relativeLayout);
        btnNoInternetConnection = findViewById(R.id.btnNoConnection);

        btnNoInternetConnection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkConnection(null);
            }
        });
        // The local server selects a new ephemeral port for each Activity instance.
        // Always load its current URL instead of restoring a stale WebView URL.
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

    public void checkConnection(Bundle savedInstanceState){
        if (localPort <= 0) startAndroidWebServer();
        boolean needConnection = getResources().getBoolean(R.bool.need_connection);
        boolean isConnected;

        String url = "http://127.0.0.1:"+localPort+"/index.html";
        isConnected = localPort > 0 && (!needConnection || isConnectionAvailable());

        if (isConnected){
            if (savedInstanceState == null) {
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

    public boolean isConnectionAvailable(){
        return isInternetAvailable();
    }

    @SuppressWarnings("deprecation")
    public boolean isInternetAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            android.net.Network network = cm.getActiveNetwork();
            if (network == null) return false;
            android.net.NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
            return capabilities != null
                    && capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    && capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        }
        android.net.NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }
    int localPort = 0;
    private boolean startAndroidWebServer() {
        if (androidWebServer == null) {
            ApplicationInfo app = null;
            int unique = 0;
            try {
                app = getPackageManager().getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA);
                unique = app.metaData.getInt("unique_id");
                Log.d("UNIQUE","unique="+unique);
            } catch (PackageManager.NameNotFoundException e) {
                //e.printStackTrace();
            }

            //String url = "file:///android_asset/index.html";
            localPort = 0;

            try {
                AssetManager am = getAssets();
                //String localPath = "file:///android_asset/game/";
                String localPath = "game";
                AndroidFile f = new AndroidFile(localPath);
                f.setAssetManager( am );
                Log.d("Gradle start 8082", f.getPath());
                androidWebServer = new WebServer(new InetSocketAddress("127.0.0.1", 0), f);
                localPort = androidWebServer.getLocalPort();
                return true;
            }
            catch (Exception e) {
                Log.w("Gradle not 8082", "The server could not start."+e);
                e.printStackTrace();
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
            manager.refreshAdsForConsent();\n            if (purchases != null) purchases.restore();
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
        // ...
    }

    @SuppressLint("MissingSuperCall")
    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        openQuitDialog();
        /*if (!mwebView.onBackPressed()) { return; }
        // ...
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
        //manager.splash(false);
    }

    @Override
    public void onPageError(int errorCode, String description, String failingUrl) {
        //manager.splash(false);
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
