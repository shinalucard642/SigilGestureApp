package com.anontek.gestureapp3;

/**
 * Turns the sigil drawn in the box into the same normalized 32-point path the
 * gesture app stores for hand-drawn sigils, so a box sigil can be recognised there.
 */
final class GesturePath {

    /** Same point count the gesture app resamples every stroke to. */
    static final int N = 32;

    private GesturePath() {
    }

    /**
     * The line through the box as a normalized path: centred on 0,0 and scaled so the
     * longer side spans 1. Returns null when the line has no length (all numbers in the
     * same cell).
     */
    static float[] fromBox(int size, int[] labels, int[] cellOf, int[] sequence,
                           boolean numberBox) {
        if (size < 1 || labels == null || cellOf == null || sequence == null) return null;
        int n = numberBox ? sequence.length : Math.min(labels.length, cellOf.length);
        if (n < 2) return null;

        float[] raw = new float[n * 2];
        int count = 0;
        for (int k = 0; k < n; k++) {
            int idx = numberBox ? sequence[k] - 1 : k;
            if (idx < 0 || idx >= cellOf.length) continue;
            int cell = cellOf[idx];
            if (cell < 0) continue;
            float x = cell % size + 0.5f;
            float y = cell / size + 0.5f;
            if (count > 0 && raw[count * 2 - 2] == x && raw[count * 2 - 1] == y) continue;
            raw[count * 2] = x;
            raw[count * 2 + 1] = y;
            count++;
        }
        if (count < 2) return null;
        return normalize(raw, count);
    }

    /** Resamples to N points along the stroke, then centres and scales it to a unit box. */
    static float[] normalize(float[] src, int n) {
        if (src == null || n < 2) return null;

        float total = 0f;
        for (int i = 1; i < n; i++) {
            total += (float) Math.hypot(src[i * 2] - src[i * 2 - 2], src[i * 2 + 1] - src[i * 2 - 1]);
        }
        if (total <= 0.0001f) return null;

        float step = total / (N - 1);
        float[] out = new float[N * 2];
        out[0] = src[0];
        out[1] = src[1];

        int j = 1;
        float acc = 0f;
        for (int i = 1; i < n && j < N; i++) {
            float ax = src[i * 2 - 2], ay = src[i * 2 - 1];
            float bx = src[i * 2], by = src[i * 2 + 1];
            float d = (float) Math.hypot(bx - ax, by - ay);
            if (d <= 0f) continue;
            while (j < N && acc + d >= step * j) {
                float t = (step * j - acc) / d;
                out[j * 2] = ax + (bx - ax) * t;
                out[j * 2 + 1] = ay + (by - ay) * t;
                j++;
            }
            acc += d;
        }
        while (j < N) {
            out[j * 2] = src[n * 2 - 2];
            out[j * 2 + 1] = src[n * 2 - 1];
            j++;
        }

        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < N; i++) {
            float x = out[i * 2], y = out[i * 2 + 1];
            if (x < minX) minX = x;
            if (x > maxX) maxX = x;
            if (y < minY) minY = y;
            if (y > maxY) maxY = y;
        }
        float w = maxX - minX, h = maxY - minY;
        float scale = Math.max(w, h);
        if (scale <= 0.0001f) return null;
        float cx = (minX + maxX) / 2f, cy = (minY + maxY) / 2f;
        for (int i = 0; i < N * 2; i += 2) {
            out[i] = (out[i] - cx) / scale;
            out[i + 1] = (out[i + 1] - cy) / scale;
        }
        return out;
    }
}
