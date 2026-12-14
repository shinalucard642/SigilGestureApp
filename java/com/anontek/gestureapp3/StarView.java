package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Crowley-style unicursal hexagram: one continuous line, six points. */
class StarView extends View {

    private final Paint paint = new Paint();
    private final Paint dot = new Paint();

    StarView(Context c) {
        super(c);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.4f * getResources().getDisplayMetrics().density);
        paint.setColor(0xFFE8C56A);
        paint.setAntiAlias(true);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        dot.setStyle(Paint.Style.FILL);
        dot.setColor(0xFFE8C56A);
        dot.setAntiAlias(true);
    }

    void setColor(int color) {
        paint.setColor(color);
        dot.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) * 0.36f;
        float d = getResources().getDisplayMetrics().density;

        // Six points around a circle, starting at the top, clockwise.
        // 0 top, 1 upper-right, 2 lower-right, 3 bottom, 4 lower-left, 5 upper-left
        float[] vx = new float[6], vy = new float[6];
        for (int i = 0; i < 6; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 3;
            vx[i] = cx + (float) (Math.cos(a) * r);
            vy[i] = cy + (float) (Math.sin(a) * r);
        }

        // Unicursal hexagram (one stroke): top -> lower-right -> upper-left -> bottom -> upper-right -> lower-left -> top
        int[] order = {0, 2, 5, 3, 1, 4, 0};
        Path p = new Path();
        p.moveTo(vx[order[0]], vy[order[0]]);
        for (int i = 1; i < order.length; i++) {
            p.lineTo(vx[order[i]], vy[order[i]]);
        }
        c.drawPath(p, paint);

        for (int i = 0; i < 6; i++) {
            c.drawCircle(vx[i], vy[i], 1.5f * d, dot);
        }
    }
}
