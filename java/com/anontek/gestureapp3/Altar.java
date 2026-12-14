package com.anontek.gestureapp3;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The look of the altar: colours, type and the carved-stone buttons. */
final class Altar {

    static final int INK = 0xFF050308;
    static final int INK_2 = 0xFF120A10;
    static final int PANEL = 0xFF120C16;
    static final int PANEL_HI = 0xFF1B1220;
    static final int BLOOD = 0xFF6E0F19;
    static final int BLOOD_HI = 0xFF9E1B1B;
    static final int EMBER = 0xFFDD5A22;
    static final int FLAME = 0xFFFFC65C;
    static final int GOLD = 0xFFD9B463;
    static final int GOLD_DIM = 0x66D9B463;
    static final int BONE = 0xFFEDE3D2;
    static final int ASH = 0xFF9B8DA6;
    static final int MUTED = 0xFF6C5F78;
    static final int VIOLET = 0xFF7A4DA8;

    private Altar() {
    }

    static int px(Context c, float dp) {
        return Math.round(dp * c.getResources().getDisplayMetrics().density);
    }

    static Typeface serif() {
        return Typeface.create(Typeface.SERIF, Typeface.BOLD);
    }

    static Typeface roman() {
        return Typeface.create(Typeface.SERIF, Typeface.NORMAL);
    }

    /** Carved slate panel with a thin gold rim. */
    static GradientDrawable panel(Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(PANEL);
        g.setStroke(px(c, 1), 0x40D9B463);
        g.setCornerRadius(px(c, 18));
        return g;
    }

    static GradientDrawable panelAlt(Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(PANEL_HI);
        g.setStroke(px(c, 1), 0x33D9B463);
        g.setCornerRadius(px(c, 14));
        return g;
    }

    /** Blood-red gradient for the deed itself. */
    static GradientDrawable blood(Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF4A0A11, 0xFF8C1720, 0xFF4A0A11});
        g.setStroke(px(c, 1), 0x99D9B463);
        g.setCornerRadius(px(c, 14));
        return g;
    }

    static GradientDrawable ghost(Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(0xFF0D0810);
        g.setStroke(px(c, 1), 0x66D9B463);
        g.setCornerRadius(px(c, 14));
        return g;
    }

    static RippleDrawable press(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(0x33D9B463), content, null);
    }

    /** A button that looks like a slab of stone lit by candlelight. */
    static TextView button(Context c, String text, boolean primary) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(14);
        t.setGravity(Gravity.CENTER);
        t.setAllCaps(true);
        t.setLetterSpacing(0.12f);
        t.setTextColor(primary ? BONE : GOLD);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(px(c, 14), px(c, 15), px(c, 14), px(c, 15));
        t.setMinHeight(px(c, 48));
        t.setBackground(press(primary ? blood(c) : ghost(c)));
        return t;
    }

    /** A small all-caps heading, like a line cut into a temple wall. */
    static TextView heading(Context c, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(11);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setLetterSpacing(0.42f);
        t.setTextColor(0xCCD9B463);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    static TextView caption(Context c, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(11);
        t.setLetterSpacing(0.06f);
        t.setTextColor(MUTED);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    static void add(LinearLayout root, View v, int topDp, int bottomDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = px(root.getContext(), topDp);
        p.bottomMargin = px(root.getContext(), bottomDp);
        root.addView(v, p);
    }

    /** Thin gold rule with a diamond in the middle. */
    static class Rule extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

        Rule(Context c) {
            super(c);
            paint.setColor(GOLD_DIM);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(Altar.px(c, 1));
        }

        @Override
        protected void onDraw(android.graphics.Canvas canvas) {
            float w = getWidth(), h = getHeight() / 2f;
            float mid = w / 2f;
            float gap = Altar.px(getContext(), 14);
            canvas.drawLine(Altar.px(getContext(), 6), h, mid - gap, h, paint);
            canvas.drawLine(mid + gap, h, w - Altar.px(getContext(), 6), h, paint);
            android.graphics.Path p = new android.graphics.Path();
            float d = Altar.px(getContext(), 4);
            p.moveTo(mid, h - d);
            p.lineTo(mid + d, h);
            p.lineTo(mid, h + d);
            p.lineTo(mid - d, h);
            p.close();
            paint.setStyle(android.graphics.Paint.Style.FILL);
            canvas.drawPath(p, paint);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
        }
    }

    static int blend(int from, int to, float t) {
        return Color.rgb(
                (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * t),
                (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * t),
                (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * t));
    }
}
