package com.anontek.gestureapp3;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.Locale;

/** Renders a finished sigil as a shareable / saveable PNG bitmap. */
public final class SigilExport {

    private SigilExport() {
    }

    static Bitmap render(String phrase, int size, int[] sequence, int[] labels, int[] cellOf,
                         boolean numberBox, boolean lines) {
        int w = 1200;
        int h = 1600;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{0xFF050308, 0xFF150A13, 0xFF050308}, new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(new RadialGradient(w / 2f, 1180, 780, 0x30B8451A, 0x00B8451A, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);

        // the seal behind the box
        Paint seal = new Paint(Paint.ANTI_ALIAS_FLAG);
        seal.setStyle(Paint.Style.STROKE);
        seal.setStrokeWidth(3f);
        seal.setColor(0x1FD9B463);
        float scx = w / 2f, scy = 770, sr = 560;
        c.drawCircle(scx, scy, sr, seal);
        c.drawCircle(scx, scy, sr * 0.9f, seal);
        Path pent = new Path();
        for (int i = 0; i <= 5; i++) {
            double a = -Math.PI / 2 + i * 4 * Math.PI / 5;
            float x = scx + (float) (Math.cos(a) * sr * 0.9f);
            float y = scy + (float) (Math.sin(a) * sr * 0.9f);
            if (i == 0) pent.moveTo(x, y);
            else pent.lineTo(x, y);
        }
        c.drawPath(pent, seal);

        Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
        label.setColor(0xB3D9B463);
        label.setTextSize(30);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setLetterSpacing(0.55f);
        label.setTextAlign(Paint.Align.CENTER);
        c.drawText("MAGIC BOX", w / 2f, 112, label);

        String title = phrase == null ? "" : phrase.trim().toUpperCase(Locale.ROOT);
        if (title.isEmpty()) title = "SIGIL";
        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(0xFFEDE3D2);
        tp.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setLetterSpacing(0.05f);
        fit(tp, title, w - 200, 68);
        c.drawText(title, w / 2f, 210, tp);

        float side = 980;
        RectF area = new RectF((w - side) / 2f, 290, (w + side) / 2f, 290 + side);
        SigilView.drawBox(c, area, size, labels, cellOf, sequence, numberBox, lines,
                2.4f, -1, 0, 0, false);

        StringBuilder sb = new StringBuilder();
        int shown = Math.min(sequence.length, 48);
        for (int i = 0; i < shown; i++) {
            if (i > 0) sb.append(" · ");
            sb.append(sequence[i]);
        }
        if (sequence.length > shown) sb.append(" …");

        Paint dp = new Paint(Paint.ANTI_ALIAS_FLAG);
        dp.setColor(0xCCD9B463);
        dp.setTypeface(Typeface.MONOSPACE);
        dp.setTextAlign(Paint.Align.CENTER);
        dp.setLetterSpacing(0.08f);
        fit(dp, sb.toString(), w - 200, 56);
        c.drawText(sb.toString(), w / 2f, 1380, dp);

        Paint foot = new Paint(Paint.ANTI_ALIAS_FLAG);
        foot.setColor(0x669B8DA6);
        foot.setTextSize(26);
        foot.setTypeface(Typeface.DEFAULT_BOLD);
        foot.setTextAlign(Paint.Align.CENTER);
        foot.setLetterSpacing(0.32f);
        c.drawText("SIGIL CREATOR", w / 2f, 1500, foot);

        return bmp;
    }

    private static void fit(Paint p, String s, float maxWidth, float start) {
        p.setTextSize(start);
        while (p.measureText(s) > maxWidth && p.getTextSize() > 18) {
            p.setTextSize(p.getTextSize() - 2);
        }
    }
}
