package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** A blank sheet you draw one stroke on. */
class SigilDrawView extends View {

    interface Listener {
        void onSigilDrawn(float[] pts);
    }

    private final List<Float> pts = new ArrayList<>();
    private final Paint ink = new Paint();
    private final Paint grid = new Paint();
    private final Path path = new Path();
    private final Paint ghostPaint = new Paint();
    private float[] ghost;
    private final float density;
    private Listener listener;
    private boolean gridOn = true;

    SigilDrawView(Context c) {
        super(c);
        density = getResources().getDisplayMetrics().density;
        ink.setColor(0xFF111111);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(dp(5));
        ink.setAntiAlias(true);
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeJoin(Paint.Join.ROUND);
        grid.setColor(0x18000000);
        grid.setStrokeWidth(1f);
        ghostPaint.setStyle(Paint.Style.STROKE);
        ghostPaint.setStrokeWidth(dp(2.5f));
        ghostPaint.setColor(0xFFB0B0B0);
        ghostPaint.setAntiAlias(true);
        ghostPaint.setStrokeCap(Paint.Cap.ROUND);
        ghostPaint.setStrokeJoin(Paint.Join.ROUND);
    }

    private float dp(float v) {
        return v * density;
    }

    void setListener(Listener l) {
        listener = l;
    }

    void setInkColor(int color) {
        ink.setColor(color);
        invalidate();
    }

    void setGridVisible(boolean on) {
        gridOn = on;
        invalidate();
    }

    void setGridColor(int color) {
        grid.setColor(color);
        invalidate();
    }

    void enableShadow() {
        ink.setShadowLayer(dp(3), 0, 0, 0x66000000);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }

    /** Shows an existing sigil faintly behind the stroke, to redraw the same shape. */
    void setGhost(float[] norm) {
        ghost = norm;
        invalidate();
    }

    boolean hasDrawing() {
        return pts.size() >= 6;
    }

    void clear() {
        pts.clear();
        path.reset();
        invalidate();
    }

    float[] points() {
        float[] out = new float[pts.size()];
        for (int i = 0; i < out.length; i++) out[i] = pts.get(i);
        return out;
    }

    @Override
    protected void onDraw(Canvas c) {
        if (gridOn) {
            int step = (int) dp(32);
            for (int x = step; x < getWidth(); x += step) c.drawLine(x, 0, x, getHeight(), grid);
            for (int y = step; y < getHeight(); y += step) c.drawLine(0, y, getWidth(), y, grid);
        }
        if (ghost != null && ghost.length >= 6) {
            float size = Math.min(getWidth(), getHeight()) * 0.62f;
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            Path g = new Path();
            for (int i = 0; i < ghost.length; i += 2) {
                float x = cx + ghost[i] * size;
                float y = cy + ghost[i + 1] * size;
                if (i == 0) g.moveTo(x, y);
                else g.lineTo(x, y);
            }
            c.drawPath(g, ghostPaint);
        }
        if (!path.isEmpty()) c.drawPath(path, ink);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                // keep the page still: the stroke owns the finger until it lifts
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                pts.clear();
                path.reset();
                path.moveTo(x, y);
                pts.add(x);
                pts.add(y);
                break;
            case MotionEvent.ACTION_MOVE:
                path.lineTo(x, y);
                pts.add(x);
                pts.add(y);
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                path.lineTo(x, y);
                pts.add(x);
                pts.add(y);
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                if (listener != null && pts.size() >= 6) listener.onSigilDrawn(points());
                break;
            default:
                break;
        }
        invalidate();
        return true;
    }

    /** Not used by the drawing itself; helps callers lay out a rounded sheet. */
    static RectF insetRect(int w, int h, float d) {
        return new RectF(d, d, w - d, h - d);
    }
}
