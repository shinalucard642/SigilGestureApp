package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/** A row of black candles on a stone shelf, flames guttering. */
class CandleView extends View {

    private static final float[] SPOT = {0.13f, 0.31f, 0.5f, 0.69f, 0.87f};
    private static final float[] HEIGHT = {0.60f, 0.78f, 0.52f, 0.72f, 0.58f};
    private static final float[] WIDTH = {13f, 15f, 11f, 14f, 12f};
    private static final float[] PHASE = {0.0f, 1.7f, 3.1f, 4.6f, 2.4f};

    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gloss = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flame = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path flamePath = new Path();
    private final RectF tmp = new RectF();
    private final float d;
    private long start = 0;

    CandleView(Context c) {
        super(c);
        d = c.getResources().getDisplayMetrics().density;
        body.setStyle(Paint.Style.FILL);
        gloss.setStyle(Paint.Style.FILL);
        flame.setStyle(Paint.Style.FILL);
        wick.setStyle(Paint.Style.STROKE);
        wick.setStrokeWidth(dp(2));
        wick.setColor(0xFF241A14);
        wick.setStrokeCap(Paint.Cap.ROUND);
        glow.setStyle(Paint.Style.FILL);
    }

    private float dp(float v) {
        return v * d;
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        if (start == 0) start = System.currentTimeMillis();
        float t = (System.currentTimeMillis() - start) / 1000f;

        float shelfY = h - dp(7);

        // shelf: a dark ledge with an ember line
        body.setShader(new LinearGradient(0, shelfY, 0, h,
                new int[]{0xFF1A1218, 0xFF080509}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, shelfY, w, h, body);
        body.setShader(null);
        body.setColor(0x33D9B463);
        c.drawRect(0, shelfY, w, shelfY + dp(0.8f), body);

        for (int i = 0; i < SPOT.length; i++) {
            drawCandle(c, w * SPOT[i], shelfY, h * HEIGHT[i], dp(WIDTH[i]), t + PHASE[i]);
        }

        // redraw the shelf lip over the candle feet
        body.setColor(0xFF120C12);
        c.drawRect(0, shelfY - dp(1), w, shelfY + dp(1.2f), body);

        if (isShown()) postInvalidateDelayed(70);
    }

    private void drawCandle(Canvas c, float x, float shelfY, float height, float cw, float t) {
        float top = shelfY - height;
        float puddle = cw * 0.85f;

        // wax pool at the foot
        tmp.set(x - puddle, shelfY - dp(2.5f), x + puddle, shelfY + dp(2.5f));
        body.setColor(0xFF0C0A0E);
        c.drawOval(tmp, body);

        // body
        tmp.set(x - cw / 2f, top, x + cw / 2f, shelfY);
        body.setShader(new LinearGradient(x - cw / 2f, 0, x + cw / 2f, 0,
                new int[]{0xFF07050A, 0xFF17141C, 0xFF07050A}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(tmp, dp(3), dp(3), body);
        body.setShader(null);

        // a wax highlight down the near side
        gloss.setShader(new LinearGradient(0, top, 0, shelfY,
                new int[]{0x1FFFFFFF, 0x0AFFFFFF, 0x00FFFFFF}, null, Shader.TileMode.CLAMP));
        tmp.set(x - cw * 0.3f, top + dp(2), x - cw * 0.06f, shelfY - dp(3));
        c.drawRoundRect(tmp, dp(2), dp(2), gloss);
        gloss.setShader(null);

        // drips down the sides
        body.setColor(0xFF131018);
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? -1 : 1;
            float dx = x + side * cw * 0.34f;
            float len = height * (k == 0 ? 0.24f : 0.16f);
            tmp.set(dx - dp(1.6f), top, dx + dp(1.6f), top + len);
            c.drawRoundRect(tmp, dp(1.6f), dp(1.6f), body);
            c.drawCircle(dx, top + len, dp(1.7f), body);
        }

        // molten top
        tmp.set(x - cw * 0.44f, top - dp(2), x + cw * 0.44f, top + dp(2.6f));
        body.setColor(0xFF221A22);
        c.drawOval(tmp, body);

        // wick
        float wickTop = top - dp(7);
        c.drawLine(x, top - dp(1), x, wickTop, wick);

        // flame, swaying
        float sway = (float) Math.sin(t * 1.9f) * dp(1.1f);
        float heightScale = 1f + (float) Math.sin(t * 2.3f) * 0.10f
                + (float) Math.sin(t * 5.7f) * 0.05f;
        float fh = dp(19) * heightScale;
        float fw = dp(6.2f) * (1f + (float) Math.sin(t * 3.1f) * 0.06f);
        float bx = x + sway;
        float by = wickTop;

        glow.setShader(new RadialGradient(bx, by - fh * 0.35f, dp(30),
                new int[]{0x44FF9A3C, 0x18FF7A1F, 0x00FF7A1F}, null, Shader.TileMode.CLAMP));
        c.drawCircle(bx, by - fh * 0.35f, dp(30), glow);
        glow.setShader(null);

        flamePath.reset();
        flamePath.moveTo(bx, by - fh);
        flamePath.cubicTo(bx + fw, by - fh * 0.55f, bx + fw * 0.85f, by, bx, by + fh * 0.08f);
        flamePath.cubicTo(bx - fw * 0.85f, by, bx - fw, by - fh * 0.55f, bx, by - fh);
        flame.setShader(new LinearGradient(bx, by - fh, bx, by,
                new int[]{0xFFFFE7A8, 0xFFFFB347, 0xFFE2661F}, null, Shader.TileMode.CLAMP));
        c.drawPath(flamePath, flame);
        flame.setShader(null);

        // white-hot heart
        flame.setColor(0xE6FFF6D8);
        tmp.set(bx - fw * 0.22f, by - fh * 0.42f, bx + fw * 0.22f, by - fh * 0.02f);
        c.drawOval(tmp, flame);
    }
}
