package com.anontek.gestureapp3;

/** Sigil maths: turn a drawn stroke into a comparable, position/size independent shape. */
final class Sigil {

    static final int N = 32;
    /** Two sigils count as the same below this average distance (normalized units). */
    static final float MATCH_THRESHOLD = 0.13f;

    private Sigil() {
    }

    /** Resamples the stroke to N points, centres it and scales it to fit a unit box. */
    static float[] normalize(float[] src) {
        if (src == null) return null;
        int n = src.length / 2;
        if (n < 3) return null;

        float total = 0f;
        for (int i = 1; i < n; i++) {
            total += (float) Math.hypot(src[i * 2] - src[i * 2 - 2], src[i * 2 + 1] - src[i * 2 - 1]);
        }
        if (total < 8f) return null;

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
        if (scale < 1f) return null;
        float cx = (minX + maxX) / 2f, cy = (minY + maxY) / 2f;
        for (int i = 0; i < N * 2; i += 2) {
            out[i] = (out[i] - cx) / scale;
            out[i + 1] = (out[i + 1] - cy) / scale;
        }
        return out;
    }

    /** Average point distance, the better of drawing it forwards and backwards. */
    static float distance(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) return Float.MAX_VALUE;
        float fwd = 0f, rev = 0f;
        for (int i = 0; i < N; i++) {
            fwd += (float) Math.hypot(a[i * 2] - b[i * 2], a[i * 2 + 1] - b[i * 2 + 1]);
            int k = N - 1 - i;
            rev += (float) Math.hypot(a[i * 2] - b[k * 2], a[i * 2 + 1] - b[k * 2 + 1]);
        }
        return Math.min(fwd, rev) / N;
    }
}
