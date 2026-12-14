package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

/** A compass rose: each cardinal point opens one quarter of the work. */
class CompassView extends View {

    static final int NORTH = 0;
    static final int EAST = 1;
    static final int SOUTH = 2;
    static final int WEST = 3;

    interface Listener {
        void onDirection(int direction);
    }

    private static final String[] LETTER = {"N", "E", "S", "W"};
    private static final String[] OFFICE = {"THE BOX", "BIND", "SHELF", "SETTINGS"};

    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tick = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arm = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint armFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letter = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint office = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path p = new Path();
    private final float d;
    private Listener listener;
    private int pressed = -1;

    CompassView(Context c) {
        super(c);
        d = c.getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(dp(1.1f));
        ring.setColor(0x80D9B463);
        tick.setStyle(Paint.Style.STROKE);
        tick.setStrokeWidth(dp(1));
        tick.setColor(0x55D9B463);
        arm.setStyle(Paint.Style.STROKE);
        arm.setStrokeWidth(dp(1.3f));
        arm.setColor(0xCCD9B463);
        armFill.setStyle(Paint.Style.FILL);
        armFill.setColor(0xFF0C0810);
        letter.setStyle(Paint.Style.FILL);
        letter.setColor(Altar.GOLD);
        letter.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        letter.setTextAlign(Paint.Align.CENTER);
        office.setStyle(Paint.Style.FILL);
        office.setColor(0xFFE2662B);
        office.setTypeface(Typeface.DEFAULT_BOLD);
        office.setTextAlign(Paint.Align.CENTER);
        office.setLetterSpacing(0.24f);
        glow.setStyle(Paint.Style.FILL);
        glow.setColor(0x22E2662B);
    }

    void setListener(Listener l) {
        listener = l;
        setClickable(true);
    }

    private float dp(float v) {
        return v * d;
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        if (w <= 0) w = (int) dp(300);
        setMeasuredDimension(w, w);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) * 0.40f;

        // a pressed quarter glows ember
        if (pressed >= 0) {
            float a = -90 + pressed * 90;
            c.drawArc(cx - r, cy - r, cx + r, cy + r, a - 45, 90, true, glow);
        }

        c.drawCircle(cx, cy, r, ring);
        c.drawCircle(cx, cy, r * 0.92f, ring);
        c.drawCircle(cx, cy, r * 0.2f, ring);

        // ticks
        for (int i = 0; i < 72; i++) {
            double a = Math.toRadians(i * 5);
            float len = (i % 9 == 0) ? dp(9) : (i % 3 == 0 ? dp(5) : dp(2.5f));
            float x1 = cx + (float) (Math.cos(a) * r);
            float y1 = cy + (float) (Math.sin(a) * r);
            float x2 = cx + (float) (Math.cos(a) * (r - len));
            float y2 = cy + (float) (Math.sin(a) * (r - len));
            c.drawLine(x1, y1, x2, y2, tick);
        }

        // eight arms, the four cardinal ones long
        for (int i = 0; i < 8; i++) {
            double a = Math.toRadians(-90 + i * 45);
            float len = (i % 2 == 0) ? r * 0.82f : r * 0.46f;
            float half = (i % 2 == 0) ? dp(9) : dp(5.5f);
            float tx = cx + (float) (Math.cos(a) * len);
            float ty = cy + (float) (Math.sin(a) * len);
            double pa = a + Math.PI / 2;
            float sx = cx + (float) (Math.cos(pa) * half);
            float sy = cy + (float) (Math.sin(pa) * half);
            float ex = cx - (float) (Math.cos(pa) * half);
            float ey = cy - (float) (Math.sin(pa) * half);
            p.reset();
            p.moveTo(sx, sy);
            p.lineTo(tx, ty);
            p.lineTo(ex, ey);
            p.close();
            c.drawPath(p, armFill);
            c.drawPath(p, arm);
        }

        // the centre: a small pentagram
        p.reset();
        for (int i = 0; i <= 5; i++) {
            double a = Math.toRadians(-90 + i * 144);
            float x = cx + (float) (Math.cos(a) * r * 0.17f);
            float y = cy + (float) (Math.sin(a) * r * 0.17f);
            if (i == 0) p.moveTo(x, y);
            else p.lineTo(x, y);
        }
        c.drawPath(p, arm);

        // letters at the points
        letter.setTextSize(r * 0.16f);
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(-90 + i * 90);
            float x = cx + (float) (Math.cos(a) * r * 0.72f);
            float y = cy + (float) (Math.sin(a) * r * 0.72f);
            float lift = -(letter.ascent() + letter.descent()) / 2f;
            c.drawText(LETTER[i], x, y + lift, letter);
        }

        // the office name along each axis, turned with it
        office.setTextSize(r * 0.088f);
        for (int i = 0; i < 4; i++) {
            c.save();
            double a = -90 + i * 90;
            c.rotate((float) a, cx, cy);
            float ty = cy - r * 0.30f;
            float lift = -(office.ascent() + office.descent()) / 2f;
            c.drawText(OFFICE[i], cx, ty + lift, office);
            c.restore();
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) * 0.40f;
        float dx = e.getX() - cx, dy = e.getY() - cy;
        float dist = (float) Math.hypot(dx, dy);

        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (dist > r * 1.15f) return false;
                pressed = direction(dx, dy);
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                if (dist > r * 1.15f) {
                    pressed = -1;
                    invalidate();
                    return false;
                }
                int dir = direction(dx, dy);
                pressed = -1;
                invalidate();
                if (listener != null) listener.onDirection(dir);
                return true;
            case MotionEvent.ACTION_CANCEL:
                pressed = -1;
                invalidate();
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }

    private int direction(float dx, float dy) {
        double deg = Math.toDegrees(Math.atan2(dy, dx)); // 0 = east, 90 = south
        if (deg >= -45 && deg < 45) return EAST;
        if (deg >= 45 && deg < 135) return SOUTH;
        if (deg >= 135 || deg < -135) return WEST;
        return NORTH;
    }
}
