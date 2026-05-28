package com.fortini.stickyoverlay;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQUEST = 1001;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 22);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(44, 70, 44, 44);
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("Sticky Overlay");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView desc = new TextView(this);
        desc.setText("Crea post-it flottanti sopra altre app. Concedi il permesso overlay, poi premi Avvia.");
        desc.setTextSize(16);
        desc.setPadding(0, 30, 0, 30);
        root.addView(desc);

        Button permission = new Button(this);
        permission.setText("1. Concedi permesso overlay");
        permission.setOnClickListener(v -> openOverlaySettings());
        root.addView(permission);

        Button start = new Button(this);
        start.setText("2. Avvia post-it");
        start.setOnClickListener(v -> startOverlay());
        root.addView(start);

        Button stop = new Button(this);
        stop.setText("Ferma overlay");
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatingNoteService.class)));
        root.addView(stop);

        setContentView(root);
    }

    private void openOverlaySettings() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
        startActivityForResult(intent, OVERLAY_REQUEST);
    }

    private void startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Prima concedi il permesso overlay.", Toast.LENGTH_LONG).show();
            openOverlaySettings();
            return;
        }
        Intent intent = new Intent(this, FloatingNoteService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent); else startService(intent);
        Toast.makeText(this, "Post-it attivati.", Toast.LENGTH_SHORT).show();
    }
}
