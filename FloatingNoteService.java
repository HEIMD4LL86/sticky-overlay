package com.fortini.stickyoverlay;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.Build;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.util.*;

public class FloatingNoteService extends Service {
    private WindowManager wm;
    private final ArrayList<NoteHolder> notes = new ArrayList<>();
    private SharedPreferences prefs;
    private int nextId = 1;

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        prefs = getSharedPreferences("notes", MODE_PRIVATE);
        createNotification();
        if (Settings.canDrawOverlays(this)) {
            loadNotes();
            addToolbar();
            if (notes.isEmpty()) addNote("Tocca qui per scrivere", 120, 260, 560, 360);
        }
    }

    private void createNotification() {
        String id = "sticky_overlay";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(id, "Sticky Overlay", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
        Intent i = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, id)
                .setContentTitle("Sticky Overlay attivo")
                .setContentText("I tuoi post-it sono visibili sopra le altre app.")
                .setSmallIcon(android.R.drawable.ic_menu_edit)
                .setContentIntent(pi)
                .build();
        startForeground(1, n);
    }

    private WindowManager.LayoutParams params(int x, int y, int w, int h) {
        int type = Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, h, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.x = x; p.y = y;
        return p;
    }

    private void addToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(0xEE333333);
        Button add = new Button(this); add.setText("+ Post-it");
        Button hide = new Button(this); hide.setText("Stop");
        bar.addView(add); bar.addView(hide);
        WindowManager.LayoutParams p = params(20, 80, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT);
        wm.addView(bar, p);
        add.setOnClickListener(v -> addNote("", 130, 300, 560, 360));
        hide.setOnClickListener(v -> stopSelf());
        enableDrag(bar, p, null);
    }

    private void addNote(String text, int x, int y, int w, int h) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundResource(com.fortini.stickyoverlay.R.drawable.note_background);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.RIGHT);
        Button del = new Button(this); del.setText("×");
        top.addView(del, new LinearLayout.LayoutParams(90, 80));

        EditText edit = new EditText(this);
        edit.setText(text);
        edit.setTextSize(17);
        edit.setMinLines(4);
        edit.setGravity(Gravity.TOP | Gravity.START);
        edit.setBackgroundColor(0x00000000);
        edit.setHint("Scrivi appunto...");

        box.addView(top);
        box.addView(edit, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        WindowManager.LayoutParams p = params(x, y, w, h);
        NoteHolder holder = new NoteHolder(nextId++, box, edit, p);
        notes.add(holder);
        wm.addView(box, p);

        del.setOnClickListener(v -> { wm.removeView(box); notes.remove(holder); saveNotes(); });
        edit.setOnFocusChangeListener((v, has) -> { if (!has) saveNotes(); });
        edit.setOnClickListener(v -> focusNote(holder));
        enableDrag(box, p, holder);
        saveNotes();
    }

    private void focusNote(NoteHolder h) {
        h.params.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        wm.updateViewLayout(h.view, h.params);
        h.edit.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.showSoftInput(h.edit, InputMethodManager.SHOW_IMPLICIT);
    }

    private void enableDrag(View view, WindowManager.LayoutParams p, NoteHolder holder) {
        view.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY; float downX, downY; long downTime;
            public boolean onTouch(View v, android.view.MotionEvent e) {
                if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                    startX = p.x; startY = p.y; downX = e.getRawX(); downY = e.getRawY(); downTime = System.currentTimeMillis(); return false;
                } else if (e.getAction() == android.view.MotionEvent.ACTION_MOVE) {
                    float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                    if (Math.abs(dx) + Math.abs(dy) > 18) {
                        p.x = startX + (int) dx; p.y = startY + (int) dy; wm.updateViewLayout(view, p);
                    }
                } else if (e.getAction() == android.view.MotionEvent.ACTION_UP) {
                    if (holder != null) saveNotes();
                }
                return false;
            }
        });
    }

    private void saveNotes() {
        try {
            JSONArray arr = new JSONArray();
            for (NoteHolder n : notes) {
                JSONObject o = new JSONObject();
                o.put("text", n.edit.getText().toString());
                o.put("x", n.params.x); o.put("y", n.params.y); o.put("w", n.params.width); o.put("h", n.params.height);
                arr.put(o);
            }
            prefs.edit().putString("items", arr.toString()).apply();
        } catch (Exception ignored) {}
    }

    private void loadNotes() {
        String raw = prefs.getString("items", "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                addNote(o.optString("text"), o.optInt("x", 120), o.optInt("y", 260), o.optInt("w", 560), o.optInt("h", 360));
            }
        } catch (Exception ignored) {}
    }

    @Override public void onDestroy() {
        saveNotes();
        for (NoteHolder n : new ArrayList<>(notes)) try { wm.removeView(n.view); } catch (Exception ignored) {}
        notes.clear();
        super.onDestroy();
    }

    @Override public android.os.IBinder onBind(Intent intent) { return null; }

    static class NoteHolder {
        int id; View view; EditText edit; WindowManager.LayoutParams params;
        NoteHolder(int id, View v, EditText e, WindowManager.LayoutParams p) { this.id = id; view = v; edit = e; params = p; }
    }
}
