package com.custom.bittersweet;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.RemoteViews;

public class BitterSweetWidget extends AppWidgetProvider {

    private static final String ACTION_TILE = "com.custom.bittersweet.ACTION_TILE";
    private static final String EXTRA_INDEX = "tile_index";

    private static final int[] VIEW_IDS = {
        R.id.tile_gmail,
        R.id.tile_messages,
        R.id.tile_whatsapp,
        R.id.tile_myfiles,
        R.id.tile_phone,
        R.id.tile_settings,
        R.id.tile_camera,
        R.id.tile_opera
    };

    private static final int[] DRAWABLE_IDS = {
        R.drawable.bs_gmail,
        R.drawable.bs_messages,
        R.drawable.bs_whatsapp,
        R.drawable.bs_myfiles,
        R.drawable.bs_phone,
        R.drawable.bs_settings,
        R.drawable.bs_camera,
        R.drawable.bs_opera
    };

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (!ACTION_TILE.equals(intent.getAction())) return;

        int idx = intent.getIntExtra(EXTRA_INDEX, -1);
        Intent launch = buildIntentForIndex(context, idx);
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            try {
                context.startActivity(launch);
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] widgetIds) {
        for (int widgetId : widgetIds) {
            RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.widget_bittersweet);

            for (int i = 0; i < VIEW_IDS.length; i++) {
                rv.setImageViewResource(VIEW_IDS[i], DRAWABLE_IDS[i]);

                Intent click = new Intent(context, BitterSweetWidget.class);
                click.setAction(ACTION_TILE);
                click.setData(Uri.parse("bittersweet://tile/" + i));
                click.putExtra(EXTRA_INDEX, i);

                PendingIntent pi = PendingIntent.getBroadcast(
                    context,
                    300 + i,
                    click,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                rv.setOnClickPendingIntent(VIEW_IDS[i], pi);
            }

            manager.updateAppWidget(widgetId, rv);
        }
    }

    private Intent buildIntentForIndex(Context context, int idx) {
        PackageManager pm = context.getPackageManager();
        switch (idx) {
case 0: {
                Intent direct = firstLaunch(pm, "com.google.android.gm", "com.google.android.gm.lite");
                if (direct != null) return direct;

                Intent query = new Intent(Intent.ACTION_MAIN);
                query.addCategory(Intent.CATEGORY_LAUNCHER);
                for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(query, 0)) {
                    String pkg = ri.activityInfo.packageName;
                    String label = ri.loadLabel(pm).toString().toLowerCase(java.util.Locale.ROOT);
                    if (label.contains("gmail") || pkg.equals("com.google.android.gm")) {
                        Intent found = new Intent(Intent.ACTION_MAIN);
                        found.addCategory(Intent.CATEGORY_LAUNCHER);
                        found.setClassName(pkg, ri.activityInfo.name);
                        return found;
                    }
                }
                android.widget.Toast.makeText(context, "Gmail activity not found", android.widget.Toast.LENGTH_LONG).show();
                return null;
            }
            case 1:
                return firstLaunch(pm, "com.samsung.android.messaging", "com.google.android.apps.messaging");
            case 2:
                return firstLaunch(pm, "com.whatsapp", "com.whatsapp.w4b");
            case 3:
                return firstLaunch(pm, "com.sec.android.app.myfiles", "com.google.android.apps.nbu.files");
            case 4:
                return new Intent(Intent.ACTION_DIAL);
            case 5:
                return new Intent(Settings.ACTION_SETTINGS);
            case 6:
                return new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
            case 7:
                return firstLaunch(pm, "com.opera.browser", "com.opera.gx", "com.opera.mini.native");
            default:
                return null;
        }
    }

    private Intent firstLaunch(PackageManager pm, String... pkgs) {
        for (String pkg : pkgs) {
            Intent i = pm.getLaunchIntentForPackage(pkg);
            if (i != null) return i;
        }
        return null;
    }
}
