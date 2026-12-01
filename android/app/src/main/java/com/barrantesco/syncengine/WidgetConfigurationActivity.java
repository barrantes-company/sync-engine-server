package com.barrantesco.syncengine;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/** Configura la superficie sólida o transparente de una instancia concreta. */
public final class WidgetConfigurationActivity extends Activity {
    private int widgetId = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setResult(RESULT_CANCELED);
        widgetId = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }
        setContentView(content());
    }

    private LinearLayout content() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(24), dp(36), dp(24), dp(24));
        page.setBackgroundColor(getColor(R.color.widget_config_background));

        TextView eyebrow = text(getString(R.string.widget_config_eyebrow), 12,
                R.color.widget_config_accent);
        eyebrow.setLetterSpacing(0.14f);
        page.addView(eyebrow, matchWrap());

        TextView title = text(getString(R.string.widget_config_title), 28,
                R.color.widget_text);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, dp(8), 0, dp(8));
        page.addView(title, matchWrap());

        TextView description = text(getString(R.string.widget_config_description), 14,
                R.color.widget_text_secondary);
        description.setPadding(0, 0, 0, dp(24));
        page.addView(description, matchWrap());

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));
        card.setBackground(roundBox(getColor(R.color.widget_config_surface), 0xFF223347, dp(18)));

        Switch transparent = new Switch(this);
        transparent.setText(R.string.widget_config_transparent);
        transparent.setTextColor(getColor(R.color.widget_text));
        transparent.setTextSize(16);
        transparent.setChecked(AppSettings.widgetTransparent(this, widgetId));
        transparent.setThumbTintList(android.content.res.ColorStateList.valueOf(
                getColor(R.color.widget_config_accent)));
        transparent.setPadding(0, dp(4), 0, dp(8));
        card.addView(transparent, matchWrap());

        TextView hint = text(getString(R.string.widget_config_hint), 12,
                R.color.widget_text_secondary);
        hint.setPadding(0, dp(4), 0, 0);
        card.addView(hint, matchWrap());
        page.addView(card, matchWrap());

        Button save = new Button(this);
        save.setText(R.string.widget_config_save);
        save.setAllCaps(false);
        save.setTextSize(15);
        save.setTypeface(null, android.graphics.Typeface.BOLD);
        save.setTextColor(getColor(R.color.widget_config_button_text));
        save.setBackground(roundBox(getColor(R.color.widget_config_accent), 0, dp(14)));
        save.setPadding(dp(16), dp(14), dp(16), dp(14));
        save.setOnClickListener(view -> save(transparent.isChecked()));
        LinearLayout.LayoutParams saveParams = matchWrap();
        saveParams.topMargin = dp(24);
        page.addView(save, saveParams);
        return page;
    }

    private void save(boolean transparent) {
        AppSettings.setWidgetTransparent(this, widgetId, transparent);
        AppWidgetManager manager = AppWidgetManager.getInstance(this);
        SyncWidgetProvider.updateWidget(this, manager, widgetId);
        Intent result = new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        setResult(RESULT_OK, result);
        finish();
    }

    private GradientDrawable roundBox(int fill, int stroke, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(radius);
        if (stroke != 0) shape.setStroke(dp(1), stroke);
        return shape;
    }

    private TextView text(String value, int size, int colorResource) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(getColor(colorResource));
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
