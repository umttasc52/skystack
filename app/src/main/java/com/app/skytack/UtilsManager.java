package com.app.skytack;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.CountDownTimer;
import android.text.Html;
import android.text.SpannableString;
import android.text.Spanned;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.app.skytack.R;

public class UtilsManager extends UtilsAdmob {
    private CountDownTimer splashTimer;

    public UtilsManager(MainActivity activity) {
        setContext(activity);
        this.activity = activity;
    }

    public String action(String query) {
        if (query == null || query.trim().isEmpty() || activity == null || activity.isFinishing()) {
            return "error";
        }

        String[] parts = query.split("\\|", 2);
        String command = parts[0].trim();
        switch (command) {
            case "show_splash":
                splash(true);
                return "ok";
            case "hide_splash":
                splash(false);
                return "ok";
            case "buy_no_ads":
                if (activity.purchases == null) return "error";
                activity.purchases.buy();
                return "ok";
            case "restore_no_ads":
                if (activity.purchases == null) return "error";
                activity.purchases.restore();
                return "ok";
            case "show_privacy":
                activity.startActivity(new Intent(activity, PrivacyActivity.class));
                return "ok";
            case "show_privacy_options":
                if (activity.gdpr == null) return "error";
                activity.gdpr.showPrivacyOptionsForm();
                return "ok";
            case "go_back":
            case "exit_game":
                go_back();
                return "ok";
            case "show_toast":
                if (parts.length < 2 || parts[1].trim().isEmpty()) return "error";
                showToast(parts[1].trim(), activity);
                return "ok";
            case "show_inter":
                show_inter();
                return "ok";
            case "show_banner":
                show_banner(true);
                return "ok";
            case "show_rate":
                rate();
                return "ok";
            case "show_share":
                share();
                return "ok";
            default:
                Log.w("SkyStack", "Unknown JavaScript action: " + command);
                return "error";
        }
    }

    @SuppressWarnings("deprecation")
    public static Spanned extractHtml(String html) {
        if (html == null) return new SpannableString("");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY);
        }
        return Html.fromHtml(html);
    }

    public void showToast(String message, Context context) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    private void share() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT,
                activity.getString(R.string.app_name) + "\n"
                        + activity.getString(R.string.share_description) + "\n"
                        + "https://play.google.com/store/apps/details?id=" + activity.getPackageName());
        try {
            activity.startActivity(Intent.createChooser(intent, activity.getString(R.string.app_name)));
        } catch (ActivityNotFoundException e) {
            showToast("Sharing is unavailable on this device.", activity);
        }
    }

    private void rate() {
        Uri marketUri = Uri.parse("market://details?id=" + activity.getPackageName());
        Intent marketIntent = new Intent(Intent.ACTION_VIEW, marketUri);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            marketIntent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY
                    | Intent.FLAG_ACTIVITY_NEW_DOCUMENT
                    | Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        }
        try {
            activity.startActivity(marketIntent);
        } catch (ActivityNotFoundException e) {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=" + activity.getPackageName())));
            } catch (ActivityNotFoundException webException) {
                showToast("Google Play is unavailable on this device.", activity);
            }
        }
    }
public void splash(Boolean visible) {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            LinearLayout main = activity.findViewById(R.id.main);
            if (main == null || activity.isFinishing()) return;

            if (splashTimer != null) {
                splashTimer.cancel();
                splashTimer = null;
            }

            if (Boolean.TRUE.equals(visible)) {
                main.setVisibility(View.GONE);

                // The game runs inside WebView. Pause its JavaScript timers while
                // the native splash is visible to avoid rendering the hidden game.
                if (activity.mwebView != null) {
                    activity.mwebView.pauseTimers();
                    // onResume() may run immediately after onCreate(); pause again
                    // on the next UI turn so the splash state remains effective.
                    main.post(() -> {
                        if (main.getVisibility() != View.VISIBLE && activity.mwebView != null) {
                            activity.mwebView.pauseTimers();
                        }
                    });
                }

                long delay = activity.getResources().getInteger(R.integer.splash_delay);
                splashTimer = new CountDownTimer(delay, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) { }

                    @Override
                    public void onFinish() {
                        if (!activity.isFinishing()) {
                            main.setVisibility(View.VISIBLE);
                            if (activity.mwebView != null) {
                                activity.mwebView.resumeTimers();
                            }
                        }
                        splashTimer = null;
                    }
                }.start();
            } else {
                main.setVisibility(View.VISIBLE);
                if (activity.mwebView != null) {
                    activity.mwebView.resumeTimers();
                }
            }
        });
    }

    public void go_back() {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing()) activity.openQuitDialog();
        });
    }

    @Override
    public void on_destroy() {
        if (splashTimer != null) {
            splashTimer.cancel();
            splashTimer = null;
        }
        super.on_destroy();
    }
}
