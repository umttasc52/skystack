package com.company.game;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.company.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class PrivacyActivity extends AppCompatActivity {
    private TextView textview_privacy_policy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.privacy_policy);
        textview_privacy_policy = findViewById(R.id.textview_privacy_policy);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        try (InputStream input = getAssets().open("game/privarcypolicy.txt");
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                output.write(buffer, 0, bytesRead);
            }

            String policy = new String(output.toByteArray(), StandardCharsets.UTF_8);
            policy += "<p><strong>" + getString(R.string.privacy_email) + "</strong></p>";
            textview_privacy_policy.setText(UtilsManager.extractHtml(policy));
        } catch (IOException e) {
            textview_privacy_policy.setText(R.string.privacy_policy_unavailable);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
