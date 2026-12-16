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

    // A motley row: different widths, heights, lean and wax character.
    private static final float[] SPOT =   {0.08f, 0.20f, 0.34f, 0.48f, 0.60f, 0.72f, 0.84f, 0.94f};
    private static final float[] HEIGHT = {0.62f, 0.86f, 0.44f, 0.74f, 0.56f, 0.92f, 0.38f, 0.66f};
    private static final float[] WIDTH =  {18f,   24f,   28f,   14f,   22f,   16f,   26f,   12f};
    private static final float[] PHASE =  {0.0f,  1.7f,  3.1f,  4.6f,  2.4f,  5.3f,  0.9f,  3.8f};
    private static final float[] LEAN =   {-1.2f, 0.8f, -0.4f,  1.6f, -0.9f, 0.3f,  1.1f, -1.5f};
    private static final float[] STUMP =  {0.0f,  0.0f,  0.10f, 0.0f,  0.04f, 0.0f,  0.14f, 0.0f};

    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gloss = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint flame = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint soot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path flamePath = new Path();
    private final Path bodyPath = new Path();
    private final RectF tmp = new RectF();
    private final float d;
    private long start = 0;

    CandleView(Context c) {
        super(c);
        d = c.getResources().getDisplayMetrics().density;
        body.setStyle(Paint.Style.FILL);
        gloss.setStyle(Paint.Style.FILL);
        flame.setStyle(Paint.Style.FILL);
        soot.setStyle(Paint.Style.FILL);
        wick.setStyle(Paint.Style.STROKE);
        wick.setStrokeWidth(dp(1.6f));
        wick.setColor(0xFF2A1E16);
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

        float shelfY = h - dp(8);

        // shelf: a dark ledge with an ember line
        body.setShader(new LinearGradient(0, shelfY, 0, h,
                new int[]{0xFF1A1218, 0xFF080509}, null, Shader.TileMode.CLAMP));
        c.drawRect(0, shelfY, w, h, body);
        body.setShader(null);
        body.setColor(0x33D9B463);
        c.drawRect(0, shelfY, w, shelfY + dp(0.8f), body);

        for (int i = 0; i < SPOT.length; i++) {
            drawCandle(c, w * SPOT[i], shelfY, h * HEIGHT[i], dp(WIDTH[i]),
                    t + PHASE[i], dp(LEAN[i]), STUMP[i], i);
        }

        // redraw the shelf lip over the candle feet
        body.setColor(0xFF120C12);
        c.drawRect(0, shelfY - dp(1), w, shelfY + dp(1.4f), body);

        if (isShown()) postInvalidateDelayed(70);
    }

    private void drawCandle(Canvas c, float x, float shelfY, float height, float cw,
            float t, float lean, float stump, int idx) {
        float top = shelfY - height;
        float topInset = cw * stump; // melted/uneven top
        float puddle = cw * (0.95f + (idx % 3) * 0.12f);

        // wax pool at the foot, irregular by index
        tmp.set(x - puddle, shelfY - dp(3.2f), x + puddle * 0.9f, shelfY + dp(3.2f));
        body.setShader(new LinearGradient(x, shelfY - dp(3), x, shelfY + dp(3),
                new int[]{0xFF17121A, 0xFF09070B}, null, Shader.TileMode.CLAMP));
        c.drawOval(tmp, body);
        body.setShader(null);

        // body: slightly tapered pillar, not a perfect rounded rect
        float half = cw / 2f;
        float topHalf = half * (0.88f - stump * 0.3f);
        float topY = top + topInset;
        bodyPath.reset();
        bodyPath.moveTo(x - half, shelfY);
        bodyPath.lineTo(x - half * 0.96f, topY + dp(4));
        bodyPath.quadTo(x - topHalf, topY + dp(1.5f), x - topHalf * 0.85f, topY);
        bodyPath.lineTo(x + topHalf * 0.85f, topY);
        bodyPath.quadTo(x + topHalf, topY + dp(1.5f), x + half * 0.96f, topY + dp(4));
        bodyPath.lineTo(x + half, shelfY);
        bodyPath.close();
        body.setShader(new LinearGradient(x - half, 0, x + half, 0,
                new int[]{0xFF050307, 0xFF1A171F, 0xFF2A252C, 0xFF141118, 0xFF050307},
                new float[]{0f, 0.28f, 0.48f, 0.72f, 1f}, Shader.TileMode.CLAMP));
        c.drawPath(bodyPath, body);
        body.setShader(null);

        // a dull wax highlight down the near side
        gloss.setShader(new LinearGradient(0, topY, 0, shelfY,
                new int[]{0x18E8DCD0, 0x0CE8DCD0, 0x00E8DCD0}, null, Shader.TileMode.CLAMP));
        tmp.set(x - half * 0.45f, topY + dp(4), x - half * 0.08f, shelfY - dp(4));
        c.drawRoundRect(tmp, dp(3), dp(3), gloss);
        gloss.setShader(null);

        // drips down the sides, varied
        body.setColor(0xFF141018);
        int drips = 2 + (idx % 2);
        for (int k = 0; k < drips; k++) {
            float side = (k % 2 == 0) ? -1 : 1;
            float dx = x + side * half * (0.58f - k * 0.08f);
            float len = height * (0.10f + ((idx + k * 3) % 5) * 0.045f);
            float ww = dp(1.8f + (k == 0 ? 1.2f : 0f));
            tmp.set(dx - ww, topY + dp(1), dx + ww, topY + len);
            c.drawRoundRect(tmp, ww, ww, body);
            c.drawCircle(dx, topY + len, ww * 1.05f, body);
        }

        // molten top rim
        tmp.set(x - topHalf * 0.92f, topY - dp(2.6f), x + topHalf * 0.92f, topY + dp(3.2f));
        body.setShader(new LinearGradient(x, topY - dp(2), x, topY + dp(3),
                new int[]{0xFF2E2430, 0xFF161118}, null, Shader.TileMode.CLAMP));
        c.drawOval(tmp, body);
        body.setShader(null);
        // inner melt pool
        tmp.set(x - topHalf * 0.45f, topY - dp(1.2f), x + topHalf * 0.45f, topY + dp(1.8f));
        body.setColor(0xFF2A1E24);
        c.drawOval(tmp, body);

        // wick
        float wickTop = topY - dp(6.5f);
        wick.setStrokeWidth(dp(cw > dp(20) ? 2.2f : 1.5f));
        c.drawLine(x + lean * 0.15f, topY - dp(0.5f), x + lean * 0.25f, wickTop, wick);

        // flame, swaying
        float sway = (float) Math.sin(t * 1.8f + idx * 0.4f) * dp(1.4f)
                + (float) Math.sin(t * 4.9f + idx) * dp(0.35f);
        float heightScale = 1f + (float) Math.sin(t * 2.2f + idx * 0.7f) * 0.12f
                + (float) Math.sin(t * 5.9f + idx) * 0.06f;
        float fh = dp(16f + (cw / d) * 0.35f) * heightScale;
        float fw = dp(4.8f + (cw / d) * 0.12f) * (1f + (float) Math.sin(t * 3.2f + idx) * 0.07f);
        float bx = x + lean * 0.25f + sway;
        float by = wickTop;

        // glow
        glow.setShader(new RadialGradient(bx, by - fh * 0.35f, dp(24f + cw / d * 0.4f),
                new int[]{0x40FF9A3C, 0x16FF7A1F, 0x00FF7A1F}, null, Shader.TileMode.CLAMP));
        c.drawCircle(bx, by - fh * 0.35f, dp(24f + cw / d * 0.4f), glow);
        glow.setShader(null);

        // outer flame
        flamePath.reset();
        flamePath.moveTo(bx, by - fh);
        flamePath.cubicTo(bx + fw * 1.05f, by - fh * 0.62f, bx + fw * 0.95f, by - fh * 0.08f, bx, by + fh * 0.10f);
        flamePath.cubicTo(bx - fw * 0.95f, by - fh * 0.08f, bx - fw * 1.05f, by - fh * 0.62f, bx, by - fh);
        flame.setShader(new LinearGradient(bx, by - fh, bx, by + fh * 0.1f,
                new int[]{0xFFF6D27A, 0xFFFFB24A, 0xFFEA6A24, 0xCCB83A10}, null, Shader.TileMode.CLAMP));
        c.drawPath(flamePath, flame);
        flame.setShader(null);

        // inner flame
        flamePath.reset();
        flamePath.moveTo(bx, by - fh * 0.62f);
        flamePath.cubicTo(bx + fw * 0.55f, by - fh * 0.40f, bx + fw * 0.48f, by - fh * 0.06f, bx, by + fh * 0.02f);
        flamePath.cubicTo(bx - fw * 0.48f, by - fh * 0.06f, bx - fw * 0.55f, by - fh * 0.40f, bx, by - fh * 0.62f);
        flame.setShader(new LinearGradient(bx, by - fh * 0.62f, bx, by,
                new int[]{0xFFFFF6C8, 0xFFFFD57A, 0x00FFB050}, null, Shader.TileMode.CLAMP));
        c.drawPath(flamePath, flame);
        flame.setShader(null);

        // white-hot heart
        flame.setColor(0xD8FFF8E6);
        tmp.set(bx - fw * 0.20f, by - fh * 0.36f, bx + fw * 0.20f, by - fh * 0.04f);
        c.drawOval(tmp, flame);

        // tiny soot tip
        soot.setColor(0x55302018);
        c.drawCircle(bx + sway * 0.15f, by - fh - dp(1.2f), dp(1.1f), soot);
    }
}
