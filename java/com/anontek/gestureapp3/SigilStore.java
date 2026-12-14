package com.anontek.gestureapp3;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Saved sigil -> app mappings, kept in SharedPreferences. */
final class SigilStore {

    static final class Entry {
        final String pkg;
        final String label;
        final float[] norm;

        Entry(String pkg, String label, float[] norm) {
            this.pkg = pkg;
            this.label = label;
            this.norm = norm;
        }
    }

    private static final String PREFS = "sigils";
    private static final String SEP = "\u0001";

    private final SharedPreferences sp;

    SigilStore(Context c) {
        sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    List<Entry> all() {
        List<Entry> out = new ArrayList<>();
        for (Map.Entry<String, ?> e : sp.getAll().entrySet()) {
            String v = e.getValue() instanceof String ? (String) e.getValue() : null;
            if (v == null) continue;
            int sep = v.indexOf(SEP);
            if (sep < 0) continue;
            String label = v.substring(0, sep);
            float[] norm = parse(v.substring(sep + 1));
            if (norm == null) continue;
            out.add(new Entry(e.getKey(), label, norm));
        }
        out.sort((a, b) -> a.label.compareToIgnoreCase(b.label));
        return out;
    }

    Entry get(String pkg) {
        String v = sp.getString(pkg, null);
        if (v == null) return null;
        int sep = v.indexOf(SEP);
        if (sep < 0) return null;
        float[] norm = parse(v.substring(sep + 1));
        return norm == null ? null : new Entry(pkg, v.substring(0, sep), norm);
    }

    void put(String pkg, String label, float[] norm) {
        StringBuilder sb = new StringBuilder();
        sb.append(label).append(SEP);
        for (int i = 0; i < norm.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(String.format(java.util.Locale.US, "%.3f", norm[i]));
        }
        sp.edit().putString(pkg, sb.toString()).apply();
    }

    void remove(String pkg) {
        sp.edit().remove(pkg).apply();
    }

    void clear() {
        sp.edit().clear().apply();
    }

    private static float[] parse(String s) {
        if (s.isEmpty()) return null;
        String[] parts = s.split(",");
        if (parts.length != Sigil.N * 2) return null;
        float[] out = new float[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) out[i] = Float.parseFloat(parts[i]);
        } catch (NumberFormatException ex) {
            return null;
        }
        return out;
    }
}
