package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** A pentacle ringed in gold, for the head of each screen. */
class SealView extends View {

    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    SealView(Context c) {
        super(c);
        ring.setStyle(Paint.Style.STROKE);
        ring.setColor(0x99D9B463);
        ring.setStrokeWidth(Altar.px(c, 1.1f));
        star.setStyle(Paint.Style.STROKE);
        star.setColor(0xCCD9B463);
        star.setStrokeWidth(Altar.px(c, 1.3f));
        star.setStrokeCap(Paint.Cap.ROUND);
        star.setStrokeJoin(Paint.Join.ROUND);
        dot.setStyle(Paint.Style.FILL);
        dot.setColor(Altar.GOLD);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) * 0.42f;
        c.drawCircle(cx, cy, r, ring);
        c.drawCircle(cx, cy, r * 0.94f, ring);

        path.reset();
        for (int i = 0; i <= 5; i++) {
            double a = -Math.PI / 2 + i * 4 * Math.PI / 5;
            float x = cx + (float) (Math.cos(a) * r * 0.8f);
            float y = cy + (float) (Math.sin(a) * r * 0.8f);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        c.drawPath(path, star);

        for (int i = 0; i < 5; i++) {
            double a = -Math.PI / 2 + i * 2 * Math.PI / 5;
            float x = cx + (float) (Math.cos(a) * r * 1.04f);
            float y = cy + (float) (Math.sin(a) * r * 1.04f);
            c.drawCircle(x, y, Altar.px(getContext(), 1.4f), dot);
        }
    }
}
