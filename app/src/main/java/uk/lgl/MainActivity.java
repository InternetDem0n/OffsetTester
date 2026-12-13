package uk.lgl;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import uk.lgl.modmenu.FloatingModMenuService;
import Nepmods.Tester.R;

public class MainActivity extends Activity {
    static {
        System.loadLibrary("MyLibName");
    }
    private TextView status;
    private static final int OVERLAY_REQUEST = 4102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        buildDashboard();
        updateStatus();
    }

    private void buildDashboard() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setBackgroundColor(0xFF171923);

        TextView heading = new TextView(this);
        heading.setText("OFFSET TESTER");
        heading.setTextColor(0xFFFFFFFF);
        heading.setTextSize(24);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Activity lifecycle monitor and floating tools");
        subtitle.setTextColor(0xFFB8C0D0);
        subtitle.setTextSize(14);
        root.addView(subtitle);

        status = new TextView(this);
        status.setTextColor(0xFF8FE3B0);
        status.setTextSize(14);
        status.setPadding(0, 24, 0, 24);
        root.addView(status);

        Button start = new Button(this);
        start.setText("Enable floating menu");
        start.setOnClickListener(v -> enableFloatingMenu());
        root.addView(start);

        Button stop = new Button(this);
        stop.setText("Stop floating menu");
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, FloatingModMenuService.class));
            Toast.makeText(this, "Floating menu stopped", Toast.LENGTH_SHORT).show();
            updateStatus();
        });
        root.addView(stop);

        TextView monitorInfo = new TextView(this);
        monitorInfo.setText("ACTIVITY MONITOR\nLifecycle events for activities in this application are recorded with the tag OffsetActivityMonitor in Logcat.");
        monitorInfo.setTextColor(0xFFE1E5EE);
        monitorInfo.setTextSize(14);
        monitorInfo.setPadding(0, 28, 0, 12);
        root.addView(monitorInfo);

        Button openLogs = new Button(this);
        openLogs.setText("Monitoring enabled");
        openLogs.setEnabled(false);
        root.addView(openLogs);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void enableFloatingMenu() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(permission, OVERLAY_REQUEST);
            return;
        }
        startService(new Intent(this, FloatingModMenuService.class));
        Toast.makeText(this, "Floating menu enabled", Toast.LENGTH_SHORT).show();
        updateStatus();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OVERLAY_REQUEST) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)) {
                startService(new Intent(this, FloatingModMenuService.class));
                Toast.makeText(this, "Floating menu enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Overlay permission was not granted", Toast.LENGTH_LONG).show();
            }
            updateStatus();
        }
    }

    private void updateStatus() {
        if (status == null) return;
        boolean allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this);
        status.setText("Overlay permission: " + (allowed ? "GRANTED" : "NOT GRANTED")
                + "\nActivity monitor: ACTIVE (this app only)");
    }
}
