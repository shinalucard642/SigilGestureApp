package com.anontek.gestureapp3;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** Everything the circle has bound: which sigil opens which app. */
public class SavedSigilsActivity extends Activity {

    private final List<SigilStore.Entry> entries = new ArrayList<>();
    private BaseAdapter adapter;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Altar.INK);
        w.setNavigationBarColor(Altar.INK);

        FrameLayout frame = new FrameLayout(this);
        frame.addView(new AltarBackdrop(this), new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(8));
        frame.addView(root, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        CandleView candles = new CandleView(this);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(MATCH_PARENT, dp(96));
        clp.gravity = Gravity.BOTTOM;
        frame.addView(candles, clp);
        setContentView(frame);

        frame.setOnApplyWindowInsetsListener((v, insets) -> {
            root.setPadding(dp(20), insets.getSystemWindowInsetTop() + dp(12), dp(20), dp(8));
            clp.bottomMargin = insets.getSystemWindowInsetBottom();
            return insets;
        });

        TextView back = new TextView(this);
        back.setText("\u2039  THE ALTAR");
        back.setTextColor(Altar.ASH);
        back.setTextSize(11);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setLetterSpacing(0.16f);
        back.setPadding(0, dp(4), dp(12), dp(10));
        back.setOnClickListener(v -> finish());
        root.addView(back, new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));

        root.addView(Altar.heading(this, "MAGIC BOX"));

        TextView title = new TextView(this);
        title.setText("BOUND SIGILS");
        title.setTextColor(Altar.GOLD);
        title.setTextSize(25);
        title.setTypeface(Altar.serif());
        title.setLetterSpacing(0.18f);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        tlp.topMargin = dp(4);
        root.addView(title, tlp);

        TextView hint = new TextView(this);
        hint.setText("draw one over any screen to open the app");
        hint.setTextSize(11);
        hint.setTextColor(Altar.MUTED);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        hlp.topMargin = dp(8);
        root.addView(hint, hlp);

        TextView shelfBtn = Altar.button(this, "Open the Sigil Shelf", false);
        shelfBtn.setOnClickListener(v -> startActivity(new Intent(this, SavedActivity.class)));
        LinearLayout.LayoutParams shlp = new LinearLayout.LayoutParams(MATCH_PARENT, dp(46));
        shlp.topMargin = dp(12);
        root.addView(shelfBtn, shlp);

        ListView list = new ListView(this);
        list.setDivider(null);
        list.setClipToPadding(false);
        list.setPadding(0, dp(10), 0, dp(96));
        adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return entries.size();
            }

            @Override
            public Object getItem(int position) {
                return entries.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return row(entries.get(position));
            }
        };
        list.setAdapter(adapter);
        root.addView(list, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f));

        emptyView = new TextView(this);
        emptyView.setText("nothing bound yet — bind a sigil to an app");
        emptyView.setTextSize(14);
        emptyView.setTextColor(Altar.MUTED);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setPadding(dp(16), dp(24), dp(16), dp(24));
        root.addView(emptyView);

        TextView reset = Altar.button(this, "Break Every Binding", false);
        reset.setTextColor(0xFFC86565);
        reset.setOnClickListener(v -> confirmReset());
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(MATCH_PARENT, dp(48));
        rp.topMargin = dp(10);
        rp.bottomMargin = dp(100);
        root.addView(reset, rp);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        entries.clear();
        entries.addAll(new SigilStore(this).all());
        adapter.notifyDataSetChanged();
        emptyView.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private View row(SigilStore.Entry e) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Altar.panelAlt(this));
        row.setPadding(dp(12), dp(8), dp(6), dp(8));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        rlp.bottomMargin = dp(8);
        row.setLayoutParams(rlp);

        SigilPreviewView preview = new SigilPreviewView(this);
        preview.setSigil(e.norm, Altar.GOLD);
        row.addView(preview, new LinearLayout.LayoutParams(dp(52), dp(52)));

        TextView label = new TextView(this);
        label.setText(e.label);
        label.setTextSize(16);
        label.setTypeface(Altar.roman());
        label.setTextColor(Altar.BONE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f);
        lp.leftMargin = dp(14);
        row.addView(label, lp);

        ImageButton del = new ImageButton(this);
        del.setImageResource(android.R.drawable.ic_menu_delete);
        del.setBackgroundColor(0x00000000);
        del.setColorFilter(0xFFC86565);
        del.setContentDescription("Delete " + e.label);
        del.setPadding(dp(10), dp(10), dp(10), dp(10));
        del.setOnClickListener(v -> {
            new SigilStore(this).remove(e.pkg);
            reload();
        });
        row.addView(del, new LinearLayout.LayoutParams(dp(44), dp(44)));
        return row;
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("Break every binding?")
                .setMessage("This forgets every sigil saved in the circle.")
                .setPositiveButton("Break them", (di, w) -> {
                    new SigilStore(this).clear();
                    reload();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(float v) {
        return Altar.px(this, v);
    }
}
