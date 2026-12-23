package com.quanye.quicktiles;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.service.quicksettings.TileService;

public final class Prefs {
    private static final String NAME = "quicktiles_settings";
    private static final int SCHEMA_VERSION = 2;
    private static final String[] DEFAULT_PKGS = {
            "com.android.vending",
            "cn.logical.pet",
            "com.dreame.smartlife",
            "com.xiaomi.hm.health",
            "com.midea.ai.appliances",
            "com.android.soundrecorder",
            "com.quanye.quicktiles"
    };
    private static final String[] DEFAULT_LABELS = {
            "Google Play",
            "云宠智能",
            "DREAME",
            "Zepp Life",
            "美的美居",
            "录音机",
            "快捷磁贴"
    };
    private static final String[] DEFAULT_CMPS = {
            "com.android.vending/.AssetBrowserActivity",
            "cn.logical.pet/.ui.common.CPFlutterActivity",
            "com.dreame.smartlife/com.dreame.smartlife.ui.activity.SplashActivity",
            "com.xiaomi.hm.health/com.xiaomi.hm.health.activity.StartUpActivity",
            "com.midea.ai.appliances/com.midea.meiju.welcome.WelcomeActivityMeiJu",
            "com.android.soundrecorder/com.android.soundrecorder.StartActivity",
            "com.quanye.quicktiles/com.quanye.quicktiles.MainActivity"
    };
    private static final Class<?>[] TILE_CLASSES = {
            Tile1Service.class,
            Tile2Service.class,
            Tile3Service.class,
            Tile4Service.class,
            Tile5Service.class,
            Tile6Service.class,
            Tile7Service.class
    };

    private Prefs() {}

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static void ensureDefaults(Context c) {
        SharedPreferences p = sp(c);
        int schema = p.getInt("schema_version", 0);
        if (schema >= SCHEMA_VERSION && p.getBoolean("initialized", false)) return;
        boolean wasInitialized = p.getBoolean("initialized", false);
        SharedPreferences.Editor e = p.edit();
        int start = wasInitialized ? 2 : 0;
        for (int i = start; i < DEFAULT_PKGS.length; i++) {
            int n = i + 1;
            if (wasInitialized && i < 5) {
                String oldPkg = p.getString("pkg_" + n, "");
                if (oldPkg != null && !oldPkg.trim().isEmpty()) continue;
            }
            e.putString("pkg_" + n, DEFAULT_PKGS[i]);
            e.putString("label_" + n, DEFAULT_LABELS[i]);
            e.putString("cmp_" + n, DEFAULT_CMPS[i]);
        }
        e.putBoolean("initialized", true);
        e.putInt("schema_version", SCHEMA_VERSION);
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
