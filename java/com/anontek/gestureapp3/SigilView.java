package com.anontek.gestureapp3;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The magic box: a grid of numbers that can be dragged from cell to cell.
 * In "1-9" mode the box holds all nine numbers and the line traces the word's
 * numbers through them; in "digits" mode it holds only the word's own numbers.
 */
public class SigilView extends View {

    private final float density;
    private final Random random = new Random();

    private int size = 3;
    private boolean numberBox = true;
    private int[] sequence = new int[0]; // the word's numbers, in order (the line)
    private int[] labels = {1, 2, 3, 4, 5, 6, 7, 8, 9}; // numbers drawn in the box
    private int[] cellOf = new int[9]; // cell for each label
    private boolean lines = true;

    private int dragItem = -1;
    private float dragX, dragY;

    public SigilView(Context c) {
        this(c, null);
    }

    public SigilView(Context c, AttributeSet a) {
        super(c, a);
        density = c.getResources().getDisplayMetrics().density;
        setClickable(true);
        randomize();
    }

    /** Sets everything at once. randomize=false keeps the current arrangement where it still fits. */
    public void configure(int[] wordDigits, int gridSize, boolean numberBoxMode, boolean randomize) {
        sequence = wordDigits == null ? new int[0] : wordDigits.clone();
        numberBox = numberBoxMode;
        size = Math.max(1, gridSize);
        labels = numberBox ? new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9} : sequence.clone();
        if (randomize || cellOf.length != labels.length) {
            randomize();
        } else {
            describe();
            invalidate();
        }
    }

    /** Updates the word (the line) without moving the numbers already in the box. */
    public void setSequence(int[] wordDigits) {
        sequence = wordDigits == null ? new int[0] : wordDigits.clone();
        if (!numberBox) {
            labels = sequence.clone();
            randomize();
        } else {
            describe();
            invalidate();
        }
    }

    public int[] cellSnapshot() {
        return cellOf.clone();
    }

    public int[] labelSnapshot() {
        return labels.clone();
    }

    public boolean numberBoxMode() {
        return numberBox;
    }

    public boolean linesOn() {
        return lines;
    }

    public boolean toggleLines() {
        lines = !lines;
        invalidate();
        return lines;
    }

    public void shuffle() {
        randomize();
    }

    private void randomize() {
        int n = labels.length;
        int cells = size * size;
        cellOf = new int[n];
        List<Integer> slots = new ArrayList<>(cells);
        for (int i = 0; i < cells; i++) slots.add(i);
        Collections.shuffle(slots, random);
        for (int i = 0; i < n && i < cells; i++) cellOf[i] = slots.get(i);
        dragItem = -1;
        describe();
        invalidate();
    }

    /** Screen-reader description of the box: what number sits where, and the line. */
    private void describe() {
        StringBuilder sb = new StringBuilder();
        sb.append(size).append(" by ").append(size).append(" box, ");
        if (numberBox) {
            sb.append("numbers 1 to 9: ");
            for (int i = 0; i < labels.length && i < 12; i++) {
                int cell = cellOf[i];
                if (i > 0) sb.append(", ");
                sb.append(labels[i]).append(" at row ").append(cell / size + 1)
                        .append(" column ").append(cell % size + 1);
            }
            if (sequence.length > 1) {
                sb.append(", line ");
                int shown = Math.min(sequence.length, 24);
                for (int i = 0; i < shown; i++) {
                    if (i > 0) sb.append("-");
                    sb.append(sequence[i]);
                }
                if (sequence.length > shown) sb.append("-…");
            }
        } else if (labels.length == 0) {
            sb.append("empty");
        } else {
            sb.append(labels.length).append(labels.length == 1 ? " number: " : " numbers: ");
            for (int i = 0; i < labels.length && i < 24; i++) {
                int cell = cellOf[i];
                if (i > 0) sb.append(", ");
                sb.append(labels[i]).append(" at row ").append(cell / size + 1)
                        .append(" column ").append(cell % size + 1);
            }
            if (labels.length > 24) sb.append(", …");
        }
        setContentDescription(sb.toString());
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        if (w <= 0) w = dp(300);
        setMeasuredDimension(w, w);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        RectF area = new RectF(dp(1), dp(1), getWidth() - dp(1), getHeight() - dp(1));
        drawBox(canvas, area, size, labels, cellOf, sequence, numberBox, lines, density,
                dragItem, dragX, dragY, !numberBox && labels.length == 0);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        RectF area = new RectF(dp(1), dp(1), getWidth() - dp(1), getHeight() - dp(1));
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                // the box holds the finger, so the page never slides under the numbers
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                int cell = cellAt(x, y, area);
                int item = itemAt(cell);
                if (item >= 0) {
                    dragItem = item;
                    dragX = x;
                    dragY = y;
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (dragItem >= 0) {
                    dragX = clamp(x, area.left, area.right);
                    dragY = clamp(y, area.top, area.bottom);
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (dragItem >= 0) {
                    int target = cellAt(dragX, dragY, area);
                    if (target >= 0) {
                        int other = itemAt(target);
                        if (other >= 0 && other != dragItem) {
                            int tmp = cellOf[dragItem];
                            cellOf[dragItem] = cellOf[other];
                            cellOf[other] = tmp;
                        } else {
                            cellOf[dragItem] = target;
                        }
                    }
                    dragItem = -1;
                    describe();
                    invalidate();
                }
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                if (dragItem >= 0) {
                    dragItem = -1;
                    invalidate();
                }
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                return true;
            }
        }
        return super.onTouchEvent(e);
    }

    private int cellAt(float x, float y, RectF area) {
        if (x < area.left || x > area.right || y < area.top || y > area.bottom) return -1;
        float cw = area.width() / size;
        float ch = area.height() / size;
        int col = (int) ((x - area.left) / cw);
        int row = (int) ((y - area.top) / ch);
        col = Math.max(0, Math.min(size - 1, col));
        row = Math.max(0, Math.min(size - 1, row));
        return row * size + col;
    }

    private int itemAt(int cell) {
        if (cell < 0) return -1;
        for (int i = 0; i < cellOf.length; i++) {
            if (cellOf[i] == cell) return i;
        }
        return -1;
    }

    private static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private int dp(float v) {
        return Math.round(v * density);
    }

    /** Draws the box, the numbers and the connecting line into any area (screen or export). */
    static void drawBox(Canvas c, RectF a, int size, int[] labels, int[] cellOf, int[] sequence,
                        boolean numberBox, boolean lines, float density,
                        int dragItem, float dragX, float dragY, boolean hint) {
        float radius = 18 * density;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF0A060C);
        c.drawRoundRect(a, radius, radius, p);

        float cw = a.width() / size;
        float ch = a.height() / size;

        // small guide dots in every cell
        p.setColor(0x1FD9B463);
        for (int r = 0; r < size; r++) {
            for (int col = 0; col < size; col++) {
                c.drawCircle(a.left + (col + 0.5f) * cw, a.top + (r + 0.5f) * ch,
                        1.5f * density, p);
            }
        }

        // grid lines
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, density));
        p.setColor(0x1AD9B463);
        for (int i = 1; i < size; i++) {
            float x = a.left + i * cw;
            c.drawLine(x, a.top, x, a.bottom, p);
            float y = a.top + i * ch;
            c.drawLine(a.left, y, a.right, y, p);
        }

        // border
        p.setStrokeWidth(1.6f * density);
        p.setColor(0xB3D9B463);
        c.drawRoundRect(a, radius, radius, p);

        // which numbers the line visits (1-9 mode only)
        boolean[] used = new boolean[10];
        int usedCount = 0;
        if (numberBox) {
            for (int v : sequence) {
                if (v > 0 && v < 10 && !used[v]) {
                    used[v] = true;
                    usedCount++;
                }
            }
        }

        // connecting line through the numbers, in order
        int n = numberBox ? sequence.length : labels.length;
        if (lines && n > 1) {
            Path path = new Path();
            boolean first = true;
            for (int k = 0; k < n; k++) {
                int idx = numberBox ? sequence[k] - 1 : k;
                if (idx < 0 || idx >= labels.length || idx >= cellOf.length) continue;
                float cx;
                float cy;
                if (idx == dragItem) {
                    cx = dragX;
                    cy = dragY;
                } else {
                    int cell = cellOf[idx];
                    if (cell < 0) continue;
                    cx = a.left + (cell % size + 0.5f) * cw;
                    cy = a.top + (cell / size + 0.5f) * ch;
                }
                if (first) {
                    path.moveTo(cx, cy);
                    first = false;
                } else {
                    path.lineTo(cx, cy);
                }
            }
            Paint pl = new Paint(Paint.ANTI_ALIAS_FLAG);
            pl.setStyle(Paint.Style.STROKE);
            pl.setStrokeCap(Paint.Cap.ROUND);
            pl.setStrokeJoin(Paint.Join.ROUND);
            pl.setColor(0x4DA01518);
            pl.setStrokeWidth(9 * density);
            c.drawPath(path, pl);
            pl.setColor(0xFFE2662B);
            pl.setStrokeWidth(2.2f * density);
            c.drawPath(path, pl);
        }

        // numbers
        Paint pd = new Paint(Paint.ANTI_ALIAS_FLAG);
        pd.setTypeface(Typeface.create(Typeface.SERIF, Typeface.BOLD));
        pd.setTextAlign(Paint.Align.CENTER);
        pd.setTextSize(Math.min(cw, ch) * 0.5f);
        float lift = (pd.ascent() + pd.descent()) / 2f;

        if (dragItem >= 0 && dragItem < labels.length) {
            Paint ph = new Paint(Paint.ANTI_ALIAS_FLAG);
            ph.setColor(0x22D9B463);
            c.drawCircle(dragX, dragY, Math.min(cw, ch) * 0.42f, ph);
        }

        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < labels.length; i++) {
                boolean dragged = (i == dragItem);
                if ((pass == 0) == dragged) continue;
                float cx;
                float cy;
                if (dragged) {
                    cx = dragX;
                    cy = dragY;
                } else {
                    int cell = cellOf[i];
                    if (cell < 0) continue;
                    cx = a.left + (cell % size + 0.5f) * cw;
                    cy = a.top + (cell / size + 0.5f) * ch;
                }
                boolean lit = !numberBox || usedCount == 0
                        || (labels[i] >= 0 && labels[i] < 10 && used[labels[i]]);
                pd.setColor(dragged ? 0xFFFFF0BF : (lit ? 0xFFD9B463 : 0x4DD9B463));
                c.drawText(String.valueOf(labels[i]), cx, cy - lift, pd);
            }
        }

        if (hint) {
            Paint pt = new Paint(Paint.ANTI_ALIAS_FLAG);
            pt.setColor(0x669B8DA6);
            pt.setTextAlign(Paint.Align.CENTER);
            pt.setTextSize(13 * density);
            pt.setLetterSpacing(0.28f);
            pt.setTypeface(Typeface.DEFAULT_BOLD);
            float y = a.centerY() - (pt.ascent() + pt.descent()) / 2f;
            c.drawText("TYPE A WORD", a.centerX(), y, pt);
        }
    }
}
