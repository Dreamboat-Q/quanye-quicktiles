package com.quanye.quicktiles;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.util.Log;

public abstract class BaseTileService extends TileService {
    private static final String TAG = "QuickTiles";
    protected abstract int slot();

    @Override
    public void onTileAdded() {
        super.onTileAdded();
        updateTile();
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        Prefs.ensureDefaults(this);
        int s = slot();
        String pkg = Prefs.getPkg(this, s);
        Intent launch;

        if (pkg == null || pkg.isEmpty()) {
            launch = new Intent(this, MainActivity.class);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        } else {
            ComponentName cn = Prefs.getComponent(this, s);
            launch = new Intent(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LAUNCHER);
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            if (cn != null) {
                launch.setComponent(cn);
            } else {
                Intent resolved = getPackageManager().getLaunchIntentForPackage(pkg);
                if (resolved != null) {
                    launch = resolved;
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                } else {
                    launch = new Intent(this, MainActivity.class);
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
            }
        }

        Log.i(TAG, "onClick slot=" + s + " pkg=" + pkg + " launch=" + launch);
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                PendingIntent pi = PendingIntent.getActivity(
                        this, 1000 + s, launch,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                Log.i(TAG, "calling startActivityAndCollapse(PendingIntent) " + pi);
                startActivityAndCollapse(pi);
                Log.i(TAG, "startActivityAndCollapse(PendingIntent) returned");
            } else {
                startActivityAndCollapse(launch);
            }
        } catch (Throwable t) {
            Log.e(TAG, "primary launch failed", t);
            try {
                startActivity(launch);
            } catch (Throwable t2) {
                Log.e(TAG, "fallback launch failed", t2);
            }
        }
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            Log.i(TAG, "updateTile slot=" + slot() + " tile=null");
            return;
        }
        Prefs.ensureDefaults(this);
        int s = slot();
        String pkg = Prefs.getPkg(this, s);
        String label = Prefs.getLabel(this, s);
        if (label == null || label.trim().isEmpty()) {
            label = getStringForSlot(s);
        }
        try {
            tile.setLabel(label);
            Bitmap bitmap = loadGlyph(s, pkg, label);
            tile.setIcon(android.graphics.drawable.Icon.createWithBitmap(bitmap));
            tile.setState(Tile.STATE_INACTIVE);
            tile.updateTile();
            Log.i(TAG, "updateTile slot=" + s + " label=" + label + " pkg=" + pkg + " iconOk=" + (bitmap != null));
        } catch (Throwable t) {
            Log.e(TAG, "updateTile failed", t);
        }
    }

    private Bitmap loadGlyph(int slot, String pkg, String label) {
        int size = 144;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        try {
            if ("com.android.vending".equals(pkg)) {
                Path play = new Path();
                play.moveTo(38, 22);
                play.lineTo(38, 122);
                play.lineTo(126, 72);
                play.close();
                canvas.drawPath(play, paint);
            } else if ("cn.logical.pet".equals(pkg)) {
                RectF pad = new RectF(44, 70, 100, 120);
                canvas.drawOval(pad, paint);
                canvas.drawCircle(34, 58, 14, paint);
                canvas.drawCircle(58, 38, 15, paint);
                canvas.drawCircle(86, 38, 15, paint);
                canvas.drawCircle(110, 58, 14, paint);
            } else {
                String text;
                if (label != null && !label.trim().isEmpty()) {
                    text = label.trim().substring(0, 1).toUpperCase();
                } else {
                    text = String.valueOf(slot);
                }
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
                paint.setTextSize(92);
                Paint.FontMetrics fm = paint.getFontMetrics();
                float baseline = 72 - (fm.ascent + fm.descent) / 2f;
                canvas.drawText(text, 72, baseline, paint);
            }
        } catch (Throwable t) {
            Log.e(TAG, "loadGlyph failed", t);
        }
        return bmp;
    }

    private String getStringForSlot(int s) {
        switch (s) {
            case 1: return getString(R.string.tile_1_name);
            case 2: return getString(R.string.tile_2_name);
            case 3: return getString(R.string.tile_3_name);
            case 4: return getString(R.string.tile_4_name);
            case 5: return getString(R.string.tile_5_name);
            case 6: return getString(R.string.tile_6_name);
            default: return getString(R.string.tile_7_name);
        }
    }
}
