package com.anontek.gestureapp3;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** West: the permits and the dry facts of the circle. */
public class SettingsActivity extends Activity {

    private LinearLayout accessRow;
    private LinearLayout overlayRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Altar.INK);
        w.setNavigationBarColor(Altar.INK);

        FrameLayout frame = new FrameLayout(this);
        frame.addView(new AltarBackdrop(this), new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);
        sc.setClipToPadding(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Altar.px(this, 20), Altar.px(this, 16),
                Altar.px(this, 20), Altar.px(this, 124));
        sc.addView(root, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        frame.addView(sc, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        CandleView candles = new CandleView(this);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(MATCH_PARENT, Altar.px(this, 104));
        clp.gravity = Gravity.BOTTOM;
        frame.addView(candles, clp);
        setContentView(frame);

        frame.setOnApplyWindowInsetsListener((v, insets) -> {
            root.setPadding(Altar.px(this, 20), insets.getSystemWindowInsetTop() + Altar.px(this, 12),
                    Altar.px(this, 20), Altar.px(this, 124));
            clp.bottomMargin = insets.getSystemWindowInsetBottom();
            return insets;
        });

        TextView back = new TextView(this);
        back.setText("\u2039  THE COMPASS");
        back.setTextColor(Altar.ASH);
        back.setTextSize(11);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setLetterSpacing(0.16f);
        back.setPadding(0, Altar.px(this, 6), Altar.px(this, 12), Altar.px(this, 6));
        back.setOnClickListener(v -> finish());
        root.addView(back, new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));

        root.addView(Altar.heading(this, "WEST"), top(2));

        TextView title = new TextView(this);
        title.setText("THE CIRCLE");
        title.setTextColor(Altar.GOLD);
        title.setTextSize(25);
        title.setTypeface(Altar.serif());
        title.setLetterSpacing(0.18f);
        title.setGravity(Gravity.CENTER);
        root.addView(title, top(4));

        root.addView(Altar.caption(this, "what the ritual needs to work"), top(6));

        LinearLayout permits = new LinearLayout(this);
        permits.setOrientation(LinearLayout.VERTICAL);
        permits.setBackground(Altar.panel(this));
        permits.setPadding(Altar.px(this, 16), Altar.px(this, 12),
                Altar.px(this, 16), Altar.px(this, 10));
        root.addView(permits, top(18));

        permits.addView(Altar.heading(this, "PERMITS"));

        accessRow = statusRow(permits, "Accessibility", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (Exception e) {
                toast("Couldn't open the accessibility settings");
            }
        });

        overlayRow = statusRow(permits, "Draw over apps", v -> {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                toast("Couldn't open the overlay settings");
            }
        });

        LinearLayout altarCare = new LinearLayout(this);
        altarCare.setOrientation(LinearLayout.VERTICAL);
        altarCare.setBackground(Altar.panel(this));
        altarCare.setPadding(Altar.px(this, 16), Altar.px(this, 12),
                Altar.px(this, 16), Altar.px(this, 14));
        root.addView(altarCare, top(14));

        altarCare.addView(Altar.heading(this, "THE LEDGER"));

        TextView shelf = Altar.button(this, "Open the Sigil Shelf", false);
        shelf.setOnClickListener(v -> startActivity(new Intent(this, SavedActivity.class)));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(MATCH_PARENT, Altar.px(this, 48));
        slp.topMargin = Altar.px(this, 12);
        altarCare.addView(shelf, slp);

        TextView breakAll = Altar.button(this, "Break Every Binding", false);
        breakAll.setTextColor(0xFFC86565);
        breakAll.setOnClickListener(v -> confirmBreak());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(MATCH_PARENT, Altar.px(this, 48));
        blp.topMargin = Altar.px(this, 10);
        altarCare.addView(breakAll, blp);

        LinearLayout about = new LinearLayout(this);
        about.setOrientation(LinearLayout.VERTICAL);
        about.setPadding(Altar.px(this, 4), Altar.px(this, 6),
                Altar.px(this, 4), Altar.px(this, 6));
        root.addView(about, top(16));

        about.addView(Altar.heading(this, "SIGIL GESTURE APP 2.2"));

        TextView blurb = new TextView(this);
        blurb.setText("letters become numbers, numbers become a sigil, and the sigil opens the app "
                + "you bound it to. saved images live in Pictures/SigilBox. free software, "
                + "GPL-3.0, no internet permission.");
        blurb.setTextSize(12);
        blurb.setTextColor(Altar.MUTED);
        blurb.setGravity(Gravity.CENTER);
        blurb.setLineSpacing(Altar.px(this, 3), 1f);
        LinearLayout.LayoutParams blp2 = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        blp2.topMargin = Altar.px(this, 10);
        about.addView(blurb, blp2);
    }

    private LinearLayout statusRow(LinearLayout parent, String name, android.view.View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, Altar.px(this, 12), 0, Altar.px(this, 12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        lp.topMargin = Altar.px(this, 2);
        parent.addView(row, lp);

        TextView dot = new TextView(this);
        dot.setText("\u25CF");
        dot.setTextSize(10);
        row.addView(dot, new LinearLayout.LayoutParams(Altar.px(this, 18), WRAP_CONTENT));

        TextView label = new TextView(this);
        label.setText(name);
        label.setTextColor(Altar.BONE);
        label.setTextSize(14);
        label.setTypeface(Altar.roman());
        row.addView(label, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

        TextView value = new TextView(this);
        value.setTextSize(11);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        value.setLetterSpacing(0.14f);
        row.addView(value);

        row.setTag(new TextView[]{dot, value});
        row.setBackground(Altar.press(new ColorDrawable(Color.TRANSPARENT)));
        row.setOnClickListener(click);
        return row;
    }

    @Override
    protected void onResume() {
        super.onResume();
        setRow(accessRow, AltarStatus.accessibility(this));
        setRow(overlayRow, AltarStatus.overlay(this));
    }

    private void setRow(LinearLayout row, boolean on) {
        if (row == null || row.getTag() == null) return;
        TextView[] parts = (TextView[]) row.getTag();
        parts[0].setTextColor(on ? 0xFF66D98B : 0xFF8E1B1B);
        parts[1].setText(on ? "ENABLED" : "OFF");
        parts[1].setTextColor(on ? 0xFF8FD9A8 : 0xFFC86565);
    }

    private void confirmBreak() {
        new AlertDialog.Builder(this)
                .setTitle("Break every binding?")
                .setMessage("This forgets every sigil the circle holds.")
                .setPositiveButton("Break them", (d, w) -> {
                    new SigilStore(this).clear();
                    toast("Every binding is broken");
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private LinearLayout.LayoutParams top(int t) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        p.topMargin = Altar.px(this, t);
        return p;
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
