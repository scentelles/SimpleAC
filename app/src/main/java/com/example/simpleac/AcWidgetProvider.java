package com.example.simpleac;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class AcWidgetProvider extends AppWidgetProvider {

    public static final String ACTION_TOGGLE_AC = "com.example.simpleac.ACTION_TOGGLE_AC";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int appWidgetId : appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_TOGGLE_AC.equals(intent.getAction())) {
            SharedPreferences prefs = context.getSharedPreferences("SimpleAC_Prefs", Context.MODE_PRIVATE);
            boolean isAcOn = prefs.getBoolean("ac_power_on", false);
            isAcOn = !isAcOn;
            
            boolean success = GreeIrSender.send(context, isAcOn);
            if (success) {
                prefs.edit().putBoolean("ac_power_on", isAcOn).apply();
            }
            
            AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
            ComponentName thisWidget = new ComponentName(context, AcWidgetProvider.class);
            int[] appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget);
            for (int appWidgetId : appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId);
            }
        }
    }

    private void updateAppWidget(Context context, AppWidgetManager appWidgetManager, int appWidgetId) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_layout);
        
        SharedPreferences prefs = context.getSharedPreferences("SimpleAC_Prefs", Context.MODE_PRIVATE);
        boolean isAcOn = prefs.getBoolean("ac_power_on", false);

        Intent intent = new Intent(context, AcWidgetProvider.class);
        intent.setAction(ACTION_TOGGLE_AC);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            
        views.setOnClickPendingIntent(R.id.widgetToggleButton, pendingIntent);
        
        if (isAcOn) {
            views.setTextViewText(R.id.widgetToggleButton, "AC ON");
            views.setInt(R.id.widgetToggleButton, "setBackgroundResource", R.drawable.bg_button_on);
        } else {
            views.setTextViewText(R.id.widgetToggleButton, "AC OFF");
            views.setInt(R.id.widgetToggleButton, "setBackgroundResource", R.drawable.bg_button_off);
        }

        appWidgetManager.updateAppWidget(appWidgetId, views);
    }
}
