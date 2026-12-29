package com.custom.bittersweet;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.RemoteViews;

public class BitterSweetWidget extends AppWidgetProvider {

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
    public void onUpdate(Context context, AppWidgetManager manager, int[] widgetIds) {
        Intent[] intents = buildIntents(context);

        for (int widgetId : widgetIds) {
            RemoteViews rv = new RemoteViews(context.getPackageName(), R.layout.widget_bittersweet);

            for (int i = 0; i < VIEW_IDS.length; i++) {
               rv.setImageViewResource(VIEW_IDS[i], DRAWABLE_IDS[i]);
                

                Intent launch = intents[i];
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    PendingIntent pi = PendingIntent.getActivity(
                        context,
                        widgetId * 10 + i,
                        launch,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );
                    rv.setOnClickPendingIntent(VIEW_IDS[i], pi);
                }
            }
            manager.updateAppWidget(widgetId, rv);
        }
    }
private Intent gmailIntent(PackageManager pm) {
    Intent direct = pm.getLaunchIntentForPackage("com.google.android.gm");
    if (direct != null) return direct;

    Intent fallback = Intent.makeMainSelectorActivity(
        Intent.ACTION_MAIN,
        Intent.CATEGORY_APP_EMAIL
    );
    fallback.setPackage("com.google.android.gm");
    return fallback;
}
    private Intent[] buildIntents(Context context) {
        PackageManager pm = context.getPackageManager();
        return new Intent[] {
           gmailIntent(pm),
            firstLaunch(pm, "com.samsung.android.messaging", "com.google.android.apps.messaging"),
            pm.getLaunchIntentForPackage("com.whatsapp"),
            pm.getLaunchIntentForPackage("com.sec.android.app.myfiles"),
            new Intent(Intent.ACTION_DIAL),
            new Intent(Settings.ACTION_SETTINGS),
            new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
            firstLaunch(pm, "com.opera.browser", "com.opera.gx")
        };
    }

    private Intent firstLaunch(PackageManager pm, String... pkgs) {
        for (String pkg : pkgs) {
            Intent i = pm.getLaunchIntentForPackage(pkg);
            if (i != null) return i;
        }
        return null;
    }

    private Bitmap decodeWithoutBlackBox(Context context, int resId) {
        Bitmap src = BitmapFactory.decodeResource(context.getResources(), resId);
        if (src == null) return null;

        int w = src.getWidth();
        int h = src.getHeight();
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        int[] pixels = new int[w * h];
        out.getPixels(pixels, 0, w, 0, 0, w, h);

        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i];
            int r = (c >>> 16) & 0xFF;
            int g = (c >>> 8) & 0xFF;
            int b = c & 0xFF;
            if (r < 24 && g < 24 && b < 24) {
                pixels[i] = 0;
            }
        }
        out.setPixels(pixels, 0, w, 0, 0, w, h);
        return out;
    }
}
