package com.example.wattwise;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    // Replace this with your actual GitHub repository URL
    private static final String WEBSITE_URL =
            "https://github.com/your-username/WattWise";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Home navigation
        TextView navHome = findViewById(R.id.navHome);

        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AboutActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // History navigation
        TextView navHistory = findViewById(R.id.navHistory);

        navHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AboutActivity.this, HistoryActivity.class);
            startActivity(intent);
            finish();
        });

        // Clickable GitHub website
        TextView websiteLink = findViewById(R.id.tvWebsiteLink);

        websiteLink.setOnClickListener(v -> {
            Intent browserIntent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(WEBSITE_URL));

            startActivity(browserIntent);
        });
    }
}
