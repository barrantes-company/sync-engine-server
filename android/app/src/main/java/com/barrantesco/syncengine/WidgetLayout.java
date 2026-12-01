package com.barrantesco.syncengine;

final class WidgetLayout {
    final int width, height;
    final float padding, clockWidth, clockSize, dateSize, clockBottom, contentTop, contentHeight;

    private WidgetLayout(int width, int height, float fontScale) {
        this.width = width;
        this.height = height;
        padding = Math.min(16f, Math.min(width * 0.06f, height * 0.08f));
        float settingsReserve = width < 150f ? 0f : 48f;
        clockWidth = Math.max(1f, width - 2f * padding - settingsReserve);
        dateSize = Math.min(14f * Math.min(fontScale, 1.5f), Math.max(10f, clockWidth * 0.07f));
        float heightLimit = (height - 2f * padding - 28f - 8f - dateSize * 1.3f) / 1.2f;
        clockSize = Math.max(1f, Math.min(64f * fontScale, Math.min(clockWidth / 3.2f, heightLimit)));
        clockBottom = padding + clockSize * 1.2f + dateSize * 1.3f;
        contentTop = Math.min(height - padding - 28f, Math.max(clockBottom + 8f, height * 0.56f));
        contentHeight = height - padding - contentTop;
    }

    static WidgetLayout forSize(int width, int height, float fontScale) {
        return new WidgetLayout(Math.max(110, width), Math.max(90, height), fontScale);
    }
}
