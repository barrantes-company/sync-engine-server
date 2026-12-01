package com.barrantesco.syncengine;

import android.content.Context;
import android.graphics.Bitmap;

/** Adaptador de compatibilidad; todas las variantes delegan en un solo renderizador. */
final class WidgetFaces {
    private WidgetFaces() {}

    /** Conserva la firma histórica y dirige la representación al diseño OLED unificado. */
    static Bitmap render(Context context, int kind, int width, int height, String zone,
                         boolean use24h, int unread, int missed, boolean signedIn) {
        float density = context.getResources().getDisplayMetrics().density;
        WidgetLayout layout = WidgetLayout.forSize(Math.round(width / density),
                Math.round(height / density), context.getResources().getConfiguration().fontScale);
        return WidgetRenderer.render(context, width, height, kind, 0, false, layout);
    }
}
