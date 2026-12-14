package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/** The dark temple wall: soot, a faint seal, and candlelight rising from below. */
class AltarBackdrop extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path seal = new Path();

    AltarBackdrop(Context c) {
        super(c);
        paint.setStyle(Paint.Style.FILL);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(Altar.px(c, 1.2f));
        line.setColor(0x16D9B463);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        paint.setShader(new LinearGradient(0, 0, 0, h,
                new int[]{0xFF08050C, 0xFF140A13, 0xFF0A060B}, new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, paint);

        // ember hearth glow, low and centred
        paint.setShader(new RadialGradient(w * 0.5f, h * 0.94f, h * 0.55f,
                new int[]{0x2EB8451A, 0x0FB8451A, 0x00B8451A}, new float[]{0f, 0.45f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, paint);

        // the seal, faint, above the fold
        float cx = w / 2f, cy = h * 0.2f, r = Math.min(w, h) * 0.30f;
        c.drawCircle(cx, cy, r, line);
        c.drawCircle(cx, cy, r * 0.86f, line);
        seal.reset();
        for (int i = 0; i < 5; i++) {
            double a = -Math.PI / 2 + i * 2 * Math.PI / 5;
            double b = -Math.PI / 2 + ((i * 2) % 5) * 2 * Math.PI / 5;
            float x1 = cx + (float) (Math.cos(a) * r * 0.86f);
            float y1 = cy + (float) (Math.sin(a) * r * 0.86f);
            float x2 = cx + (float) (Math.cos(b) * r * 0.86f);
            float y2 = cy + (float) (Math.sin(b) * r * 0.86f);
            if (i == 0) seal.moveTo(x1, y1);
            seal.lineTo(x2, y2);
        }
        c.drawPath(seal, line);

        // soot in the corners
        paint.setShader(new RadialGradient(w * 0.5f, h * 0.42f, h * 0.62f,
                new int[]{0x00000000, 0x00000000, 0x99000000}, new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, paint);
        paint.setShader(null);
    }
}
