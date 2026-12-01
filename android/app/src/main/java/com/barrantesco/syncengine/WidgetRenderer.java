package com.barrantesco.syncengine;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

final class WidgetRenderer {
    static final int STYLE_CHROMATIC = 0;
    static final int STYLE_COMPACT = 1;
    static final int STYLE_MINIMAL = 2;
    static final int STYLE_MATERIAL = 3;
    private static final int MAX_PIXELS = 153600;
    private static final int PRIMARY = 0xFFF3F7FF;
    private static final int SECONDARY = 0xFFB8C8DE;
    private static final int CYAN = 0xFF7DD3FC;
    private static final int AMBER = 0xFFFCD34D;
    private static final int EMERALD = 0xFF70F2D0;
    private static final Locale SPANISH = new Locale("es", "ES");
    private static Typeface displayTypeface;

    private WidgetRenderer() {}

    static int[] size(Context context, int widthDp, int heightDp) {
        float density = context.getResources().getDisplayMetrics().density;
        float width = Math.max(110, widthDp) * density;
        float height = Math.max(90, heightDp) * density;
        float scale = Math.min(1f, (float) Math.sqrt(MAX_PIXELS / (width * height)));
        return new int[] {Math.max(1, Math.round(width * scale)), Math.max(1, Math.round(height * scale))};
    }

    static String city(Context context) {
        String id = AppSettings.effectiveTimeZone(context);
        int slash = id.lastIndexOf('/');
        return capitalize((slash >= 0 ? id.substring(slash + 1) : id).replace('_', ' '));
    }

    static String date(Context context, boolean compact) {
        SimpleDateFormat format = new SimpleDateFormat(compact ? "EEE, d MMM" : "EEEE, d 'de' MMMM", SPANISH);
        format.setTimeZone(TimeZone.getTimeZone(AppSettings.effectiveTimeZone(context)));
        return capitalize(format.format(new Date()).replace('.', ' '));
    }

