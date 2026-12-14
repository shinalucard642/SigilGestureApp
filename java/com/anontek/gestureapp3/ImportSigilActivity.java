package com.anontek.gestureapp3;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Takes a sigil made in the box (label + normalized path in the intent) and binds it to one of
 * the installed apps. The user can trace it first so their own hand matches the stored shape.
 */
public class ImportSigilActivity extends Activity {

    private final List<String> labels = new ArrayList<>();
    private final List<String> pkgs = new ArrayList<>();
    private Spinner spinner;
    private SigilDrawView drawView;
    private SigilPreviewView preview;
    private TextView status;

    private String sigilLabel = "sigil";
    private float[] norm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Altar.INK);
        w.setNavigationBarColor(Altar.INK);

        readIntent();

        FrameLayout frame = new FrameLayout(this);
        frame.addView(new AltarBackdrop(this), new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);
        sc.setClipToPadding(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(120));
        sc.addView(root, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        frame.addView(sc, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        CandleView candles = new CandleView(this);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(MATCH_PARENT, dp(96));
        clp.gravity = Gravity.BOTTOM;
        frame.addView(candles, clp);
        setContentView(frame);

        frame.setOnApplyWindowInsetsListener((v, insets) -> {
            root.setPadding(dp(20), insets.getSystemWindowInsetTop() + dp(12),
                    dp(20), dp(120));
            clp.bottomMargin = insets.getSystemWindowInsetBottom();
            return insets;
        });

        TextView back = new TextView(this);
        back.setText("\u2039  THE ALTAR");
        back.setTextColor(Altar.ASH);
        back.setTextSize(11);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setLetterSpacing(0.16f);
        back.setPadding(0, dp(6), dp(12), dp(6));
        back.setOnClickListener(v -> finish());
        root.addView(back, new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));

        root.addView(Altar.heading(this, "MAGIC BOX"), top(dp(2)));

        TextView title = new TextView(this);
        title.setText("BIND THIS SIGIL");
        title.setTextColor(Altar.GOLD);
        title.setTextSize(24);
        title.setTypeface(Altar.serif());
        title.setLetterSpacing(0.16f);
        title.setGravity(Gravity.CENTER);
        root.addView(title, top(dp(4)));

        TextView labelView = new TextView(this);
        labelView.setText(sigilLabel.toUpperCase());
        labelView.setTextSize(13);
        labelView.setLetterSpacing(0.3f);
        labelView.setGravity(Gravity.CENTER);
        labelView.setTextColor(Altar.EMBER);
        root.addView(labelView, top(dp(6)));

        preview = new SigilPreviewView(this);
        preview.setBackground(Altar.panel(this));
        preview.setSigil(norm, Altar.GOLD);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(dp(104), dp(104));
        pp.gravity = Gravity.CENTER_HORIZONTAL;
        pp.topMargin = dp(12);
        root.addView(preview, pp);

        TextView step1 = new TextView(this);
        step1.setText("1. CHOOSE THE APP");
        step1.setTextSize(11);
        step1.setTypeface(Typeface.DEFAULT_BOLD);
        step1.setLetterSpacing(0.22f);
        step1.setTextColor(Altar.BONE);
        root.addView(step1, top(dp(20)));

        spinner = new Spinner(this);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= pkgs.size()) return;
                SigilStore.Entry existing = new SigilStore(ImportSigilActivity.this)
                        .get(pkgs.get(position));
                updateStatus(existing);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        spinner.setBackground(Altar.panelAlt(this));
        spinner.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(spinner, top(dp(10)));

        TextView step2 = new TextView(this);
        step2.setText("2. TRACE IT (OPTIONAL)");
        step2.setTextSize(11);
        step2.setTypeface(Typeface.DEFAULT_BOLD);
        step2.setLetterSpacing(0.22f);
        step2.setTextColor(Altar.BONE);
        root.addView(step2, top(dp(20)));

        status = new TextView(this);
        status.setText("");
        status.setTextSize(11);
        status.setTextColor(Altar.MUTED);
        status.setGravity(Gravity.CENTER);
        root.addView(status, top(dp(6)));

        drawView = new SigilDrawView(this);
        drawView.setBackground(Altar.panel(this));
        drawView.setGridColor(0x14D9B463);
        drawView.setInkColor(0xFFE2662B);
        drawView.setGhost(norm);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(MATCH_PARENT, dp(340));
        dlp.topMargin = dp(10);
        root.addView(drawView, dlp);

        TextView save = Altar.button(this, "Bind It", true);
        save.setTextSize(15);
        save.setLetterSpacing(0.16f);
        save.setOnClickListener(v -> saveMapping());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(MATCH_PARENT, dp(54));
        sp.topMargin = dp(16);
        root.addView(save, sp);

        TextView clear = new TextView(this);
        clear.setText("clear the tracing");
        clear.setTextSize(12);
        clear.setTextColor(Altar.MUTED);
        clear.setGravity(Gravity.CENTER);
        clear.setPadding(0, dp(12), 0, dp(12));
        clear.setOnClickListener(v -> drawView.clear());
        root.addView(clear, top(dp(2)));

        loadApps();
    }

    private void readIntent() {
        Intent in = getIntent();
        String l = in == null ? null : in.getStringExtra("label");
        if (l != null && !l.trim().isEmpty()) sigilLabel = l.trim();
        float[] p = in == null ? null : in.getFloatArrayExtra("norm");
        if (p == null) p = in == null ? null : in.getFloatArrayExtra("path");
        norm = fit(p);
    }

    /** Keeps a valid 32-point path, re-fitting it if it arrives in other units. */
    private float[] fit(float[] p) {
        if (p == null || p.length < 6) return null;
        if (p.length == Sigil.N * 2) return p;
        return Sigil.normalize(p);
    }

    private void updateStatus(SigilStore.Entry existing) {
        if (norm == null) {
            status.setText("this sigil arrived without a shape — make it again in the box");
            return;
        }
        if (existing == null) {
            status.setText("nothing bound here yet — trace it, or bind the sigil as it is");
        } else {
            status.setText("replaces the bound sigil: " + existing.label);
        }
    }

    private ArrayAdapter<String> appAdapter() {
        return new ArrayAdapter<String>(this, 0, labels) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                return itemView(position, convertView);
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                return itemView(position, convertView);
            }

            private View itemView(int position, View convertView) {
                TextView tv;
                if (convertView instanceof TextView) {
                    tv = (TextView) convertView;
                } else {
                    tv = new TextView(ImportSigilActivity.this);
                    tv.setTextSize(16);
                    tv.setPadding(dp(16), dp(14), dp(16), dp(14));
                }
                tv.setText(getItem(position));
                tv.setTextColor(Altar.BONE);
                tv.setBackgroundColor(Altar.PANEL_HI);
                return tv;
            }
        };
    }

    private void loadApps() {
        final PackageManager pm = getPackageManager();
        new Thread(() -> {
            Intent main = new Intent(Intent.ACTION_MAIN, null);
            main.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> ris;
            try {
                ris = pm.queryIntentActivities(main, 0);
            } catch (Exception e) {
                ris = new ArrayList<>();
            }
            List<String[]> apps = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (ResolveInfo ri : ris) {
                if (ri.activityInfo == null) continue;
                String pkg = ri.activityInfo.packageName;
                if (!seen.add(pkg)) continue;
                CharSequence lab = ri.loadLabel(pm);
                apps.add(new String[]{lab == null ? pkg : lab.toString(), pkg});
            }
            Collections.sort(apps, (a, b) -> a[0].compareToIgnoreCase(b[0]));

            runOnUiThread(() -> {
                labels.clear();
                pkgs.clear();
                for (String[] a : apps) {
                    labels.add(a[0]);
                    pkgs.add(a[1]);
                }
                if (labels.isEmpty()) labels.add("No apps found");
                spinner.setAdapter(appAdapter());
                if (!pkgs.isEmpty()) spinner.setSelection(0);
            });
        }).start();
    }

    private void saveMapping() {
        int pos = spinner.getSelectedItemPosition();
        if (pos < 0 || pos >= pkgs.size()) {
            toast("Pick an app first");
            return;
        }
        float[] path = norm;
        if (drawView.hasDrawing()) {
            float[] traced = Sigil.normalize(drawView.points());
            if (traced == null) {
                toast("That stroke is too small — draw it bigger");
                return;
            }
            path = traced;
        }
        if (path == null) {
            toast("No sigil to bind — make it again in the box");
            return;
        }
        String pkg = pkgs.get(pos);
        String label = labels.get(pos);
        new SigilStore(this).put(pkg, label, path);
        toast("Bound to " + label);
        finish();
    }

    private LinearLayout.LayoutParams top(int t) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        p.topMargin = t;
        return p;
    }

    private int dp(float v) {
        return Altar.px(this, v);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
