package com.skyblockutils.dev;

import com.skyblockutils.features.hud.layout.HudContext;
import com.skyblockutils.features.hud.layout.HudElement;
import com.skyblockutils.features.hud.layout.HudLayoutEntry;
import com.skyblockutils.utils.ModStyle;
import com.skyblockutils.utils.TickCache;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public final class PerfHud {
    private static final int PADDING = 5;
    private static final int COLUMN_GAP = 10;
    private static final int LINE_GAP = 1;
    private static final int CORNER_RADIUS = 5;
    private static final int MIN_WIDTH = 130;
    private static final int MAX_ROWS = 8;

    private record Row(String name, String value, int nameColor) {
    }

    private static final TickCache<Boolean, List<Row>> ROWS = new TickCache<>(_ -> buildRows());

    public static final HudElement ELEMENT = new HudElement("perf_hud", "Performance Meter") {
        @Override
        public HudLayoutEntry defaultLayout() {
            return new HudLayoutEntry(HudLayoutEntry.Anchor.START, HudLayoutEntry.Anchor.END, 0, 0, 1f);
        }

        @Override
        public int autoWidth(boolean preview) {
            Minecraft mc = Minecraft.getInstance();
            int width = MIN_WIDTH;
            for (Row row : rows()) width = Math.max(width, mc.font.width(row.name()) + COLUMN_GAP + mc.font.width(row.value()) + PADDING * 2);
            return width;
        }

        @Override
        public int height(int width, boolean preview) {
            return PADDING * 2 + rows().size() * (Minecraft.getInstance().font.lineHeight + LINE_GAP) - LINE_GAP;
        }

        @Override
        public boolean isEnabled() {
            return DevFeature.PERF_METER.isEnabled();
        }

        @Override
        public boolean isActive() {
            return false;
        }

        @Override
        public void render(HudContext ctx) {
            ctx.panel(0, 0, ctx.width, ctx.height, CORNER_RADIUS, ModStyle.COLOR_BACKGROUND, 0xFF000000 | ModStyle.main());
            int y = PADDING;
            for (Row row : rows()) {
                ctx.text(row.name(), PADDING, y, row.nameColor(), true);
                ctx.text(row.value(), ctx.width - PADDING - ctx.font.width(row.value()), y, ModStyle.COLOR_TITLE, true);
                y += ctx.font.lineHeight + LINE_GAP;
            }
        }
    };

    private PerfHud() {
    }

    private static List<Row> rows() {
        return ROWS.get(true);
    }

    private static List<Row> buildRows() {
        PerfMeter.Report report = PerfMeter.report();
        List<Row> rows = new ArrayList<>();
        addSection(rows, "Per frame", report.frame(), report.frameTotal());
        addSection(rows, "Per tick", report.tick(), report.tickTotal());
        return rows;
    }

    private static void addSection(List<Row> rows, String title, List<PerfMeter.Result> results, double total) {
        rows.add(new Row(title, PerfMeter.format(total), 0xFF000000 | ModStyle.main()));
        for (PerfMeter.Result result : results.subList(0, Math.min(MAX_ROWS, results.size()))) {
            rows.add(new Row(result.name(), PerfMeter.format(result.average()), ModStyle.COLOR_SUBTITLE));
        }
    }
}
