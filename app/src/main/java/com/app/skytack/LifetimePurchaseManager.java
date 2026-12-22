package com.app.skytack;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.AcknowledgePurchaseParams;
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
import java.util.HashSet;
import java.util.Set;

import javax.crypto.KeyGenerator;
import javax.crypto.Mac;
import javax.crypto.SecretKey;

public final class LifetimePurchaseManager {
    private static final String TAG = "SkyStackBilling";
    private static final String PREFS = "lifetime_entitlement";
    private static final String KEY_ALIAS = "skystack_lifetime_entitlement_v1";
    private final MainActivity activity;
    private final BillingClient billing;
    private volatile String productId = "skystack_no_ads";
    private volatile ProductDetails productDetails;
    private volatile long productGeneration;
    private volatile boolean noAds;
    private volatile boolean offlineEntitlement;
    private volatile boolean billingEnabled;
    private volatile boolean offlineEnabled = true;
    private volatile boolean pendingLaunch;
    private volatile boolean connecting;
    private final Set<String> verifyingTokens = Collections.synchronizedSet(new HashSet<>());

    public LifetimePurchaseManager(MainActivity activity) {
        this.activity = activity;
        SharedPreferences preferences = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String savedProductId = preferences.getString("configured_product_id",
                preferences.getString("product_id", null));
        if (savedProductId != null && savedProductId.matches("[a-zA-Z0-9._-]{1,200}")) {
            productId = savedProductId;
        }
        offlineEntitlement = readVerifiedOfflineEntitlement();
        noAds = offlineEntitlement;
        billing = BillingClient.newBuilder(activity)
                .setListener((result, purchases) -> {
                    if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
                        for (Purchase purchase : purchases) processPurchase(purchase, false);
                    } else if (result.getResponseCode() != BillingClient.BillingResponseCode.USER_CANCELED) {
                        Log.w(TAG, "Purchase update: " + result.getDebugMessage());
                    }
                })
                .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
                .build();
        connectAndRestore();
        loadRemoteBillingConfig();
    }

    public boolean hasNoAds() { return noAds || readVerifiedOfflineEntitlement(); }

    public boolean canPlayOffline() {
        return offlineEntitlement || readVerifiedOfflineEntitlement();
    }

    public void setProductId(String id) {
        if (id == null || !id.matches("[a-zA-Z0-9._-]{1,200}")) return;
        if (id.equals(productId)) return;
        productId = id;
        productGeneration++;
        productDetails = null;
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("configured_product_id", id).apply();
        offlineEntitlement = readVerifiedOfflineEntitlement();
        noAds = offlineEntitlement;
        activity.onPurchaseEntitlementUpdated();
        if (billing.isReady()) { queryOwnedPurchases(); queryProduct(false); }
    }

    public void buy() {
        if (!billingEnabled) {
            activity.runOnUiThread(() -> android.widget.Toast.makeText(activity, "Satın alma şu anda kullanılamıyor.", android.widget.Toast.LENGTH_SHORT).show());
            return;
        }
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
        if (connecting) return;
        connecting = true;
        billing.startConnection(new com.android.billingclient.api.BillingClientStateListener() {
            @Override public void onBillingSetupFinished(BillingResult result) {
                connecting = false;
                if (result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    queryOwnedPurchases();
                    boolean launch = pendingLaunch;
                    pendingLaunch = false;
                    queryProduct(launch);
                } else Log.w(TAG, "Billing setup: " + result.getDebugMessage());
            }
            @Override public void onBillingServiceDisconnected() {
                connecting = false;
                Log.w(TAG, "Google Play Billing disconnected");
            }
        });
    }

    private void queryProduct(boolean launchWhenReady) {
        final String requestedProductId = productId;
        final long requestedGeneration = productGeneration;
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(Collections.singletonList(
                        QueryProductDetailsParams.Product.newBuilder()
                                .setProductId(requestedProductId)
                                .setProductType(BillingClient.ProductType.INAPP).build()))
                .build();
        billing.queryProductDetailsAsync(params, (result, response) -> {
            if (requestedGeneration != productGeneration || !requestedProductId.equals(productId)) return;
            ProductDetails matchingDetails = null;
            if (result.getResponseCode() == BillingClient.BillingResponseCode.OK && response != null) {
                for (ProductDetails details : response.getProductDetailsList()) {
                    if (requestedProductId.equals(details.getProductId())) {
                        matchingDetails = details;
                        break;
                    }
                }
            }
            if (matchingDetails != null) {
                productDetails = matchingDetails;
                if (launchWhenReady && !activity.isFinishing() && !activity.isDestroyed()) {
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
                for (Purchase purchase : purchases) processPurchase(purchase, true);
            }
        });
    }

    private void loadRemoteBillingConfig() {
        new Thread(() -> {
            try {
                JSONObject appResponse = MobilProfApi.getJson(ApiConfig.appConfigUrl());
                if (!appResponse.optBoolean("success", false)) {
                    throw new IllegalStateException("MobilProf app config request failed");
                }
                JSONObject data = appResponse.optJSONObject("data");
                JSONObject app = data == null ? null : data.optJSONObject("app");
                JSONObject billingConfig = app == null ? null : app.optJSONObject("billing");
                boolean serverBillingEnabled = billingConfig != null
                        && billingConfig.optBoolean("enabled", false);

                JSONObject productsResponse = MobilProfApi.getJson(ApiConfig.productsUrl());
                JSONObject productsData = productsResponse.optJSONObject("data");
                org.json.JSONArray products = productsData == null
                        ? null : productsData.optJSONArray("products");
                String selectedProductId = null;
                boolean selectedOfflineEnabled = false;

                if (productsResponse.optBoolean("success", false) && products != null) {
                    for (int i = 0; i < products.length(); i++) {
                        JSONObject product = products.optJSONObject(i);
                        if (product == null) continue;
                        String type = product.optString("product_type", "");
                        String id = product.optString("product_id", "");
                        if ("inapp".equals(type) && id.matches("[a-zA-Z0-9._-]{1,200}")) {
                            selectedProductId = id;
                            selectedOfflineEnabled = product.optBoolean("offline_enabled", false);
                            break;
                        }
                    }
                }

                if (selectedProductId != null) {
                    offlineEnabled = selectedOfflineEnabled;
                    billingEnabled = serverBillingEnabled;
                    setProductId(selectedProductId);
                } else {
                    billingEnabled = false;
                    Log.w(TAG, "No active one-time inapp product found in MobilProf catalog");
                }

                if (billing.isReady()) {
                    queryProduct(false);
                    queryOwnedPurchases();
                }
            } catch (Exception error) {
                billingEnabled = false;
                Log.w(TAG, "Remote MobilProf billing catalog unavailable", error);
            }
        }, "SkyStackBillingConfig").start();
    }

    private void processPurchase(Purchase purchase, boolean restoring) {
        final String verificationProductId = productId;
        final long verificationGeneration = productGeneration;
        if (purchase.getPurchaseState() != Purchase.PurchaseState.PURCHASED
                || !purchase.getProducts().contains(verificationProductId)) return;
        String token = purchase.getPurchaseToken();
        if (token == null || token.isEmpty() || !verifyingTokens.add(token)) return;
        new Thread(() -> {
            try {
                verifyOnServer(purchase, restoring, verificationProductId, verificationGeneration);
            } finally {
                verifyingTokens.remove(token);
            }
        }, "SkyStackPurchaseVerify").start();
    }

    private void verifyOnServer(Purchase purchase, boolean restoring, String verificationProductId,
                                long verificationGeneration) {
        try {
            if (verificationGeneration != productGeneration || !verificationProductId.equals(productId)) return;
            JSONObject payload = new JSONObject();
            payload.put("package_name", activity.getPackageName());
            payload.put("product_id", verificationProductId);
            payload.put("purchase_token", purchase.getPurchaseToken());
            JSONObject response = MobilProfApi.postJson(restoring ? ApiConfig.restoreUrl() : ApiConfig.purchaseUrl(), payload);
            JSONObject data = response.optJSONObject("data");
            if (!response.optBoolean("success", false) || data == null
                    || !data.optBoolean("verified", false)
                    || !verificationProductId.equals(data.optString("product_id"))) {
                String reason = response.optString("error", "verification_response_invalid");
                Log.e(TAG, "Purchase verification rejected: " + reason);
                ErrorReporter.error("billing_verification",
                        "MobilProf satın alma doğrulamasını kabul etmedi: " + reason, null);
                activity.runOnUiThread(() -> android.widget.Toast.makeText(activity,
                        "Satın alma doğrulanamadı. İnternet bağlantısını kontrol edip Restore Purchase deneyin.",
                        android.widget.Toast.LENGTH_LONG).show());
                return;
            }
            if (verificationGeneration != productGeneration || !verificationProductId.equals(productId)) return;

            // A verified non-consumable purchase must be acknowledged to Google Play.
            // Otherwise Play may automatically refund/revoke it after the acknowledgement window.
            if (!purchase.isAcknowledged()) {
                AcknowledgePurchaseParams acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.getPurchaseToken())
                        .build();
                billing.acknowledgePurchase(acknowledgeParams, acknowledgeResult -> {
                    if (acknowledgeResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                        Log.w(TAG, "Purchase acknowledgement failed: "
                                + acknowledgeResult.getDebugMessage());
                    }
                });
            }

            // A server-verified lifetime ad-removal purchase grants offline play.
            // Persist it locally so the game can start without contacting Google Play or MobilProf.
            saveVerifiedOfflineEntitlement(verificationProductId);
            offlineEntitlement = true;
            activity.runOnUiThread(() -> {
                if (verificationGeneration != productGeneration || !verificationProductId.equals(productId)
                        || activity.isFinishing() || activity.isDestroyed()) return;
                noAds = true;
                activity.onPurchaseEntitlementUpdated();
            });
        } catch (Exception error) {
            Log.w(TAG, "Purchase verification deferred; entitlement not granted", error);
            ErrorReporter.error("billing_verification",
                    "Satın alma sunucuda doğrulanamadı; yetki verilmedi. " + error.getClass().getSimpleName()
                            + ": " + String.valueOf(error.getMessage()), error);
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing()) android.widget.Toast.makeText(activity,
                        "Satın alma doğrulanamadı. Biraz sonra Restore Purchase deneyin.",
                        android.widget.Toast.LENGTH_LONG).show();
            });
        }
    }

    private void saveVerifiedOfflineEntitlement(String verifiedProductId) throws Exception {
        String value = activity.getPackageName() + "|" + verifiedProductId + "|lifetime";
        String signature = Base64.encodeToString(sign(value), Base64.NO_WRAP);
        boolean saved = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("entitlement_product_id", verifiedProductId)
                .putString("value", value).putString("signature", signature).commit();
        if (!saved) throw new IllegalStateException("Offline entitlement could not be saved");
    }

    private boolean readVerifiedOfflineEntitlement() {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String value = prefs.getString("value", "");
            String signature = prefs.getString("signature", "");
            String entitlementProductId = prefs.getString("entitlement_product_id",
                    prefs.getString("product_id", ""));
            String expected = activity.getPackageName() + "|" + productId + "|lifetime";
            if (!productId.equals(entitlementProductId) || !expected.equals(value) || signature.isEmpty()) return false;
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
