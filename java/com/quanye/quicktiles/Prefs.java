package com.quanye.quicktiles;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.service.quicksettings.TileService;

public final class Prefs {
    private static final String NAME = "quicktiles_settings";
    private static final String[] DEFAULT_PKGS = {
            "com.android.vending",
            "cn.logical.pet",
            "",
            "",
            ""
    };
    private static final String[] DEFAULT_LABELS = {
            "Google Play",
            "云宠智能",
            "",
            "",
            ""
    };
    private static final String[] DEFAULT_CMPS = {
            "com.android.vending/.AssetBrowserActivity",
            "cn.logical.pet/.ui.common.CPFlutterActivity",
            "",
            "",
            ""
    };
    private static final Class<?>[] TILE_CLASSES = {
            Tile1Service.class,
            Tile2Service.class,
            Tile3Service.class,
            Tile4Service.class,
            Tile5Service.class
    };

    private Prefs() {}

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static void ensureDefaults(Context c) {
        SharedPreferences p = sp(c);
        if (p.getBoolean("initialized", false)) return;
        SharedPreferences.Editor e = p.edit();
        for (int i = 0; i < 5; i++) {
            int n = i + 1;
            e.putString("pkg_" + n, DEFAULT_PKGS[i]);
            e.putString("label_" + n, DEFAULT_LABELS[i]);
            e.putString("cmp_" + n, DEFAULT_CMPS[i]);
        }
        e.putBoolean("initialized", true);
        e.apply();
    }

    public static String getPkg(Context c, int slot) {
        ensureDefaults(c);
        return sp(c).getString("pkg_" + slot, "");
    }

    public static String getLabel(Context c, int slot) {
        ensureDefaults(c);
        return sp(c).getString("label_" + slot, "");
    }

    public static ComponentName getComponent(Context c, int slot) {
        ensureDefaults(c);
        String flat = sp(c).getString("cmp_" + slot, "");
        if (flat == null || flat.isEmpty()) return null;
        return ComponentName.unflattenFromString(flat);
    }

    public static void save(Context c, int slot, String label, String pkg, String cmpFlat) {
        sp(c).edit()
                .putString("label_" + slot, label == null ? "" : label.trim())
                .putString("pkg_" + slot, pkg == null ? "" : pkg.trim())
                .putString("cmp_" + slot, cmpFlat == null ? "" : cmpFlat.trim())
                .apply();
    }

    public static ComponentName tileComponent(Context c, int slot) {
        return new ComponentName(c, TILE_CLASSES[slot - 1]);
    }

    public static void refreshTile(Context c, int slot) {
        try {
            TileService.requestListeningState(c, tileComponent(c, slot));
        } catch (Throwable ignored) {}
    }
}
