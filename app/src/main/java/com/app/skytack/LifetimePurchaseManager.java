package com.app.skytack;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyStore;
import java.util.Collections;

import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;

public final class LifetimePurchaseManager {
    private static final String TAG = "SkyStackBilling";
    private static final String PREFS = "lifetime_entitlement";
    private static final String KEY_ALIAS = "skystack_lifetime_entitlement_v1";
    private final MainActivity activity;
    private final BillingClient billing;
    private String productId = "skystack_no_ads";
    private ProductDetails productDetails;
    private volatile boolean noAds;
    private boolean pendingLaunch;

    public LifetimePurchaseManager(MainActivity activity) {
        this.activity = activity;
        noAds = readVerifiedOfflineEntitlement();
        billing = BillingClient.newBuilder(activity)
                .setListener((result, purchases) -> {
                    if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
                        for (Purchase purchase : purchases) processPurchase(purchase);
                    } else if (result.getResponseCode() != BillingClient.BillingResponseCode.USER_CANCELED) {
                        Log.w(TAG, "Purchase update: " + result.getDebugMessage());
                    }
                })
                .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
                .build();
        connectAndRestore();
    }

    public boolean hasNoAds() { return noAds || readVerifiedOfflineEntitlement(); }

    public void setProductId(String id) {
        if (id != null && id.matches("[a-z][a-z0-9_]{0,99}")) productId = id;
        if (billing.isReady()) { queryOwnedPurchases(); queryProduct(false); }
    }

    public void buy() {
        pendingLaunch = true;
        if (!billing.isReady()) { connectAndRestore(); return; }
        pendingLaunch = false;
        queryProduct(true);
    }

    public void restore() {
        if (!billing.isReady()) { connectAndRestore(); return; }
        queryOwnedPurchases();
    }

    private void connectAndRestore() {
        if (billing.isReady()) { queryOwnedPurchases(); queryProduct(false); return; }
        billing.startConnection(new com.android.billingclient.api.BillingClientStateListener() {
            @Override public void onBillingSetupFinished(BillingResult result) {
                if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    queryOwnedPurchases();
                    boolean launch = pendingLaunch;
                    pendingLaunch = false;
                    queryProduct(launch);
                } else Log.w(TAG, "Billing setup: " + result.getDebugMessage());
            }
            @Override public void onBillingServiceDisconnected() {
                Log.w(TAG, "Google Play Billing disconnected");
            }
        });
    }

    private void queryProduct(boolean launchWhenReady) {
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(Collections.singletonList(
                        QueryProductDetailsParams.Product.newBuilder()
                                .setProductId(productId)
                                .setProductType(BillingClient.ProductType.INAPP).build()))
                .build();
        billing.queryProductDetailsAsync(params, (result, response) -> {
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK
                    && response != null && !response.getProductDetailsList().isEmpty()) {
                productDetails = response.getProductDetailsList().get(0);
                if (launchWhenReady) {
                    BillingFlowParams.ProductDetailsParams item = BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails).build();
                    BillingFlowParams flow = BillingFlowParams.newBuilder()
                            .setProductDetailsParamsList(Collections.singletonList(item)).build();
                    billing.launchBillingFlow(activity, flow);
                }
            } else if (launchWhenReady) {
                Log.w(TAG, "No Play product details available: " + result.getDebugMessage());
            }
        });
    }

    private void queryOwnedPurchases() {
        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP).build();
        billing.queryPurchasesAsync(params, (result, purchases) -> {
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
                for (Purchase purchase : purchases) processPurchase(purchase);
            }
        });
    }

    private void processPurchase(Purchase purchase) {
        if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED
                || !purchase.getProducts().contains(productId)) return;
        new Thread(() -> verifyOnServer(purchase), "SkyStackPurchaseVerify").start();
    }

    private void verifyOnServer(Purchase purchase) {
        try {
            JSONObject payload = new JSONObject();
            payload.put("package_name", activity.getPackageName());
            payload.put("purchase_token", purchase.getPurchaseToken());
            JSONObject response = MobilProfApi.postJson(ApiConfig.purchaseUrl(), payload);
            JSONObject data = response.optJSONObject("data");
            if (!response.optBoolean("success", false) || data == null
                    || !data.optBoolean("verified", false)
                    || !productId.equals(data.optString("product_id"))) return;
            saveVerifiedOfflineEntitlement();
            activity.runOnUiThread(() -> {
                noAds = true;
                if (activity.manager != null) activity.manager.setNoAdsEntitlement(true);
            });
        } catch (Exception error) {
            Log.w(TAG, "Purchase verification deferred; entitlement not granted", error);
        }
    }

    private void saveVerifiedOfflineEntitlement() throws Exception {
        String value = activity.getPackageName() + "|" + productId + "|lifetime";
        String signature = Base64.encodeToString(sign(value), Base64.NO_WRAP);
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("value", value).putString("signature", signature).commit();
    }

    private boolean readVerifiedOfflineEntitlement() {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String value = prefs.getString("value", "");
            String signature = prefs.getString("signature", "");
            String expected = activity.getPackageName() + "|" + productId + "|lifetime";
            if (!expected.equals(value) || signature.isEmpty()) return false;
            return java.security.MessageDigest.isEqual(sign(value), Base64.decode(signature, Base64.NO_WRAP));
        } catch (Exception error) {
            Log.w(TAG, "Offline entitlement could not be verified", error);
            return false;
        }
    }

    private byte[] sign(String value) throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        Key key = store.getKey(KEY_ALIAS, null);
        if (key == null) {
            KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, "AndroidKeyStore");
            generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                    KeyProperties.PURPOSE_SIGN | KeyProperties.PURPOSE_VERIFY)
                    .setDigests(KeyProperties.DIGEST_SHA256).build());
            SecretKey secret = generator.generateKey();
            key = secret;
        }
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(key);
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }

    public void destroy() {
        if (billing != null && billing.isReady()) billing.endConnection();
    }
}
