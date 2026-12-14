package com.anontek.gestureapp3;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** The box itself: a word is carved into numbers and drawn across a grid of nine. */
public class BoxActivity extends Activity {

    private EditText input;
    private TextView digitText;
    private TextView mapText;
    private TextView sizeLabel;
    private TextView linesBtn;
    private TextView boxBtn;
    private SigilView sigil;

    private int size = 3;
    private boolean numberBox = true;
    private int[] digits = new int[0];
    private String phrase = "";

    private Uri lastUri;
    private String lastKey = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Altar.INK);
        w.setNavigationBarColor(Altar.INK);

        FrameLayout frame = new FrameLayout(this);
        frame.addView(new AltarBackdrop(this), new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);
        sc.setClipToPadding(false);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(126));
        sc.addView(root, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        frame.addView(sc, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        CandleView candles = new CandleView(this);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(MATCH_PARENT, dp(104));
        clp.gravity = Gravity.BOTTOM;
        frame.addView(candles, clp);

        setContentView(frame);

        frame.setOnApplyWindowInsetsListener((v, insets) -> {
            root.setPadding(dp(20), insets.getSystemWindowInsetTop() + dp(12),
                    dp(20), dp(126));
            clp.bottomMargin = insets.getSystemWindowInsetBottom();
            return insets;
        });

        TextView back = new TextView(this);
        back.setText("\u2039  THE ALTAR");
        back.setTextColor(Altar.ASH);
        back.setTextSize(11);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setLetterSpacing(0.16f);
        back.setPadding(0, dp(6), dp(12), dp(6));
        back.setOnClickListener(v -> finish());
        root.addView(back, new LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT));

        TextView eyebrow = Altar.heading(this, "MAGIC BOX");
        root.addView(eyebrow, top(dp(2)));

        TextView title = new TextView(this);
        title.setText("THE BOX");
        title.setTextColor(Altar.GOLD);
        title.setTextSize(25);
        title.setTypeface(Altar.serif());
        title.setLetterSpacing(0.18f);
        title.setGravity(Gravity.CENTER);
        root.addView(title, top(dp(4)));

        TextView sub = new TextView(this);
        sub.setText("letters become numbers · numbers become a sigil");
        sub.setTextColor(Altar.ASH);
        sub.setTextSize(11);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub, top(dp(6)));

        input = new EditText(this);
        input.setHint("type a word or phrase");
        input.setHintTextColor(0xFF6E6278);
        input.setTextColor(Altar.BONE);
        input.setTextSize(18);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        GradientDrawable ib = new GradientDrawable();
        ib.setCornerRadius(dp(15));
        ib.setColor(Altar.PANEL);
        ib.setStroke(dp(1), 0x66D9B463);
        input.setBackground(ib);
        input.setPadding(dp(16), dp(13), dp(16), dp(13));
        root.addView(input, top(dp(20)));

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String t = s.toString();
                if (!t.equals(phrase)) {
                    phrase = t;
                    applyPhrase();
                }
            }
        });

        TextView forge = Altar.button(this, "Forge the Box", true);
        forge.setLetterSpacing(0.2f);
        forge.setOnClickListener(v -> {
            hideKeyboard();
            if (digits.length == 0 && !numberBox) {
                toast("Type a word first");
                return;
            }
            sigil.shuffle();
        });
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(MATCH_PARENT, dp(54));
        flp.topMargin = dp(12);
        root.addView(forge, flp);

        digitText = new TextView(this);
        digitText.setTextSize(27);
        digitText.setTypeface(Typeface.MONOSPACE);
        digitText.setLetterSpacing(0.12f);
        digitText.setGravity(Gravity.CENTER);
        root.addView(digitText, top(dp(20)));

        mapText = new TextView(this);
        mapText.setTextSize(11);
        mapText.setLetterSpacing(0.06f);
        mapText.setTextColor(Altar.ASH);
        mapText.setGravity(Gravity.CENTER);
        root.addView(mapText, top(dp(6)));

        sigil = new SigilView(this);
        root.addView(sigil, top(dp(18)));

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(row1, top(dp(10)));

        LinearLayout sizeBox = new LinearLayout(this);
        sizeBox.setOrientation(LinearLayout.HORIZONTAL);
        sizeBox.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable sb = new GradientDrawable();
        sb.setCornerRadius(dp(14));
        sb.setColor(Altar.PANEL);
        sb.setStroke(dp(1), 0x66D9B463);
        sizeBox.setBackground(sb);
        sizeBox.setPadding(dp(4), dp(2), dp(4), dp(2));

        TextView minus = sizeButton("\u2212");
        minus.setOnClickListener(v -> changeSize(-1));
        sizeBox.addView(minus, new LinearLayout.LayoutParams(dp(44), dp(44)));

        sizeLabel = new TextView(this);
        sizeLabel.setTextColor(Altar.GOLD);
        sizeLabel.setTextSize(15);
        sizeLabel.setTypeface(Typeface.DEFAULT_BOLD);
        sizeLabel.setGravity(Gravity.CENTER);
        sizeBox.addView(sizeLabel, new LinearLayout.LayoutParams(0, dp(44), 1f));

        TextView plus = sizeButton("+");
        plus.setOnClickListener(v -> changeSize(1));
        sizeBox.addView(plus, new LinearLayout.LayoutParams(dp(44), dp(44)));

        row1.addView(sizeBox, new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f));

        TextView shuffle = Altar.button(this, "Shuffle", false);
        shuffle.setTextSize(13);
        LinearLayout.LayoutParams shLp = new LinearLayout.LayoutParams(WRAP_CONTENT, dp(48));
        shLp.leftMargin = dp(10);
        shuffle.setOnClickListener(v -> {
            if (digits.length == 0 && !numberBox) {
                toast("Type a word first");
                return;
            }
            sigil.shuffle();
        });
        row1.addView(shuffle, shLp);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row2, top(dp(10)));

        boxBtn = Altar.button(this, "Box · 1–9", false);
        boxBtn.setTextSize(13);
        boxBtn.setOnClickListener(v -> toggleBox());
        row2.addView(boxBtn, new LinearLayout.LayoutParams(0, dp(50), 1.15f));

        linesBtn = Altar.button(this, "Lines · on", false);
        linesBtn.setTextSize(13);
        linesBtn.setOnClickListener(v -> {
            boolean on = sigil.toggleLines();
            linesBtn.setText(on ? "Lines · on" : "Lines · off");
        });
        LinearLayout.LayoutParams lnp = new LinearLayout.LayoutParams(0, dp(50), 1f);
        lnp.leftMargin = dp(8);
        row2.addView(linesBtn, lnp);

        LinearLayout row3 = new LinearLayout(this);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row3, top(dp(10)));

        TextView save = Altar.button(this, "Save", true);
        save.setTextSize(13);
        save.setOnClickListener(v -> save());
        row3.addView(save, new LinearLayout.LayoutParams(0, dp(50), 1f));

        TextView share = Altar.button(this, "Share", false);
        share.setTextSize(13);
        share.setOnClickListener(v -> share());
        LinearLayout.LayoutParams shp = new LinearLayout.LayoutParams(0, dp(50), 1f);
        shp.leftMargin = dp(8);
        row3.addView(share, shp);

        TextView shelf = Altar.button(this, "Shelf", false);
        shelf.setTextSize(13);
        shelf.setOnClickListener(v -> startActivity(new Intent(this, SavedActivity.class)));
        LinearLayout.LayoutParams sfp = new LinearLayout.LayoutParams(0, dp(50), 1f);
        sfp.leftMargin = dp(8);
        row3.addView(shelf, sfp);

        TextView bind = Altar.button(this, "\u2192  Bind in Gestures", false);
        bind.setOnClickListener(v -> bindInGestures());
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(MATCH_PARENT, dp(50));
        blp.topMargin = dp(10);
        root.addView(bind, blp);

        TextView hint = Altar.caption(this, "drag the numbers until the sigil feels right");
        hint.setTextColor(0xFF5E5470);
        root.addView(hint, top(dp(16)));

        sigil.configure(digits, size, numberBox, true);
        updateLabels();
    }

    private void applyPhrase() {
        int[] d = toDigits(phrase);
        if (d.length > 100) {
            d = Arrays.copyOf(d, 100);
            toast("The box holds up to 100 numbers");
        }
        digits = d;
        if (numberBox) {
            sigil.setSequence(digits);
        } else {
            size = neededSize(d.length);
            sigil.configure(digits, size, false, true);
        }
        updateLabels();
        lastKey = "";
    }

    private void updateLabels() {
        if (digits.length == 0) {
            digitText.setText("\u2014");
            digitText.setTextColor(0xFF4A4058);
            mapText.setText("A=1  B=2  C=3  …  I=9  J=1  …");
        } else {
            digitText.setTextColor(Altar.GOLD);
            StringBuilder sb = new StringBuilder();
            int shown = Math.min(digits.length, 40);
            for (int i = 0; i < shown; i++) {
                if (i > 0) sb.append(" · ");
                sb.append(digits[i]);
            }
            if (digits.length > shown) sb.append(" …");
            digitText.setText(sb.toString());
            mapText.setText(mapping());
        }
        sizeLabel.setText(size + " × " + size);
        if (boxBtn != null) {
            boxBtn.setText(numberBox ? "Box · 1–9" : "Box · digits");
        }
    }

    private String mapping() {
        String up = phrase.toUpperCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = 0; i < up.length() && count < 26; i++) {
            char ch = up.charAt(i);
            if (ch < 'A' || ch > 'Z') continue;
            if (count > 0) sb.append("  ");
            sb.append(ch).append('=').append((ch - 'A') % 9 + 1);
            count++;
        }
        if (count == 26) sb.append("  …");
        return sb.toString();
    }

    private void toggleBox() {
        numberBox = !numberBox;
        if (numberBox) {
            size = Math.max(3, Math.min(10, size));
        } else {
            size = neededSize(digits.length);
        }
        sigil.configure(digits, size, numberBox, true);
        updateLabels();
        lastKey = "";
    }

    private void changeSize(int delta) {
        int need = numberBox ? 3 : neededSize(digits.length);
        int next = Math.max(need, Math.min(10, size + delta));
        if (next == size) {
            toast(size >= 10 ? "That's the biggest box" : "The box is full");
            return;
        }
        size = next;
        sigil.configure(digits, size, numberBox, true);
        updateLabels();
        lastKey = "";
    }

    private void save() {
        if (digits.length == 0) {
            toast("Type a word first");
            return;
        }
        Bitmap bmp = SigilExport.render(phrase, size, digits, sigil.labelSnapshot(),
                sigil.cellSnapshot(), numberBox, sigil.linesOn());
        Uri uri = savePng(bmp, slug(phrase));
        if (uri == null) {
            toast("Couldn't save the sigil");
            return;
        }
        lastUri = uri;
        lastKey = stateKey();
        toast("Saved to Pictures/SigilBox");
    }

    private void share() {
        if (digits.length == 0) {
            toast("Type a word first");
            return;
        }
        String key = stateKey();
        if (lastUri == null || !key.equals(lastKey)) {
            Bitmap bmp = SigilExport.render(phrase, size, digits, sigil.labelSnapshot(),
                    sigil.cellSnapshot(), numberBox, sigil.linesOn());
            Uri uri = savePng(bmp, slug(phrase));
            if (uri == null) {
                toast("Couldn't save the sigil");
                return;
            }
            lastUri = uri;
            lastKey = key;
        }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("image/png");
        i.putExtra(Intent.EXTRA_STREAM, lastUri);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(i, "Share sigil"));
    }

    /** Carries the box sigil straight to the binding screen of this same app. */
    private void bindInGestures() {
        float[] path = GesturePath.fromBox(size, sigil.labelSnapshot(), sigil.cellSnapshot(),
                digits, numberBox);
        if (digits.length < 2 || path == null) {
            toast("Type a word first");
            return;
        }
        String label = phrase.trim().isEmpty() ? "sigil" : phrase.trim();
        Intent i = new Intent(this, ImportSigilActivity.class);
        i.putExtra("label", label);
        i.putExtra("norm", path);
        startActivity(i);
    }

    private Uri savePng(Bitmap bmp, String slug) {
        try {
            String name = "sigil_" + slug + "_"
                    + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".png";
            ContentValues v = new ContentValues();
            v.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            v.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            v.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/SigilBox");
            v.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            if (uri == null) return null;
            OutputStream os = getContentResolver().openOutputStream(uri);
            if (os == null) return null;
            bmp.compress(Bitmap.CompressFormat.PNG, 100, os);
            os.close();
            v.clear();
            v.put(MediaStore.Images.Media.IS_PENDING, 0);
            getContentResolver().update(uri, v, null, null);
            return uri;
        } catch (Exception e) {
            return null;
        }
    }

    private String stateKey() {
        return phrase + "|" + size + "|" + numberBox + "|" + sigil.linesOn() + "|"
                + Arrays.toString(sigil.labelSnapshot()) + "|"
                + Arrays.toString(sigil.cellSnapshot());
    }

    private void hideKeyboard() {
        InputMethodManager im = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(input.getWindowToken(), 0);
        input.clearFocus();
    }

    private TextView sizeButton(String label) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(Altar.GOLD);
        t.setTextSize(22);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33D9B463), null, null));
        t.setClickable(true);
        return t;
    }

    private static int[] toDigits(String s) {
        if (s == null) return new int[0];
        String up = s.toUpperCase(Locale.ROOT);
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < up.length(); i++) {
            char ch = up.charAt(i);
            if (ch >= 'A' && ch <= 'Z') out.add((ch - 'A') % 9 + 1);
        }
        int[] r = new int[out.size()];
        for (int i = 0; i < r.length; i++) r[i] = out.get(i);
        return r;
    }

    private static int neededSize(int count) {
        if (count <= 0) return 3;
        int s = (int) Math.ceil(Math.sqrt(count));
        return Math.max(3, Math.min(10, s));
    }

    private static String slug(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toLowerCase(Locale.ROOT).toCharArray()) {
            if ((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')) {
                sb.append(ch);
            } else if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '_') {
                sb.append('_');
            }
            if (sb.length() >= 24) break;
        }
        String out = sb.toString();
        while (out.endsWith("_")) out = out.substring(0, out.length() - 1);
        return out.isEmpty() ? "sigil" : out;
    }

    private LinearLayout.LayoutParams top(int t) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        p.topMargin = t;
        return p;
    }

    private int dp(float v) {
        return Altar.px(this, v);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}
