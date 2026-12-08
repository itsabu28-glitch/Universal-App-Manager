package com.itsabu.uam.sample;
import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import com.itsabu.universalappmanager.UniversalAppManager;
/** Minimal host-app example showing asynchronous SDK initialization. */
public final class SampleActivity extends Activity {
    private TextView status;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        status = new TextView(this);
        status.setText("Universal App Manager demo\nLoading remote configuration…");
        status.setTextSize(18);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        status.setPadding(pad, pad, pad, pad);
        setContentView(status);
        UniversalAppManager.initialize(this, new UniversalAppManager.ConfigCallback() {
            @Override public void onLoaded(org.json.JSONObject config) {
                if (isFinishing() || isDestroyed()) return;
                status.setText("Configuration loaded successfully.");
                UniversalAppManager.showWelcomeIfNeeded(SampleActivity.this, config);
            }
            @Override public void onError(Exception error) {
                if (isFinishing() || isDestroyed()) return;
                status.setText("Configuration unavailable.\n" + error.getClass().getSimpleName()
                        + ": " + error.getMessage());
            }
        });
    }
}
