package com.barrantesco.syncengine;

import android.content.Context;
import android.content.SharedPreferences;

import java.net.URI;
import java.net.URISyntaxException;

final class WidgetUrls {
    static final String PREFERENCES = "widget_settings";
    private static final String DEFAULT_URL = "default_widget_url";
    private static final String LEGACY_DEFAULT_URL = "https://sync-engine-server.onrender.com/";

    private WidgetUrls() {
    }

    /**
     * Devuelve la URL predeterminada: la guardada por el usuario o, si no hay,
     * la URL centralizada de la variante compilada.
     */
    static String defaultUrl(Context context) {
        SharedPreferences prefs = preferences(context);
        String saved = prefs.getString(DEFAULT_URL, "");
        if (saved.isEmpty()) return NetworkConfig.HTTP_BASE_URL;

        // Migrate the previous built-in host on upgrade while preserving custom URLs.
        String migrated = migrateLegacyDefault(saved);
        if (!saved.equals(migrated)) {
            prefs.edit().putString(DEFAULT_URL, migrated).apply();
        }
        return migrated;
    }

    static void saveDefaultUrl(Context context, String url) {
        preferences(context).edit().putString(DEFAULT_URL, url).apply();
    }

    static String widgetUrl(Context context, int widgetId) {
        String key = "widget_url_" + widgetId;
        SharedPreferences prefs = preferences(context);
        String saved = prefs.getString(key, "");
        if (saved.isEmpty()) return defaultUrl(context);

        String migrated = migrateLegacyDefault(saved);
        if (!saved.equals(migrated)) prefs.edit().putString(key, migrated).apply();
        return migrated;
    }

    static void saveWidgetUrl(Context context, int widgetId, String url) {
        if (widgetId < 0) return;
        preferences(context).edit().putString("widget_url_" + widgetId, url).apply();
    }

    private static String migrateLegacyDefault(String value) {
        if (origin(value).equals(origin(LEGACY_DEFAULT_URL))
                && appUrl(value).equals(appUrl(LEGACY_DEFAULT_URL))) {
            return NetworkConfig.HTTP_BASE_URL;
        }
        return value;
    }

    /** Convierte una URL antigua de widget.html en la raíz de la aplicación. */
    static String appUrl(String widgetUrl) {
        try {
            URI uri = new URI(widgetUrl.trim());
            String path = uri.getPath();
            if (path == null || path.isEmpty() || path.endsWith("/widget.html")) {
                return new URI(uri.getScheme(), null, uri.getHost(), uri.getPort(), "/", null, null).toString();
            }
            return uri.toString();
        } catch (URISyntaxException exception) {
            return widgetUrl;
        }
    }

    /** Devuelve solo esquema, host y puerto (sin barra final), base de las llamadas a la API. */
    static String origin(String url) {
        try {
            URI uri = new URI(url.trim());
            return new URI(uri.getScheme(), null, uri.getHost(), uri.getPort(), null, null, null).toString();
        } catch (URISyntaxException exception) {
            return url;
        }
    }

    static boolean isWidgetUrl(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        try {
            URI uri = new URI(value.trim());
            String scheme = uri.getScheme();
            return uri.isAbsolute()
                    && ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))
                    && uri.getHost() != null
                    && uri.getUserInfo() == null;
        } catch (URISyntaxException exception) {
            return false;
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }
}
