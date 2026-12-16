package com.anontek.gestureapp3;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** The altar: a compass that points to each quarter of the work. */
public class MainActivity extends Activity {

    private TextView statusLine;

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
        root.setPadding(Altar.px(this, 18), Altar.px(this, 14),
                Altar.px(this, 18), Altar.px(this, 120));
        sc.addView(root, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        frame.addView(sc, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        CandleView candles = new CandleView(this);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(MATCH_PARENT, Altar.px(this, 132));
        clp.gravity = Gravity.BOTTOM;
        frame.addView(candles, clp);
        setContentView(frame);

        frame.setOnApplyWindowInsetsListener((v, insets) -> {
            root.setPadding(Altar.px(this, 18), insets.getSystemWindowInsetTop() + Altar.px(this, 10),
                    Altar.px(this, 18), Altar.px(this, 120));
            clp.bottomMargin = insets.getSystemWindowInsetBottom();
            return insets;
        });

        SealView seal = new SealView(this);
        LinearLayout.LayoutParams sealLp = new LinearLayout.LayoutParams(
                Altar.px(this, 62), Altar.px(this, 62));
        sealLp.gravity = Gravity.CENTER_HORIZONTAL;
        root.addView(seal, sealLp);

        root.addView(Altar.heading(this, "MAGIC BOX"), top(6));

        TextView title = new TextView(this);
        title.setText("SIGIL CREATOR");
        title.setTextColor(Altar.GOLD);
        title.setTextSize(28);
        title.setTypeface(Altar.serif());
        title.setLetterSpacing(0.15f);
        title.setGravity(Gravity.CENTER);
        root.addView(title, top(2));

        TextView sub = new TextView(this);
        sub.setText("letters become numbers · numbers become a sigil");
        sub.setTextColor(Altar.ASH);
        sub.setTextSize(11);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub, top(6));

        CompassView compass = new CompassView(this);
        compass.setListener(dir -> {
            switch (dir) {
                case CompassView.NORTH:
                    startActivity(new Intent(this, BoxActivity.class));
                    break;
                case CompassView.EAST:
                    startActivity(new Intent(this, CustomizeActivity.class));
                    break;
                case CompassView.SOUTH:
                    startActivity(new Intent(this, SavedSigilsActivity.class));
                    break;
                default:
                    startActivity(new Intent(this, SettingsActivity.class));
                    break;
            }
        });
        LinearLayout.LayoutParams clpCompass = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        clpCompass.topMargin = Altar.px(this, 6);
        root.addView(compass, clpCompass);

        TextView legend = Altar.caption(this,
                "north forges the box · east binds a sigil to an app\n"
                        + "south holds what is bound · west keeps the circle");
        legend.setTextColor(Altar.MUTED);
        legend.setLineSpacing(Altar.px(this, 4), 1f);
        root.addView(legend, top(6));

        statusLine = Altar.caption(this, "");
        statusLine.setTextColor(0xFF7A6B84);
        root.addView(statusLine, top(14));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (statusLine != null) statusLine.setText(AltarStatus.summary(this));
    }

    private LinearLayout.LayoutParams top(int t) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        p.topMargin = Altar.px(this, t);
        return p;
    }
}
