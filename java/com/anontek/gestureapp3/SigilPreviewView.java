package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** A small thumbnail of a saved sigil. */
class SigilPreviewView extends View {

    private final Paint paint = new Paint();
    private float[] norm;

    SigilPreviewView(Context c) {
        super(c);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f * getResources().getDisplayMetrics().density);
        paint.setColor(0xFF111111);
        paint.setAntiAlias(true);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    void setSigil(float[] norm, int color) {
        this.norm = norm;
        paint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (norm == null || norm.length < 6) return;
        float w = getWidth(), h = getHeight();
        float size = Math.min(w, h) * 0.74f;
        float cx = w / 2f, cy = h / 2f;

        Path p = new Path();
        for (int i = 0; i < norm.length; i += 2) {
            float x = cx + norm[i] * size;
            float y = cy + norm[i + 1] * size;
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        c.drawPath(p, paint);
    }
}