    static Bitmap render(Context context, int width, int height, int style, int phase,
                         boolean transparent, WidgetLayout layout) {
        display(context);
        Bitmap bitmap = Bitmap.createBitmap(Math.max(1, width), Math.max(1, height), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        // Keep bitmap and live TextClock geometry in dp even when the Binder budget scales the bitmap.
        canvas.scale(width / (float) layout.width, height / (float) layout.height);
        float radius = shapeRadius(layout, style);
        Path clip = new Path();
        if (style == STYLE_MINIMAL) {
            clip.addCircle(layout.width * 0.5f, layout.height * 0.5f, radius, Path.Direction.CW);
        } else {
            clip.addRoundRect(new RectF(0f, 0f, layout.width, layout.height), radius, radius, Path.Direction.CW);
        }
        canvas.clipPath(clip);
        background(canvas, layout, style, phase, transparent, AppSettings.animations(context));
        activity(canvas, context, layout, style, transparent);
        frameEdge(canvas, layout, style, transparent, radius);
        return bitmap;
    }

    private static float shapeRadius(WidgetLayout layout, int style) {
        if (style == STYLE_MINIMAL) return Math.min(layout.width, layout.height) * 0.49f;
        if (style == STYLE_COMPACT) return layout.height * 0.49f;
        return Math.min(layout.width, layout.height) * 0.13f;
    }

    private static void frameEdge(Canvas canvas, WidgetLayout layout, int style, boolean transparent, float radius) {
        Paint edge = paint();
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(1.1f);
        if (style == STYLE_COMPACT) {
            edge.setColor(transparent ? 0x778398AC : 0xDDFFFFFF);
        } else if (style == STYLE_MATERIAL) {
            edge.setColor(transparent ? 0x6670F2D0 : 0x4870F2D0);
        } else {
            edge.setColor(transparent ? 0x777DD3FC : 0x40FFFFFF);
        }
        if (style == STYLE_MINIMAL) {
            canvas.drawCircle(layout.width * 0.5f, layout.height * 0.5f, radius - 0.6f, edge);
            return;
        }
        canvas.drawRoundRect(new RectF(0.5f, 0.5f, layout.width - 0.5f, layout.height - 0.5f), radius, radius, edge);

        // Top specular bevel for glass depth.
        Paint highlight = paint();
        highlight.setShader(new LinearGradient(0f, 0f, layout.width, 0f,
                new int[] {0x00FFFFFF, style == STYLE_COMPACT ? 0xEEFFFFFF : 0x55FFFFFF, 0x00FFFFFF},
                null, Shader.TileMode.CLAMP));
        float inset = Math.min(radius, layout.width * 0.25f);
        canvas.drawRect(inset, 0.8f, layout.width - inset, 1.8f, highlight);
    }

    private static void background(Canvas canvas, WidgetLayout layout, int style, int phase,
                                   boolean transparent, boolean animations) {
        Paint p = paint();
        if (style == STYLE_MINIMAL) {
            p.setShader(new RadialGradient(layout.width * 0.5f, layout.height * 0.42f,
                    Math.max(layout.width, layout.height) * 0.88f,
                    transparent
                            ? new int[] {0xCC172947, 0xCA0A1324, 0xC404070E}
                            : new int[] {0xFF172947, 0xFF0A1324, 0xFF04070E},
                    new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        } else if (style == STYLE_MATERIAL) {
            p.setShader(new LinearGradient(0f, 0f, layout.width, layout.height,
                    transparent ? new int[] {0xCC0A251E, 0xC8051317, 0xC8030A0E}
                            : new int[] {0xFF0A251E, 0xFF051317, 0xFF030A0E},
                    new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        } else if (style == STYLE_COMPACT) {
            p.setShader(new LinearGradient(0f, 0f, layout.width, layout.height,
                    transparent ? 0xD8FAFDFF : 0xFFFAFDFF,
                    transparent ? 0xCCE0ECF7 : 0xFFE0ECF7, Shader.TileMode.CLAMP));
        } else {
            int[] colors = transparent
                    ? new int[] {0xCC060D1E, 0xCC101A42, 0xCC1E163B}
                    : new int[] {0xFF060D1E, 0xFF101A42, 0xFF1E163B};
            p.setShader(new LinearGradient(0f, 0f, layout.width, layout.height,
                    colors, new float[] {0f, 0.58f, 1f}, Shader.TileMode.CLAMP));
        }
        canvas.drawRect(0f, 0f, layout.width, layout.height, p);
        p.setShader(null);

        if (style == STYLE_CHROMATIC) {
            // Dual ambient aurora highlights.
            p.setShader(new RadialGradient(layout.width * 0.18f, layout.height * 0.12f,
                    Math.max(layout.width, layout.height) * 0.45f,
                    0x2A4DE4FF, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, layout.width, layout.height, p);
            p.setShader(new RadialGradient(layout.width * 0.85f, layout.height * 0.85f,
                    Math.max(layout.width, layout.height) * 0.45f,
                    0x22A78BFA, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, layout.width, layout.height, p);
            p.setShader(null);
            // Crisp horizon line right above the activity glass card.
            p.setShader(new LinearGradient(layout.padding, 0f, layout.width - layout.padding, 0f,
                    new int[] {0x004DE4FF, 0x884DE4FF, 0x66A78BFA, 0x00A78BFA},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRect(layout.padding, layout.contentTop - 4f,
                    layout.width - layout.padding, layout.contentTop - 3f, p);
            p.setShader(null);
        } else if (style == STYLE_COMPACT) {
            p.setShader(new RadialGradient(layout.width * 0.2f, 0f,
                    Math.max(layout.width, layout.height) * 0.52f,
                    0x344FD1C5, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, layout.width, layout.height, p);
            p.setShader(null);
        } else if (style == STYLE_MINIMAL) {
            orbitalTrack(canvas, layout, phase, animations, transparent);
        } else if (style == STYLE_MATERIAL) {
            p.setColor(transparent ? 0x1670FFB1 : 0x1070FFB1);
            p.setStrokeWidth(0.55f);
            float step = Math.max(12f, layout.width / 22f);
            for (float x = 0f; x <= layout.width; x += step) canvas.drawLine(x, 0f, x, layout.height, p);
            for (float y = 0f; y <= layout.height; y += step) canvas.drawLine(0f, y, layout.width, y, p);
            p.setShader(new LinearGradient(layout.padding, 0f, layout.width - layout.padding, 0f,
                    new int[] {0x0070FFB1, 0x9970FFB1, 0x0070FFB1}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(layout.padding, layout.contentTop - 5f,
                    layout.width - layout.padding, layout.contentTop - 4f, p);
            p.setShader(null);
        }
    }

    /** Precision concentric orbital tracks and cardinal markers for the 2×2 pulse widget. */
    private static void orbitalTrack(Canvas canvas, WidgetLayout layout, int phase,
                                     boolean animations, boolean transparent) {
        float cx = layout.width * 0.5f;
        float cy = layout.height * 0.5f;
        float outer = Math.min(layout.width, layout.height) * 0.44f;
        float inner = outer * 0.87f;

        Paint track = paint();
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(1.2f);
        track.setColor(transparent ? 0x28FFFFFF : 0x1EFFFFFF);
        canvas.drawCircle(cx, cy, outer, track);

        track.setStrokeWidth(0.75f);
        track.setColor(transparent ? 0x247DD3FC : 0x187DD3FC);
        canvas.drawCircle(cx, cy, inner, track);

        // Four subtle cardinal ticks around the dial.
        Paint tick = paint();
        tick.setColor(transparent ? 0x887DD3FC : 0x667DD3FC);
        for (int deg = 0; deg < 360; deg += 90) {
            double rad = Math.toRadians(deg);
            float tx = cx + (float) Math.cos(rad) * outer;
            float ty = cy + (float) Math.sin(rad) * outer;
            canvas.drawCircle(tx, ty, 1.5f, tick);
        }

        if (!animations) {
            float start = phase == 1 ? -30f : -66f;
            Paint arc = paint();
            arc.setStyle(Paint.Style.STROKE);
            arc.setStrokeWidth(1.6f);
            arc.setStrokeCap(Paint.Cap.ROUND);
            arc.setColor(0xAA7DD3FC);
            canvas.drawArc(new RectF(cx - outer, cy - outer, cx + outer, cy + outer), start, 34f, false, arc);
        }
    }

    private static void activity(Canvas canvas, Context context, WidgetLayout layout, int style, boolean transparent) {
        boolean signedIn = AppSettings.isLoggedIn(context);
        boolean showCounters = AppSettings.showCounters(context);

        if (style == STYLE_MINIMAL) {
            minimalBadge(canvas, context, layout, signedIn, showCounters, transparent);
            return;
        }
        if (style == STYLE_COMPACT) {
            // Single-row 4x1 pill: live clock on left, quick actions on right.
            return;
        }

        float x = layout.padding;
        float y = layout.contentTop;
        float width = layout.width - 2f * x;
        float height = layout.contentHeight;
        if (style == STYLE_CHROMATIC) height = Math.max(22f, height - 42f);
        if (style == STYLE_MATERIAL) height = Math.max(28f, height - 52f);

        RectF card = new RectF(x, y, x + width, y + height);
        Paint p = paint();
        p.setColor(style == STYLE_COMPACT
                ? (transparent ? 0xB0FFFFFF : 0xD8FFFFFF)
                : style == STYLE_MATERIAL
                ? (transparent ? 0xCC0A1821 : 0xEC0D1B24)
                : (transparent ? 0x90091224 : 0xBA091224));
        canvas.drawRoundRect(card, 12f, 12f, p);

        // Glass card rim.
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(0.85f);
        p.setColor(style == STYLE_COMPACT ? 0x448398AC
                : style == STYLE_MATERIAL ? (transparent ? 0x6670F2D0 : 0x5070F2D0)
                : (transparent ? 0x447DD3FC : 0x337DD3FC));
        canvas.drawRoundRect(new RectF(x + 0.4f, y + 0.4f, x + width - 0.4f, y + height - 0.4f), 12f, 12f, p);
        p.setStyle(Paint.Style.FILL);

        if (style == STYLE_MATERIAL) {
            drawHudCorners(canvas, card, EMERALD);
        } else if (style == STYLE_COMPACT) {
            Paint accent = paint();
            accent.setColor(0xFF087F95);
            canvas.drawRoundRect(new RectF(x + 5f, y + 6f, x + 7.5f, y + height - 6f), 1.25f, 1.25f, accent);
        }

        x += style == STYLE_COMPACT ? 14f : 11f;
        width -= style == STYLE_COMPACT ? 24f : 22f;

        boolean banner = signedIn && AppSettings.bannerUntil(context) > System.currentTimeMillis();
        p.setTextSize(Math.min(13.5f, Math.max(10f, layout.dateSize)));
        int secondary = style == STYLE_COMPACT ? 0xFF526275
                : style == STYLE_MATERIAL ? 0xFFB5CEC2 : SECONDARY;
        int primary = style == STYLE_COMPACT ? 0xFF142234 : PRIMARY;

        if (banner) {
            String from = clean(AppSettings.latestFrom(context));
            if (from.isEmpty()) from = context.getString(R.string.preview_message);
            String text = bannerText(context);
            p.setColor(primary);
            if (height < 58f) {
                line(canvas, p, from + ": " + text, x, y + height * 0.5f - (p.ascent() + p.descent()) * 0.5f, width);
            } else {
                line(canvas, p, from, x, y + 9f - p.ascent(), width);
                p.setColor(secondary);
                line(canvas, p, text, x, y + height - 9f - p.descent(), width);
            }
        } else if (signedIn && showCounters) {
            if (style == STYLE_COMPACT) {
                metric(canvas, p, AppSettings.unread(context), "Mensajes", x, y, width, height, 0xFF087F95, style);
            } else {
                float column = (width - 14f) * 0.5f;
                metric(canvas, p, AppSettings.unread(context), "Mensajes", x, y, column, height, CYAN, style);
                metric(canvas, p, AppSettings.missed(context), "Llamadas", x + column + 14f, y, column, height, AMBER, style);
            }
        } else {
            p.setColor(style == STYLE_MATERIAL ? 0xFFE9FFF2 : secondary);
            if (style == STYLE_MATERIAL) {
                Paint dot = paint();
                dot.setColor(signedIn ? EMERALD : AMBER);
                canvas.drawCircle(x + 3f, y + height * 0.5f, 2.5f, dot);
                x += 10f;
                width = Math.max(1f, width - 10f);
            }
            line(canvas, p, context.getString(signedIn ? R.string.tap_to_open : R.string.widget_sign_in),
                    x, y + height * 0.5f - (p.ascent() + p.descent()) * 0.5f, width);
        }
    }

    /** Subtle status pill inside the 2×2 orbital ring when counters are active. */
    private static void minimalBadge(Canvas canvas, Context context, WidgetLayout layout,
                                     boolean signedIn, boolean showCounters, boolean transparent) {
        if (!signedIn || !showCounters || layout.height < 116) return;
        int unread = AppSettings.unread(context);
        int missed = AppSettings.missed(context);
        if (unread == 0 && missed == 0) return;

        String label = unread > 0
                ? (unread > 99 ? "99+ msj" : unread + " msj")
                : (missed > 99 ? "99+ llam." : missed + " llam.");
        int accentColor = unread > 0 ? CYAN : AMBER;

        Paint p = paint();
        p.setTextSize(Math.min(11.5f, Math.max(9.5f, layout.dateSize * 0.88f)));
        float textW = p.measureText(label);
        float pillW = Math.min(layout.width - 2f * layout.padding, textW + 22f);
        float pillH = 20f;
        float px = (layout.width - pillW) * 0.5f;
        float py = Math.min(layout.height - layout.padding - pillH, layout.contentTop + 2f);
        if (py < layout.clockBottom + 4f) return;

        Paint pill = paint();
        pill.setColor(transparent ? 0xAA0C1B33 : 0xCC0D1E38);
        canvas.drawRoundRect(new RectF(px, py, px + pillW, py + pillH), 10f, 10f, pill);

        pill.setStyle(Paint.Style.STROKE);
        pill.setStrokeWidth(0.8f);
        pill.setColor(0x557DD3FC);
        canvas.drawRoundRect(new RectF(px, py, px + pillW, py + pillH), 10f, 10f, pill);
        pill.setStyle(Paint.Style.FILL);

        pill.setColor(accentColor);
        canvas.drawCircle(px + 9f, py + pillH * 0.5f, 2.2f, pill);

        p.setColor(PRIMARY);
        line(canvas, p, label, px + 15f, py + pillH * 0.5f - (p.ascent() + p.descent()) * 0.5f, pillW - 20f);
    }

    private static void drawHudCorners(Canvas canvas, RectF rect, int color) {
        Paint corner = paint();
        corner.setStyle(Paint.Style.STROKE);
        corner.setStrokeWidth(1.4f);
        corner.setStrokeCap(Paint.Cap.ROUND);
        corner.setColor(color);
        float len = 7f;
        // Top-left & top-right subtle HUD corner brackets.
        canvas.drawLine(rect.left + 1f, rect.top + len, rect.left + 1f, rect.top + 1f, corner);
        canvas.drawLine(rect.left + 1f, rect.top + 1f, rect.left + len, rect.top + 1f, corner);
        canvas.drawLine(rect.right - len, rect.top + 1f, rect.right - 1f, rect.top + 1f, corner);
        canvas.drawLine(rect.right - 1f, rect.top + 1f, rect.right - 1f, rect.top + len, corner);
    }

    private static void metric(Canvas canvas, Paint p, int value, String label, float x, float y,
                               float width, float height, int color, int style) {
        String number = value > 99 ? "99+" : String.valueOf(value);
        int secondary = style == STYLE_COMPACT ? 0xFF526275 : SECONDARY;
        if (height < 56f) {
            Paint dot = paint();
            dot.setColor(color);
            float cy = y + height * 0.5f;
            canvas.drawCircle(x + 3f, cy, 2.6f, dot);
            String shortLabel = "Mensajes".equals(label) ? "msj" : "llam.";
            p.setColor(style == STYLE_COMPACT ? 0xFF142234 : PRIMARY);
            line(canvas, p, number + " " + shortLabel, x + 10f, cy - (p.ascent() + p.descent()) * 0.5f, width - 10f);
        } else {
            float labelSize = p.getTextSize();
            p.setColor(color);
            p.setTextSize(Math.min(25f, height * 0.40f));
            line(canvas, p, number, x, y + 8f - p.ascent(), width);
            p.setTextSize(labelSize);
            p.setColor(secondary);
            line(canvas, p, label, x, y + height - 8f - p.descent(), width);
        }
    }

    private static void line(Canvas canvas, Paint p, String value, float x, float baseline, float width) {
        String text = TextUtils.ellipsize(value, new TextPaint(p), Math.max(1f, width), TextUtils.TruncateAt.END).toString();
        canvas.drawText(text, x, baseline, p);
    }

    private static String bannerText(Context context) {
        String text = clean(AppSettings.latestText(context));
        if (!text.isEmpty()) return text;
        String type = AppSettings.latestType(context);
        return context.getString("audio".equals(type) ? R.string.preview_audio : "file".equals(type) ? R.string.preview_file : R.string.preview_message);
    }

    private static void display(Context context) {
        if (displayTypeface == null) {
            try {
                displayTypeface = Typeface.createFromAsset(context.getAssets(), "fonts/Manrope-ExtraBold.ttf");
            } catch (RuntimeException ignored) {
                displayTypeface = Typeface.create("sans-serif", Typeface.BOLD);
            }
        }
    }

    private static Paint paint() {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setSubpixelText(true);
        p.setTypeface(displayTypeface);
        return p;
    }

    private static String clean(String value) {
        return value == null ? "" : value.replace('\n', ' ').replace('\r', ' ').trim();
    }

    private static String capitalize(String value) {
        return value.isEmpty() ? value : value.substring(0, 1).toUpperCase(SPANISH) + value.substring(1);
    }
}
