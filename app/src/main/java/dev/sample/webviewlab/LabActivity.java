package dev.sample.webviewlab;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class LabActivity extends Activity {
    private WebView page;
    private TextView report;
    private int run;
    private long start;
    private boolean finished, frameReady;
    private String events;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int gap = Math.round(16 * getResources().getDisplayMetrics().density);
        root.setPadding(gap, gap, gap, gap);
        TextView heading = new TextView(this);
        heading.setTextSize(22);
        heading.setText("WebView Lab  /  Android " + Build.VERSION.RELEASE);
        root.addView(heading);
        String[] labels = {"Control", "Hidden", "Empty"};
        LinearLayout choices = new LinearLayout(this);
        for (int i = 0; i < labels.length; i++) {
            final int mode = i;
            Button button = new Button(this);
            button.setText(labels[i]);
            button.setOnClickListener(v -> load(mode));
            choices.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(choices);
        report = new TextView(this);
        report.setTextIsSelectable(true);
        root.addView(report);
        page = new WebView(this);
        page.getSettings().setAllowFileAccess(false);
        page.getSettings().setAllowContentAccess(false);
        page.getSettings().setBlockNetworkLoads(true);
        page.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                final int id = run;
                if (finished || !address(id).equals(url)) return;
                finished = true;
                record("Document finished");
                if (!view.isShown()) return;
                view.postVisualStateCallback(id, new WebView.VisualStateCallback() {
                    @Override public void onComplete(long requestId) {
                        if (requestId != run || isDestroyed()) return;
                        frameReady = true;
                        record("Visual state ready");
                    }
                });
            }
        });
        root.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        page.post(() -> { if (run == 0 && !isDestroyed()) load(0); });
    }

    private static String address(int id) {
        return "https://lab.invalid/run/" + id;
    }

    private void load(int mode) {
        run++;
        page.stopLoading();
        start = SystemClock.elapsedRealtime();
        events = "";
        finished = frameReady = false;
        page.setVisibility(mode == 1 ? View.INVISIBLE : View.VISIBLE);
        record("Load requested");
        String content = mode == 2 ? "" : "<h2>Local HTML is visible</h2>";
        String html = "<meta name='viewport' content='width=device-width'>" +
            "<body style='background:#e1f6f0;color:#164439;padding:16px'>" + content + "</body>";
        page.loadDataWithBaseURL(address(run), html, "text/html", "UTF-8", null);
    }

    private void record(String event) {
        events += (SystemClock.elapsedRealtime() - start) + " ms  " + event + "\n";
        android.content.pm.PackageInfo provider = WebView.getCurrentWebViewPackage();
        report.setText("WebView " + (provider == null ? "unknown" : provider.versionName)
            + "  /  Run " + run + "\n" + events + Probe.diagnose(page.isShown(),
            page.getWidth(), page.getHeight(), finished, frameReady));
    }

    @Override protected void onDestroy() {
        run++;
        ((LinearLayout) page.getParent()).removeView(page);
        page.destroy();
        super.onDestroy();
    }
}
