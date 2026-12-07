package com.itsabu.universalappmanager;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;

/** Configurable native welcome/social popup. */
final class WelcomePopup {
    private WelcomePopup() {}

    static void showIfEnabled(Activity activity, JSONObject config) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || config == null || !config.optBoolean("enabled", true)) return;
        JSONObject popup = config.optJSONObject("popup");
        if (popup == null || !popup.optBoolean("enabled", true)
                || !popup.optBoolean("showOnFirstLaunch", true)
                || !UniversalAppManager.shouldShowWelcome(activity)) return;

        int padding = (int) (20 * activity.getResources().getDisplayMetrics().density);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padding, padding / 2, padding, 0);

        JSONObject profile = config.optJSONObject("profile");
        if (profile != null) {
            String displayName = profile.optString("displayName", "").trim();
            if (!displayName.isEmpty()) {
                TextView name = new TextView(activity);
                name.setText(displayName);
                name.setTextSize(20);
                name.setTypeface(null, android.graphics.Typeface.BOLD);
                content.addView(name);
            }
            String description = profile.optString("description", "").trim();
            if (!description.isEmpty()) {
                TextView details = new TextView(activity);
                details.setText(description);
                details.setTextSize(14);
                content.addView(details);
            }
        }

        TextView message = new TextView(activity);
        message.setText(popup.optString("message", ""));
        message.setTextSize(16);
        content.addView(message);

        CheckBox dontShowAgain = new CheckBox(activity);
        dontShowAgain.setText("Don't show this again");
        dontShowAgain.setVisibility(popup.optBoolean("allowDontShowAgain", true)
                ? View.VISIBLE : View.GONE);
        content.addView(dontShowAgain);

        JSONArray links = config.optJSONArray("socialLinks");
        if (links != null) {
            for (int i = 0; i < links.length(); i++) {
                JSONObject link = links.optJSONObject(i);
                if (link == null || !link.optBoolean("enabled", false)) continue;
                String url = link.optString("url", "").trim();
                if (!ConfigValidator.isValidHttpsUrl(url)) continue;

                Button button = new Button(activity);
                button.setText(link.optString("label", "Open link"));
                button.setOnClickListener(view -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception ignored) {
                        // No compatible browser or activity is installed.
                    }
                });
                content.addView(button);
            }
        }

        ScrollView scrollableContent = new ScrollView(activity);
        scrollableContent.setFillViewport(false);
        scrollableContent.addView(content);
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(popup.optString("title", "Welcome"))
                .setView(scrollableContent)
                .setPositiveButton("Close", null)
                .create();

        // Apply close policy for every dismissal path (button, Back, or outside tap).
        dialog.setOnDismissListener(ignored -> {
            if (dontShowAgain.isChecked() || !popup.optBoolean("showAgainAfterClose", true)) {
                UniversalAppManager.setDontShowWelcomeAgain(activity, true);
            }
        });
        dialog.show();
    }
}
