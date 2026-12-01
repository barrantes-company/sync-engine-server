package com.barrantesco.syncengine;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;

/** Actualiza las variantes del widget desde la caché local y mantiene el reloj visible. */
public class SyncWidgetProvider extends AppWidgetProvider {
    private static final String TAG = "SyncWidgetProvider";
    private static final String ACTION_TICK = "com.barrantesco.syncengine.WIDGET_TICK";
    static final String ACTION_REFRESH = "com.barrantesco.syncengine.WIDGET_REFRESH";
    private static final String ACTION_BANNER = "com.barrantesco.syncengine.WIDGET_BANNER";

    private static final Class<?>[] PROVIDERS = {
            WidgetCiudad.class,
            WidgetCompacto.class,
            WidgetAnillo.class,
            WidgetMaterial.class
    };

    /** Cada proveedor fija su lenguaje visual; el fondo se configura por instancia. */
    int styleIndex() { return WidgetRenderer.STYLE_MINIMAL; }

    /** Estilo de render de cada proveedor, independiente del índice del array. */
    private static int styleOf(Class<?> provider) {
        if (provider == WidgetCiudad.class) return WidgetRenderer.STYLE_CHROMATIC;
        if (provider == WidgetCompacto.class) return WidgetRenderer.STYLE_COMPACT;
        if (provider == WidgetMaterial.class) return WidgetRenderer.STYLE_MATERIAL;
        return WidgetRenderer.STYLE_MINIMAL;
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String action = intent == null ? null : intent.getAction();
        if (ACTION_BANNER.equals(action)) {
            refreshAll(context);
            return;
        }
        if (ACTION_TICK.equals(action) || ACTION_REFRESH.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            refreshAll(context);
            scheduleTick(context);
            if (ACTION_REFRESH.equals(action) && AppSettings.isLoggedIn(context)) {
                PendingResult result = goAsync();
                Context app = context.getApplicationContext();
                new Thread(() -> {
                    try { SyncRefresher.refresh(app, false); }
                    finally { result.finish(); }
                }).start();
            }
        }
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            try { updateWidget(context, manager, id, styleIndex()); }
            catch (RuntimeException error) { Log.e(TAG, "No se pudo dibujar el widget " + id, error); }
        }
        scheduleTick(context);
        if (AppSettings.isLoggedIn(context)) {
            SyncJobService.schedule(context);
            PendingResult result = goAsync();
            Context app = context.getApplicationContext();
            new Thread(() -> {
                try { SyncRefresher.refresh(app); }
                finally { result.finish(); }
            }).start();
        }
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager,
                                                     int widgetId, Bundle options) {
        updateWidget(context, manager, widgetId, styleIndex());
    }

    /** Repinta todas las instancias activas desde valores locales; no realiza consultas de red. */
    static void refreshAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        for (Class<?> provider : PROVIDERS) {
            int style = styleOf(provider);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, provider));
            for (int id : ids) updateWidget(context, manager, id, style);
        }
    }

    static void updateWidget(Context context, AppWidgetManager manager, int widgetId) {
        int style = WidgetRenderer.STYLE_MINIMAL;
        AppWidgetProviderInfo info = manager.getAppWidgetInfo(widgetId);
        if (info != null && info.provider != null) {
            for (Class<?> provider : PROVIDERS) {
                if (provider.getName().equals(info.provider.getClassName())) {
                    style = styleOf(provider);
                    break;
                }
            }
        }
        updateWidget(context, manager, widgetId, style);
    }

    /** Compone el fondo premium, superpone el reloj vivo del sistema y enlaza los accesos. */
    static void updateWidget(Context context, AppWidgetManager manager, int widgetId, int style) {
        if (style < WidgetRenderer.STYLE_CHROMATIC || style > WidgetRenderer.STYLE_MATERIAL) {
            style = WidgetRenderer.STYLE_MINIMAL;
        }
        Bundle options = manager.getAppWidgetOptions(widgetId);
        boolean landscape = context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        int widthDp = options.getInt(landscape ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH
                : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
        int heightDp = options.getInt(landscape ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT
                : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 180);
        WidgetLayout geometry = WidgetLayout.forSize(widthDp, heightDp,
                context.getResources().getConfiguration().fontScale);
        int[] size = WidgetRenderer.size(context, geometry.width, geometry.height);

        int layout;
        switch (style) {
            case WidgetRenderer.STYLE_CHROMATIC:
                layout = R.layout.widget_ciudad;
                break;
            case WidgetRenderer.STYLE_COMPACT:
                layout = R.layout.widget_compacto;
                break;
            case WidgetRenderer.STYLE_MATERIAL:
                layout = R.layout.widget_material;
                break;
            default:
                layout = R.layout.widget_anillo;
                break;
        }
        RemoteViews views = new RemoteViews(context.getPackageName(), layout);

        boolean animations = AppSettings.animations(context);
        boolean transparent = AppSettings.widgetTransparent(context, widgetId);
        Bitmap frameBase = WidgetRenderer.render(context, size[0], size[1], style, 0, transparent, geometry);
        views.setImageViewBitmap(R.id.widget_frame_a, frameBase);
        if (animations) {
            int interval = style == WidgetRenderer.STYLE_MINIMAL ? 3600
                    : style == WidgetRenderer.STYLE_COMPACT ? 4000
                    : style == WidgetRenderer.STYLE_CHROMATIC ? 4200 : 4600;
            views.setViewVisibility(R.id.widget_flipper, View.VISIBLE);
            views.setViewVisibility(R.id.widget_fx_spinner, View.VISIBLE);
            views.setInt(R.id.widget_flipper, "setFlipInterval", interval);
        } else {
            views.setViewVisibility(R.id.widget_flipper, View.GONE);
            views.setViewVisibility(R.id.widget_fx_spinner, View.GONE);
            views.setInt(R.id.widget_flipper, "setFlipInterval", 86400000);
        }

        String zone = AppSettings.effectiveTimeZone(context);
        boolean auto = AppSettings.auto24h(context);
        boolean use24h = AppSettings.use24h(context);
        String fmt12 = (auto || !use24h) ? "h:mm" : "HH:mm";
        String fmt24 = (auto || use24h) ? "HH:mm" : "h:mm";
        views.setString(R.id.widget_clock, "setTimeZone", zone);
        views.setCharSequence(R.id.widget_clock, "setFormat12Hour", fmt12);
        views.setCharSequence(R.id.widget_clock, "setFormat24Hour", fmt24);
        views.setTextViewText(R.id.widget_date, WidgetRenderer.date(context, geometry.clockWidth < 260f));
        float density = context.getResources().getDisplayMetrics().density;
        int padding = Math.round(geometry.padding * density);
        if (style == WidgetRenderer.STYLE_COMPACT) {
            views.setTextViewTextSize(R.id.widget_clock, TypedValue.COMPLEX_UNIT_DIP,
                    Math.min(28f, Math.max(18f, geometry.height * 0.42f)));
            views.setTextViewTextSize(R.id.widget_date, TypedValue.COMPLEX_UNIT_DIP,
                    Math.min(11.5f, Math.max(9.5f, geometry.height * 0.17f)));
            views.setViewPadding(R.id.widget_clock_block, 0, 0, 0, 0);
        } else if (style == WidgetRenderer.STYLE_MINIMAL) {
            views.setTextViewTextSize(R.id.widget_clock, TypedValue.COMPLEX_UNIT_DIP,
                    Math.min(40f, geometry.clockSize));
            views.setTextViewTextSize(R.id.widget_date, TypedValue.COMPLEX_UNIT_DIP,
                    Math.min(12.5f, geometry.dateSize));
        } else {
            views.setTextViewTextSize(R.id.widget_clock, TypedValue.COMPLEX_UNIT_DIP, geometry.clockSize);
            views.setTextViewTextSize(R.id.widget_date, TypedValue.COMPLEX_UNIT_DIP, geometry.dateSize);
            views.setViewPadding(R.id.widget_clock_block, padding, padding,
                    padding + Math.round(48 * density), 0);
        }
        String activity = AppSettings.isLoggedIn(context) && AppSettings.showCounters(context)
                ? context.getResources().getQuantityString(R.plurals.messages_count, AppSettings.unread(context), AppSettings.unread(context))
                    + ", " + context.getResources().getQuantityString(R.plurals.calls_count, AppSettings.missed(context), AppSettings.missed(context))
                : context.getString(R.string.tap_to_open);
        views.setContentDescription(R.id.widget_root, context.getString(R.string.widget_name) + ", " + activity);
        if (style != WidgetRenderer.STYLE_MINIMAL) {
            views.setViewVisibility(R.id.widget_city, View.GONE);
        } else {
            views.setViewVisibility(R.id.widget_settings, View.GONE);
        }
        if (style == WidgetRenderer.STYLE_MATERIAL) {
            views.setTextColor(R.id.widget_clock, context.getColor(R.color.widget_material_text));
            views.setTextColor(R.id.widget_date, context.getColor(R.color.widget_material_secondary));
        } else if (style == WidgetRenderer.STYLE_COMPACT) {
            int compactText = context.getColor(R.color.widget_compact_text);
            views.setTextColor(R.id.widget_clock, compactText);
            views.setTextColor(R.id.widget_date, context.getColor(R.color.widget_compact_secondary));
            views.setInt(R.id.widget_messages_action, "setColorFilter", compactText);
            views.setInt(R.id.widget_calls_action, "setColorFilter", compactText);
            views.setInt(R.id.widget_sync_action, "setColorFilter", compactText);
        } else {
            views.setTextColor(R.id.widget_clock, context.getColor(R.color.widget_text));
            views.setTextColor(R.id.widget_date, context.getColor(R.color.widget_text_secondary));
        }

        views.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(
                context, widgetId, new Intent(context, OpenAppActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        if (style != WidgetRenderer.STYLE_MINIMAL && style != WidgetRenderer.STYLE_COMPACT) {
            views.setOnClickPendingIntent(R.id.widget_settings, PendingIntent.getActivity(
                    context, widgetId + 10000, new Intent(context, WidgetConfigurationActivity.class)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        if (style == WidgetRenderer.STYLE_CHROMATIC || style == WidgetRenderer.STYLE_COMPACT || style == WidgetRenderer.STYLE_MATERIAL) {
            views.setOnClickPendingIntent(R.id.widget_messages_action,
                    widgetRoute(context, widgetId + 20000, "chats"));
            views.setOnClickPendingIntent(R.id.widget_calls_action,
                    widgetRoute(context, widgetId + 30000, "calls"));
        }
        if (style == WidgetRenderer.STYLE_COMPACT || style == WidgetRenderer.STYLE_MATERIAL) {
            views.setOnClickPendingIntent(R.id.widget_sync_action, PendingIntent.getBroadcast(
                    context, widgetId + 40000,
                    new Intent(context, WidgetAnillo.class).setAction(ACTION_REFRESH),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        if (style == WidgetRenderer.STYLE_MATERIAL) {
            views.setOnClickPendingIntent(R.id.widget_tune_action, PendingIntent.getActivity(
                    context, widgetId + 50000, new Intent(context, MainActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        manager.updateAppWidget(widgetId, views);

        if (AppSettings.isLoggedIn(context)) {
            long until = AppSettings.bannerUntil(context);
            if (until > System.currentTimeMillis()) scheduleBannerExpiry(context, until);
        }
    }

    private static PendingIntent widgetRoute(Context context, int requestCode, String view) {
        Intent intent = new Intent(context, OpenAppActivity.class)
                .putExtra(OpenAppActivity.EXTRA_WIDGET_VIEW, view)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent tickIntent(Context context) {
        return PendingIntent.getBroadcast(context, 2,
                new Intent(context, WidgetAnillo.class).setAction(ACTION_TICK),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Programa un repintado local por minuto para actualizar la hora, sin consumir red. */
    private static void scheduleTick(Context context) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        if (alarms == null) return;
        long next = (System.currentTimeMillis() / 60000L + 1) * 60000L;
        PendingIntent intent = tickIntent(context);
        try {
            if (Build.VERSION.SDK_INT >= 31 && !alarms.canScheduleExactAlarms()) {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC, next, intent);
            } else {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC, next, intent);
            }
        } catch (SecurityException error) {
            Log.w(TAG, "No se pudo programar el reloj exacto del widget", error);
            try {
                alarms.set(AlarmManager.RTC, next, intent);
            } catch (SecurityException ignored) {
                // Sin permiso de alarmas: el widget se repintará en el próximo evento del sistema.
            }
        }
    }

    /** Programa el fin del pop-up del remitente para repintar el widget ya sin él. */
    private static void scheduleBannerExpiry(Context context, long when) {
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        if (alarms == null) return;
        PendingIntent intent = PendingIntent.getBroadcast(context, 3,
                new Intent(context, WidgetAnillo.class).setAction(ACTION_BANNER),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            if (Build.VERSION.SDK_INT >= 31 && !alarms.canScheduleExactAlarms()) {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC, when, intent);
            } else {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC, when, intent);
            }
        } catch (SecurityException error) {
            try {
                alarms.set(AlarmManager.RTC, when, intent);
            } catch (SecurityException ignored) {
                // Sin permiso de alarmas: el pop-up caducará en el próximo repintado.
            }
        }
    }

    @Override public void onDeleted(Context context, int[] appWidgetIds) {
        super.onDeleted(context, appWidgetIds);
        android.content.SharedPreferences.Editor editor = context
                .getSharedPreferences(WidgetUrls.PREFERENCES, Context.MODE_PRIVATE).edit();
        for (int widgetId : appWidgetIds) editor.remove("widget_url_" + widgetId);
        editor.apply();
        for (int widgetId : appWidgetIds) AppSettings.removeWidgetPreferences(context, widgetId);
    }

    @Override public void onEnabled(Context context) {
        super.onEnabled(context);
        refreshAll(context);
        scheduleTick(context);
    }

    @Override public void onDisabled(Context context) {
        super.onDisabled(context);
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        for (Class<?> provider : PROVIDERS) {
            if (manager.getAppWidgetIds(new ComponentName(context, provider)).length > 0) return;
        }
        SyncJobService.cancel(context);
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        if (alarms != null) alarms.cancel(tickIntent(context));
    }
}
