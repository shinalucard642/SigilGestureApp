package com.anontek.gestureapp3;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ContentUris;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Size;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The shelf of saved sigils, with a remove button on each one. */
public class SavedActivity extends Activity {

    private static final class Item {
        final long id;
        final Uri uri;
        final String name;

        Item(long id, Uri uri, String name) {
            this.id = id;
            this.uri = uri;
            this.name = name;
        }
    }

    private final List<Item> items = new ArrayList<>();
    private final Map<Long, Bitmap> thumbs = new HashMap<>();
    private final ExecutorService pool = Executors.newFixedThreadPool(2);
    private final Handler main = new Handler(Looper.getMainLooper());

    private GridView grid;
    private TextView hint;
    private SigilAdapter adapter;
    private int cellSize;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Altar.INK);
        w.setNavigationBarColor(Altar.INK);

        int screen = getResources().getDisplayMetrics().widthPixels;
        cellSize = (screen - 2 * dp(20) - 2 * dp(8)) / 3;

        FrameLayout frame = new FrameLayout(this);
        frame.addView(new AltarBackdrop(this), new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(16), dp(20), dp(8));
        frame.addView(root, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));

        CandleView candles = new CandleView(this);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(MATCH_PARENT, dp(96));
        clp.gravity = Gravity.BOTTOM;
        frame.addView(candles, clp);
        setContentView(frame);

        frame.setOnApplyWindowInsetsListener((v, insets) -> {
            root.setPadding(dp(20), insets.getSystemWindowInsetTop() + dp(12), dp(20), dp(8));
            clp.bottomMargin = insets.getSystemWindowInsetBottom();
            return insets;
        });

        TextView back = new TextView(this);
        back.setText("\u2039  THE ALTAR");
        back.setTextColor(Altar.ASH);
        back.setTextSize(11);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setLetterSpacing(0.16f);
        back.setPadding(0, dp(4), dp(12), dp(10));
        back.setOnClickListener(v -> finish());
        root.addView(back, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(Altar.heading(this, "MAGIC BOX"));

        TextView title = new TextView(this);
        title.setText("SIGIL SHELF");
        title.setTextColor(Altar.GOLD);
        title.setTextSize(25);
        title.setTypeface(Altar.serif());
        title.setLetterSpacing(0.18f);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(4);
        root.addView(title, tlp);

        hint = new TextView(this);
        hint.setTextSize(11);
        hint.setTextColor(Altar.MUTED);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(8);
        root.addView(hint, hlp);

        grid = new GridView(this);
        grid.setNumColumns(3);
        grid.setHorizontalSpacing(dp(8));
        grid.setVerticalSpacing(dp(8));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setClipToPadding(false);
        grid.setPadding(0, dp(14), 0, dp(100));
        adapter = new SigilAdapter();
        grid.setAdapter(adapter);
        root.addView(grid, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f));

        TextView empty = new TextView(this);
        empty.setText("no sigils on the shelf yet");
        empty.setTextColor(0xFF5E5470);
        empty.setTextSize(14);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(0, 0, 0, dp(100));
        root.addView(empty, new LinearLayout.LayoutParams(MATCH_PARENT, 0, 1f));
        grid.setEmptyView(empty);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        pool.shutdownNow();
    }

    private void load() {
        items.clear();
        Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME
        };
        String selection = MediaStore.Images.Media.RELATIVE_PATH + " LIKE ?";
        String[] args = {"Pictures/SigilBox%"};
        Cursor cur = null;
        try {
            cur = getContentResolver().query(collection, projection, selection, args,
                    MediaStore.Images.Media.DATE_ADDED + " DESC");
            if (cur != null) {
                while (cur.moveToNext()) {
                    long id = cur.getLong(0);
                    String name = cur.getString(1);
                    items.add(new Item(id, ContentUris.withAppendedId(collection, id),
                            name == null ? "" : name));
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cur != null) cur.close();
        }
        adapter.notifyDataSetChanged();
        updateHint();
        loadThumbs();
    }

    private void updateHint() {
        int n = items.size();
        if (n == 0) {
            hint.setText("save a sigil and it lands here");
        } else {
            hint.setText(n + (n == 1 ? " sigil" : " sigils")
                    + " · tap one to open · × removes it");
        }
    }

    private void loadThumbs() {
        final Size size = new Size(dp(300), dp(300));
        for (final Item it : new ArrayList<>(items)) {
            if (thumbs.containsKey(it.id)) continue;
            pool.execute(() -> {
                Bitmap b = null;
                try {
                    b = getContentResolver().loadThumbnail(it.uri, size, null);
                } catch (Exception ignored) {
                }
                final Bitmap fb = b;
                main.post(() -> {
                    if (fb != null) {
                        thumbs.put(it.id, fb);
                        adapter.notifyDataSetChanged();
                    }
                });
            });
        }
    }

    private void open(Item it) {
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(it.uri, "image/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(i);
        } catch (ActivityNotFoundException e) {
            toast("No app to open it");
        }
    }

    private void askDelete(final Item it) {
        new AlertDialog.Builder(this)
                .setTitle("Remove this sigil?")
                .setMessage(it.name)
                .setPositiveButton("Remove", (d, w) -> delete(it))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void delete(Item it) {
        try {
            int n = getContentResolver().delete(it.uri, null, null);
            if (n > 0) {
                items.remove(it);
                thumbs.remove(it.id);
                adapter.notifyDataSetChanged();
                updateHint();
                toast("Removed");
            } else {
                toast("Couldn't remove it");
            }
        } catch (Exception e) {
            toast("Couldn't remove it");
        }
    }

    private class SigilAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Item getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return items.get(position).id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            FrameLayout tile;
            ImageView img;
            if (convertView == null) {
                tile = new FrameLayout(SavedActivity.this);
                tile.setLayoutParams(new AbsListView.LayoutParams(MATCH_PARENT, cellSize));

                img = new ImageView(SavedActivity.this);
                img.setLayoutParams(new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
                img.setScaleType(ImageView.ScaleType.CENTER_CROP);
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(14));
                bg.setColor(Altar.PANEL);
                bg.setStroke(dp(1), 0x66D9B463);
                img.setBackground(bg);
                img.setClipToOutline(true);
                img.setTag("img");
                tile.addView(img);

                TextView del = new TextView(SavedActivity.this);
                del.setText("\u00d7");
                del.setTextSize(17);
                del.setTextColor(Altar.GOLD);
                del.setTypeface(Typeface.DEFAULT_BOLD);
                del.setGravity(Gravity.CENTER);
                GradientDrawable db = new GradientDrawable();
                db.setShape(GradientDrawable.OVAL);
                db.setColor(0xE6050308);
                db.setStroke(dp(1), Altar.GOLD);
                del.setBackground(db);
                del.setClickable(true);
                del.setTag("del");
                FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(dp(32), dp(32),
                        Gravity.TOP | Gravity.END);
                dlp.topMargin = dp(6);
                dlp.rightMargin = dp(6);
                tile.addView(del, dlp);

                tile.setBackground(new android.graphics.drawable.RippleDrawable(
                        ColorStateList.valueOf(0x33D9B463), null, null));
            } else {
                tile = (FrameLayout) convertView;
                img = (ImageView) tile.findViewWithTag("img");
            }

            final Item it = items.get(position);
            Bitmap b = thumbs.get(it.id);
            if (b != null) {
                img.setImageBitmap(b);
            } else {
                img.setImageDrawable(null);
            }
            tile.setOnClickListener(v -> open(it));
            TextView del = (TextView) tile.findViewWithTag("del");
            del.setOnClickListener(v -> askDelete(it));
            return tile;
        }
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private int dp(float v) {
        return Altar.px(this, v);
    }
}
