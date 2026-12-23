package com.quanye.quicktiles;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public class MainActivity extends Activity {
    private static final int BLUE = Color.rgb(26, 115, 232);
    private static final int GREY_TEXT = Color.rgb(95, 99, 104);
    private static final int LIGHT_BG = Color.rgb(242, 243, 245);

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Prefs.ensureDefaults(this);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(247, 248, 250));

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(22), dp(16), dp(28));
        scroll.addView(content);
        root.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        TextView title = new TextView(this);
        title.setText("快捷磁贴");
        title.setTextSize(24);
        title.setTextColor(Color.rgb(32, 33, 36));
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        content.addView(title);

        TextView intro = new TextView(this);
        intro.setText("把不常用但不想卸载的 App 放到控制中心。\n① 下拉控制中心 → 点编辑 → 把「快捷磁贴 1~7」拖到常用区。\n② 磁贴 1~7 已预填 Google Play、云宠智能、DREAME、Zepp Life、美的美居、录音机，以及本应用设置入口。\n③ 想换别的 App，点「从已安装应用里选」就能换（不用记包名）。\n不驻留后台、不发通知，只在点磁贴时启动对应 App。");
        intro.setTextSize(14);
        intro.setTextColor(GREY_TEXT);
        intro.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams introLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        introLp.topMargin = dp(8);
        introLp.bottomMargin = dp(16);
        content.addView(intro, introLp);

        for (int slot = 1; slot <= 7; slot++) {
            content.addView(buildSlotCard(slot));
        }

        TextView footer = new TextView(this);
        footer.setText("提示：如果控制中心里看不到，点对应卡片上的「添加到控制中心」，或重启一次控制中心/手机后再找。");
        footer.setTextSize(12);
        footer.setTextColor(Color.rgb(128, 134, 139));
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(4);
        content.addView(footer, flp);
    }

    private View buildSlotCard(final int slot) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(Color.WHITE, 14));
        card.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(12);
        card.setLayoutParams(cardLp);

        TextView heading = new TextView(this);
        String curLabel = Prefs.getLabel(this, slot);
        String suffix = (curLabel == null || curLabel.trim().isEmpty()) ? " · 自定义" : " · " + curLabel.trim();
        heading.setText("磁贴 " + slot + suffix);
        heading.setTextSize(17);
        heading.setTextColor(Color.rgb(32, 33, 36));
        heading.setTypeface(heading.getTypeface(), android.graphics.Typeface.BOLD);
        card.addView(heading);

        final EditText labelEt = new EditText(this);
        labelEt.setHint("显示名称（如：Google Play）");
        labelEt.setTextSize(15);
        labelEt.setSingleLine(true);
        labelEt.setInputType(InputType.TYPE_CLASS_TEXT);
        labelEt.setBackground(rounded(LIGHT_BG, 8));
        labelEt.setPadding(dp(12), dp(10), dp(12), dp(10));
        labelEt.setText(Prefs.getLabel(this, slot));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp1.topMargin = dp(10);
        card.addView(labelEt, lp1);

        final EditText pkgEt = new EditText(this);
        pkgEt.setHint("应用包名（如：com.android.vending）");
        pkgEt.setTextSize(15);
        pkgEt.setSingleLine(true);
        pkgEt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        pkgEt.setBackground(rounded(LIGHT_BG, 8));
        pkgEt.setPadding(dp(12), dp(10), dp(12), dp(10));
        pkgEt.setText(Prefs.getPkg(this, slot));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp2.topMargin = dp(8);
        card.addView(pkgEt, lp2);

        TextView pick = new TextView(this);
        pick.setText("＋ 从已安装应用里选（不用记包名）");
        pick.setTextColor(BLUE);
        pick.setTextSize(13);
        pick.setPadding(0, dp(7), 0, 0);
        pick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAppPicker(slot, labelEt, pkgEt);
            }
        });
        card.addView(pick);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(10);

        Button saveBtn = new Button(this);
        saveBtn.setText("保存");
        saveBtn.setAllCaps(false);
        saveBtn.setTextSize(14);
        saveBtn.setTextColor(Color.WHITE);
        saveBtn.setBackgroundTintList(ColorStateList.valueOf(BLUE));
        LinearLayout.LayoutParams b1 = new LinearLayout.LayoutParams(0, dp(44), 1f);
        b1.rightMargin = dp(6);

        Button addBtn = new Button(this);
        addBtn.setText("添加到控制中心");
        addBtn.setAllCaps(false);
        addBtn.setTextSize(14);
        addBtn.setTextColor(Color.rgb(32, 33, 36));
        addBtn.setBackgroundTintList(ColorStateList.valueOf(Color.rgb(232, 234, 237)));
        LinearLayout.LayoutParams b2 = new LinearLayout.LayoutParams(0, dp(44), 1f);
        b2.leftMargin = dp(6);

        btnRow.addView(saveBtn, b1);
        btnRow.addView(addBtn, b2);
        card.addView(btnRow, rowLp);

        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String label = labelEt.getText().toString().trim();
                String pkg = pkgEt.getText().toString().trim();
                if (label.isEmpty()) {
                    label = pkg.isEmpty() ? ("快捷磁贴 " + slot) : pkg;
                    labelEt.setText(label);
                }
                String cmp = "";
                if (!pkg.isEmpty()) {
                    cmp = resolveComponent(pkg);
                }
                Prefs.save(MainActivity.this, slot, label, pkg, cmp);
                Prefs.refreshTile(MainActivity.this, slot);
                if (!pkg.isEmpty() && cmp.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "已保存，但没找到「" + pkg + "」的启动入口，请核对包名",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            "磁贴 " + slot + " 已保存：" + label,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String label = labelEt.getText().toString().trim();
                if (label.isEmpty()) label = "快捷磁贴 " + slot;
                requestAddTile(slot, label);
            }
        });

        return card;
    }

    private static class AppItem {
        final String label;
        final String pkg;
        final String cmp;
        AppItem(String label, String pkg, String cmp) {
            this.label = label;
            this.pkg = pkg;
            this.cmp = cmp;
        }
    }

    private void showAppPicker(final int slot, final EditText labelEt, final EditText pkgEt) {
        try {
            Intent q = new Intent(Intent.ACTION_MAIN);
            q.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> list = getPackageManager().queryIntentActivities(q, 0);
            final List<AppItem> items = new ArrayList<>();
            HashSet<String> seen = new HashSet<>();
            for (ResolveInfo ri : list) {
                String pkg = ri.activityInfo.packageName;
                if (seen.contains(pkg)) continue;
                seen.add(pkg);
                CharSequence cs = ri.loadLabel(getPackageManager());
                String label = cs == null ? pkg : cs.toString().trim();
                if (label.isEmpty()) label = pkg;
                String cmp = new ComponentName(pkg, ri.activityInfo.name).flattenToString();
                items.add(new AppItem(label, pkg, cmp));
            }
            Collections.sort(items, new Comparator<AppItem>() {
                @Override
                public int compare(AppItem a, AppItem b) {
                    return a.label.compareToIgnoreCase(b.label);
                }
            });
            if (items.isEmpty()) {
                Toast.makeText(this, "没有读到可启动的应用，请直接填写包名", Toast.LENGTH_LONG).show();
                return;
            }
            String[] labels = new String[items.size()];
            for (int i = 0; i < items.size(); i++) labels[i] = items.get(i).label;
            new AlertDialog.Builder(this)
                    .setTitle("选择应用（" + items.size() + " 个）")
                    .setItems(labels, new android.content.DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(android.content.DialogInterface dialog, int which) {
                            AppItem it = items.get(which);
                            labelEt.setText(it.label);
                            pkgEt.setText(it.pkg);
                            Prefs.save(MainActivity.this, slot, it.label, it.pkg, it.cmp);
                            Prefs.refreshTile(MainActivity.this, slot);
                            Toast.makeText(MainActivity.this,
                                    "磁贴 " + slot + " 已设置为：" + it.label,
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        } catch (Throwable t) {
            Toast.makeText(this, "读取应用列表失败，请直接填写包名", Toast.LENGTH_LONG).show();
        }
    }

    private String resolveComponent(String pkg) {
        if ("com.android.vending".equals(pkg)) {
            return "com.android.vending/.AssetBrowserActivity";
        }
        if ("cn.logical.pet".equals(pkg)) {
            return "cn.logical.pet/.ui.common.CPFlutterActivity";
        }
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch != null && launch.getComponent() != null) {
                return launch.getComponent().flattenToString();
            }
            Intent q = new Intent(Intent.ACTION_MAIN);
            q.addCategory(Intent.CATEGORY_LAUNCHER);
            q.setPackage(pkg);
            List<ResolveInfo> list = getPackageManager().queryIntentActivities(q, 0);
            if (list != null && !list.isEmpty()) {
                ResolveInfo ri = list.get(0);
                return new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name).flattenToString();
            }
        } catch (Throwable ignored) {}
        return "";
    }

    private void requestAddTile(final int slot, String label) {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                StatusBarManager sbm = (StatusBarManager) getSystemService(STATUS_BAR_SERVICE);
                ComponentName cn = Prefs.tileComponent(this, slot);
                Icon icon = Icon.createWithResource(this, R.drawable.ic_tile);
                sbm.requestAddTileService(cn, label, icon, getMainExecutor(),
                        new java.util.function.Consumer<Integer>() {
                            @Override
                            public void accept(Integer result) {
                                String msg;
                                if (result != null && result == 1) {
                                    msg = "已添加到控制中心";
                                } else if (result != null && result == 2) {
                                    msg = "磁贴已经在控制中心里了";
                                } else {
                                    msg = "系统未自动添加，请下拉控制中心 → 编辑 → 手动拖动「快捷磁贴 " + slot + "」";
                                }
                                Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
                            }
                        });
                return;
            } catch (Throwable t) {
                Toast.makeText(this,
                        "系统不支持自动添加，请下拉控制中心 → 编辑 → 手动拖动「快捷磁贴 " + slot + "」",
                        Toast.LENGTH_LONG).show();
                return;
            }
        }
        Toast.makeText(this,
                "请下拉控制中心 → 编辑 → 手动拖动「快捷磁贴 " + slot + "」",
                Toast.LENGTH_LONG).show();
    }
}
