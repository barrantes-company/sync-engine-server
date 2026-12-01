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
        float radius = Math.min(layout.width, layout.height) * 0.12f;
        Path clip = new Path();
        clip.addRoundRect(new RectF(0f, 0f, layout.width, layout.height), radius, radius, Path.Direction.CW);
        canvas.clipPath(clip);
        background(canvas, layout, style, phase, transparent, AppSettings.animations(context));
        activity(canvas, context, layout, style, transparent);
        Paint edge = paint();
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(1f);
        edge.setColor(transparent ? (style == STYLE_COMPACT ? 0x668398AC : 0x667DD3FC) : 0x30FFFFFF);
        canvas.drawRoundRect(new RectF(0.5f, 0.5f, layout.width - 0.5f, layout.height - 0.5f), radius, radius, edge);
        return bitmap;
    }

    private static void background(Canvas canvas, WidgetLayout layout, int style, int phase,
                                   boolean transparent, boolean animations) {
        Paint p = paint();
        if (style == STYLE_MINIMAL) {
            p.setShader(new RadialGradient(layout.width * 0.5f, layout.height * 0.4f,
                    Math.max(layout.width, layout.height) * 0.85f,
                    transparent
                            ? new int[] {0xE015263F, 0xDC0A1424, 0xD804060D}
                            : new int[] {0xFF15263F, 0xFF0A1424, 0xFF04060D},
                    new float[] {0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        } else if (style == STYLE_MATERIAL) {
            p.setShader(new LinearGradient(0f, 0f, layout.width, layout.height,
                    transparent ? 0xE20A261E : 0xFF0A261E,
                    transparent ? 0xDE040D10 : 0xFF040D10, Shader.TileMode.CLAMP));
        } else if (style == STYLE_COMPACT) {
            p.setShader(new LinearGradient(0f, 0f, layout.width, layout.height,
                    transparent ? 0xEAF8FBFF : 0xFFF8FBFF,
                    transparent ? 0xE0DCE8F2 : 0xFFDCE8F2, Shader.TileMode.CLAMP));
        } else {
            int[] colors = transparent
                    ? new int[] {0xE2081226, 0xE0151B46, 0xE021183C}
                    : new int[] {0xFF081226, 0xFF151B46, 0xFF21183C};
            p.setShader(new LinearGradient(0f, 0f, layout.width, layout.height,
                    colors, new float[] {0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        }
        canvas.drawRect(0f, 0f, layout.width, layout.height, p);
        p.setShader(null);
        if (style == STYLE_CHROMATIC || style == STYLE_COMPACT) {
            float x = layout.width * (animations && phase == 1 ? 0.78f : 0.22f);
            p.setShader(new RadialGradient(x, 0f, Math.max(layout.width, layout.height) * 0.48f,
                    style == STYLE_COMPACT ? 0x2E62E2CF : 0x334DE4FF, 0x00000000, Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, layout.width, layout.height, p);
            p.setShader(null);
        }
        if (style == STYLE_MINIMAL) {
            orbitalPulse(canvas, layout, phase, animations, transparent);
        }
        if (style == STYLE_MATERIAL) {
            p.setColor(transparent ? 0x1270FFB1 : 0x0C70FFB1);
            p.setStrokeWidth(0.55f);
            float step = Math.max(12f, layout.width / 24f);
            for (float x = 0f; x <= layout.width; x += step) canvas.drawLine(x, 0f, x, layout.height, p);
            for (float y = 0f; y <= layout.height; y += step) canvas.drawLine(0f, y, layout.width, y, p);
            float travel = Math.max(6f, Math.min(20f, layout.contentHeight * 0.30f));
            float y = layout.contentTop - 5f + (animations && phase == 1 ? travel : 0f);
            p.setShader(new LinearGradient(0f, y, layout.width, y,
                    new int[] {0x0070FFB1, 0x8870FFB1, 0x0070FFB1}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(layout.padding, y, layout.width - layout.padding, y + 1f, p);
            p.setShader(null);
        } else if (style == STYLE_CHROMATIC) {
            float x = layout.width * (animations && phase == 1 ? 0.54f : 0.12f);
            p.setShader(new LinearGradient(x, 0f, x + layout.width * 0.28f, 0f,
                    new int[] {0x004DE4FF, 0xFF4DE4FF, 0x0062E2CF}, null, Shader.TileMode.CLAMP));
            canvas.drawRect(x, 0f, x + layout.width * 0.28f, 1.4f, p);
            p.setShader(null);
        }
    }

    /** A short orbital arc advances between the two quiet frames of the 2×2 clock. */
    private static void orbitalPulse(Canvas canvas, WidgetLayout layout, int phase,
                                     boolean animations, boolean transparent) {
        float radius = Math.min(layout.width, layout.height) * 0.445f;
        float cx = layout.width * 0.5f;
        float cy = layout.height * 0.5f;
        float start = animations && phase == 1 ? -30f : -66f;
        float sweep = 28f;
        Paint arc = paint();
        arc.setStyle(Paint.Style.STROKE);
        arc.setStrokeWidth(1.4f);
        arc.setStrokeCap(Paint.Cap.ROUND);
        arc.setColor(transparent ? 0x887DD3FC : 0xAA7DD3FC);
        RectF orbit = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
        canvas.drawArc(orbit, start, sweep, false, arc);

        double angle = Math.toRadians(start + sweep);
        Paint node = paint();
        node.setColor(transparent ? 0xBBB8F2FF : 0xFFE0FAFF);
        canvas.drawCircle(cx + (float) Math.cos(angle) * radius,
                cy + (float) Math.sin(angle) * radius, 2.1f, node);
    }

    private static void activity(Canvas canvas, Context context, WidgetLayout layout, int style, boolean transparent) {
        if (style == STYLE_MINIMAL) return;
        float x = layout.padding;
        float y = layout.contentTop;
        float width = layout.width - 2f * x;
        float height = layout.contentHeight;
        if (style == STYLE_CHROMATIC) height = Math.max(20f, height - 36f);
        if (style == STYLE_MATERIAL) height = Math.max(26f, height - 48f);
        Paint p = paint();
        if (style != STYLE_MINIMAL) {
            p.setColor(style == STYLE_COMPACT
                    ? (transparent ? 0x99FFFFFF : 0xB8FFFFFF)
                    : style == STYLE_MATERIAL
                    ? (transparent ? 0xE20A1821 : 0xED101D28)
                    : (transparent ? 0x8809121F : 0xAA09121F));
            canvas.drawRoundRect(new RectF(x, y, x + width, y + height), 10f, 10f, p);
            if (style == STYLE_MATERIAL) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(0.8f);
                p.setColor(transparent ? 0x5A70F2D0 : 0x4770F2D0);
                canvas.drawRoundRect(new RectF(x + 0.5f, y + 0.5f,
                        x + width - 0.5f, y + height - 0.5f), 10f, 10f, p);
                p.setStyle(Paint.Style.FILL);
            }
        }
        x += 10f;
        width -= 20f;
        boolean signedIn = AppSettings.isLoggedIn(context);
        boolean banner = signedIn && AppSettings.bannerUntil(context) > System.currentTimeMillis();
        p.setTextSize(Math.min(14f, Math.max(10f, layout.dateSize)));
        int secondary = style == STYLE_COMPACT ? 0xFF526275
                : style == STYLE_MATERIAL ? 0xFFC9DAD3 : SECONDARY;
        if (banner && style != STYLE_MINIMAL) {
            String from = clean(AppSettings.latestFrom(context));
            if (from.isEmpty()) from = context.getString(R.string.preview_message);
            String text = bannerText(context);
            p.setColor(PRIMARY);
            if (height < 64f) {
                line(canvas, p, from + ": " + text, x, y + height * 0.5f - (p.ascent() + p.descent()) * 0.5f, width);
            } else {
                line(canvas, p, from, x, y + 10f - p.ascent(), width);
                p.setColor(secondary);
                line(canvas, p, text, x, y + height - 10f - p.descent(), width);
            }
        } else if (signedIn && AppSettings.showCounters(context)) {
            if (style == STYLE_COMPACT) {
                metric(canvas, p, AppSettings.unread(context), "Mensajes", x, y, width, height,
                        0xFF087F95, style);
            } else {
                float column = (width - 12f) * 0.5f;
                metric(canvas, p, AppSettings.unread(context), "Mensajes", x, y, column, height, CYAN, style);
                metric(canvas, p, AppSettings.missed(context), "Llamadas", x + column + 12f, y, column, height, AMBER, style);
            }
        } else {
            p.setColor(style == STYLE_MATERIAL ? 0xFFF0FAF5 : secondary);
            if (!signedIn && style == STYLE_MATERIAL) {
                Paint accent = paint();
                accent.setColor(0xFF70F2D0);
                canvas.drawRoundRect(new RectF(x - 6f, y + 4f, x - 3.5f,
                        y + height - 4f), 1.25f, 1.25f, accent);
            }
            line(canvas, p, context.getString(signedIn ? R.string.tap_to_open : R.string.widget_sign_in),
                    x, y + height * 0.5f - (p.ascent() + p.descent()) * 0.5f, width);
        }
    }

    private static void metric(Canvas canvas, Paint p, int value, String label, float x, float y,
                               float width, float height, int color, int style) {
        String number = value > 99 ? "99+" : String.valueOf(value);
        p.setColor(color);
        if (style == STYLE_MINIMAL && height >= 64f && width >= 48f) {
            float radius = Math.min(24f, (height - 24f) * 0.5f);
            float cx = x + width * 0.5f;
            float cy = y + radius + 2f;
            Paint surface = paint();
            surface.setColor(0x880A1424);
            canvas.drawCircle(cx, cy, radius, surface);
            surface.setStyle(Paint.Style.STROKE);
            surface.setStrokeWidth(1f);
            surface.setColor(color);
            canvas.drawCircle(cx, cy, radius, surface);
            float labelSize = p.getTextSize();
            p.setTextSize(18f);
            p.setTextAlign(Paint.Align.CENTER);
            line(canvas, p, number, cx, cy - (p.ascent() + p.descent()) * 0.5f, radius * 2f);
            p.setTextSize(labelSize);
            p.setColor(SECONDARY);
            line(canvas, p, label, cx, y + height - p.descent(), width);
            p.setTextAlign(Paint.Align.LEFT);
        } else if (height < 64f) {
            String shortLabel = "Mensajes".equals(label) ? "msj" : "llam.";
            line(canvas, p, number + " " + shortLabel, x, y + height * 0.5f - (p.ascent() + p.descent()) * 0.5f, width);
        } else {
            float labelSize = p.getTextSize();
            p.setTextSize(Math.min(26f, height * 0.40f));
            line(canvas, p, number, x, y + 8f - p.ascent(), width);
            p.setTextSize(labelSize);
            p.setColor(SECONDARY);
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
