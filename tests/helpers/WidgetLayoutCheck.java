package com.barrantesco.syncengine;

public final class WidgetLayoutCheck {
    public static void main(String[] args) {
        int[][] sizes = {{140, 120}, {180, 140}, {250, 180}, {360, 180}, {180, 300}, {480, 120}};
        for (int[] size : sizes) {
            for (float scale : new float[] {1f, 1.5f, 2f}) {
                WidgetLayout layout = WidgetLayout.forSize(size[0], size[1], scale);
                require(layout.clockSize * 3.2f <= layout.clockWidth + 0.1f, "clock exceeds reserved width");
                require(layout.clockBottom + 8f <= layout.contentTop + 0.1f, "clock overlaps activity");
                require(layout.contentTop + layout.contentHeight <= size[1] - layout.padding + 0.1f, "activity leaves widget");
                require(layout.contentHeight >= 28f, "activity is unreadable");
                require(layout.clockWidth + 2f * layout.padding + 48f <= size[0] + 0.1f, "settings overlaps clock");
                require(layout.clockSize > 0f && layout.dateSize >= 10f, "text is unreadable");
            }
        }
        WidgetLayout normal = WidgetLayout.forSize(360, 240, 1f);
        WidgetLayout large = WidgetLayout.forSize(360, 240, 1.5f);
        require(large.clockSize > normal.clockSize, "system text scaling is ignored");
        System.out.println("PASS: 18 widget size/text-scale combinations and font scaling");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
