# SkyStack lifetime no-ads billing setup

This integration uses a non-consumable one-time Google Play product. The default product ID is `skystack_no_ads`.

## Current implementation

- Android uses Google Play Billing Library 8.0.0.
- The app queries owned one-time products on startup and resume.
- A purchase is granted only after the MobilProf server verifies the purchase token with Google Play.
- The server acknowledges a verified non-consumable purchase.
- The server stores a SHA-256 token hash, not the raw purchase token.
- The app stores an offline entitlement signed with an Android Keystore HMAC key.
- Game assets are bundled locally and `need_connection=false`; gameplay does not require a network connection.
- The game menu exposes lifetime purchase and restore actions.

## Server configuration required before purchase testing

The server verifier reads the service account JSON from the hosting environment variable:

`GOOGLE_PLAY_SERVICE_ACCOUNT_JSON`

Do not commit this JSON, place it in Android resources, or send its private key in chat.

1. Create or select a Google Cloud project and enable the Google Play Android Developer API.
2. Create a service account and grant it the minimum required app access in Play Console.
3. Store the complete service account JSON as the hosting environment variable above. The PHP host must have cURL and OpenSSL enabled.
4. Keep the value outside the public web root and source repository.
5. Confirm the server can make HTTPS requests to `oauth2.googleapis.com` and `androidpublisher.googleapis.com`.

Until this is configured, the purchase endpoint deliberately returns a temporary verification error and the app does not grant no-ads entitlement.

## Google Play Console work, when ready

1. Create a one-time product with product ID `skystack_no_ads`.
2. Configure it as a non-consumable / one-time product.
3. Add license tester accounts.
4. Upload a signed build to internal testing and install it through the Play testing link.
5. Test purchase, app restart, offline launch, and restore on a second install/device.

The app does not need to be in production to prepare or test the integration. Internal testing is required for real Play Billing purchase-flow tests.

## Important limitations

- A previously verified purchase works offline on the same installation because the entitlement is signed by the Android Keystore.
- Restoring a purchase on a new installation requires internet access and a successful Google Play verification.
- The current offline entitlement is device-install scoped; cross-device transfer occurs through Google Play restore while online.
- No production purchase has been tested yet. Do not treat the integration as release-ready until the Android build and internal-test purchase lifecycle pass.
