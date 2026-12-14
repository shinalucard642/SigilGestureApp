package com.anontek.gestureapp3;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/** Shows a handle; tapping it opens a sheet where a sigil opens the mapped app. */
public class SigilAccessibilityService extends AccessibilityService {

    private WindowManager wm;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private View handle;
    private View canvas;
    private SigilDrawView drawView;
    private TextView statusText;

    private boolean started;

    private final Runnable sync = new Runnable() {
        @Override
        public void run() {
            if (started) {
                boolean can = Settings.canDrawOverlays(SigilAccessibilityService.this);
                if (can && handle == null) {
                    showHandle();
                } else if (!can && handle != null) {
                    hideCanvas();
                    removeHandle();
                }
            }
            handler.postDelayed(this, 2500);
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        started = true;
        if (Settings.canDrawOverlays(this)) showHandle();
        handler.removeCallbacks(sync);
        handler.postDelayed(sync, 2500);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        started = false;
        handler.removeCallbacksAndMessages(null);
        hideCanvas();
        removeHandle();
        super.onDestroy();
    }

    // ---------------- handle ----------------

    private void showHandle() {
        if (handle != null || wm == null) return;

        int size = px(52);
        StarView tv = new StarView(this);
        tv.setContentDescription("Magic Box sigils");
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0xE6050308);
        bg.setStroke(px(1), 0xCCD9B463);
        tv.setBackground(bg);
        tv.setElevation(px(6));

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        DisplayMetrics m = metrics();
        android.content.SharedPreferences pos = getSharedPreferences("overlay", MODE_PRIVATE);
        int savedX = pos.getInt("handle_x", -1);
        int savedY = pos.getInt("handle_y", -1);
        p.x = savedX >= 0 ? savedX : Math.max(0, m.widthPixels - size - px(8));
        p.y = savedY >= 0 ? savedY : px(88);

        final int slop = ViewConfiguration.get(this).getScaledTouchSlop();
        final float[] startRaw = new float[2];
        final int[] startWin = new int[2];
        final boolean[] dragged = new boolean[1];
        final int[] maxX = {m.widthPixels - size};
        final int[] maxY = {m.heightPixels - size};

        tv.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startRaw[0] = e.getRawX();
                    startRaw[1] = e.getRawY();
                    startWin[0] = p.x;
                    startWin[1] = p.y;
                    dragged[0] = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getRawX() - startRaw[0];
                    float dy = e.getRawY() - startRaw[1];
                    if (Math.abs(dx) > slop || Math.abs(dy) > slop) dragged[0] = true;
                    if (dragged[0]) {
                        p.x = Math.max(0, Math.min(maxX[0], (int) (startWin[0] + dx)));
                        p.y = Math.max(0, Math.min(maxY[0], (int) (startWin[1] + dy)));
                        try {
                            wm.updateViewLayout(handle, p);
                        } catch (Exception ignored) {
                        }
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (dragged[0]) {
                        pos.edit().putInt("handle_x", p.x).putInt("handle_y", p.y).apply();
                    } else {
                        openCanvas();
                    }
                    return true;
                default:
                    return false;
            }
        });

        try {
            wm.addView(tv, p);
            handle = tv;
        } catch (Exception e) {
            handle = null;
            toast("Magic Box needs the overlay permission");
        }
    }

    private void removeHandle() {
        if (handle == null || wm == null) return;
        try {
            wm.removeView(handle);
        } catch (Exception ignored) {
        }
        handle = null;
    }

    // ---------------- drawing sheet ----------------

    private void openCanvas() {
        if (canvas != null || wm == null) return;

        FrameLayout root = new FrameLayout(this) {
            @Override
            public boolean dispatchKeyEvent(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                    hideCanvas();
                    return true;
                }
                return super.dispatchKeyEvent(event);
            }
        };
        // Fully transparent: the gesture is drawn straight over whatever is on screen.

        drawView = new SigilDrawView(this);
        drawView.setBackgroundColor(Color.TRANSPARENT);
        drawView.setInkColor(0xFFFF6D00);
        drawView.enableShadow();
        drawView.setGridVisible(false);
        root.addView(drawView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        drawView.setListener(this::onSigilDrawn);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED;
        p.setTitle("Magic Box sigil");

        try {
            wm.addView(root, p);
            canvas = root;
        } catch (Exception e) {
            canvas = null;
            drawView = null;
            statusText = null;
            toast("Couldn't open the drawing layer");
        }
    }

    private void hideCanvas() {
        if (canvas != null && wm != null) {
            try {
                wm.removeView(canvas);
            } catch (Exception ignored) {
            }
        }
        canvas = null;
        drawView = null;
        statusText = null;
    }

    private void onSigilDrawn(float[] pts) {
        float[] norm = Sigil.normalize(pts);
        if (norm == null) {
            showStatus("Draw a longer stroke");
            if (drawView != null) drawView.clear();
            return;
        }

        List<SigilStore.Entry> all = new SigilStore(this).all();
        if (all.isEmpty()) {
            showStatus("No sigils bound yet — open Magic Box and bind one");
            if (drawView != null) drawView.clear();
            return;
        }

        SigilStore.Entry best = null;
        float bestD = Float.MAX_VALUE;
        for (SigilStore.Entry e : all) {
            float dist = Sigil.distance(norm, e.norm);
            if (dist < bestD) {
                bestD = dist;
                best = e;
            }
        }

        if (best != null && bestD <= Sigil.MATCH_THRESHOLD) {
            hideCanvas();
            launch(best);
        } else {
            showStatus("No sigil matched — try again");
            if (drawView != null) drawView.clear();
        }
    }

    private void showStatus(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    private void launch(SigilStore.Entry e) {
        Intent i = getPackageManager().getLaunchIntentForPackage(e.pkg);
        if (i == null) {
            toast("Can't open " + e.label);
            return;
        }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            startActivity(i);
        } catch (Exception ex) {
            toast("Couldn't open " + e.label);
        }
    }

    // ---------------- helpers ----------------

    private DisplayMetrics metrics() {
        DisplayMetrics m = new DisplayMetrics();
        m.setTo(getResources().getDisplayMetrics());
        try {
            android.graphics.Rect b = wm.getCurrentWindowMetrics().getBounds();
            if (b.width() > 0 && b.height() > 0) {
                m.widthPixels = b.width();
                m.heightPixels = b.height();
            }
        } catch (Throwable ignored) {
        }
        return m;
    }

    private int px(float dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
