package com.skyblockutils.dev;

import com.skyblockutils.ModFunctions;
import com.skyblockutils.utils.ClipboardUtils;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Measures how much CPU time SSU's features take. It can't see GPU time, such as the outlines of glowing players.
public final class PerfMeter {
    private static final long WINDOW_NS = 1_000_000_000L;

    // Averages over the last second, in microseconds
    public record Result(String name, double average) {
    }

    public record Report(int fps, List<Result> frame, List<Result> tick) {
        static final Report EMPTY = new Report(0, List.of(), List.of());

        public double frameTotal() {
            return total(frame);
        }

        public double tickTotal() {
            return total(tick);
        }

        private static double total(List<Result> results) {
            return results.stream().mapToDouble(Result::average).sum();
        }
    }

    private static final Map<String, long[]> frameTimes = new HashMap<>();
    private static final Map<String, long[]> tickTimes = new HashMap<>();
    private static boolean measuring = false;
    private static int frames = 0;
    private static int ticks = 0;
    private static long windowStart = 0;
    private static Report report = Report.EMPTY;

    private PerfMeter() {
    }

    public static void onFrame() {
        boolean enabled = DevFeature.PERF_METER.isEnabled();
        if (enabled != measuring) {
            measuring = enabled;
            report = Report.EMPTY;
            startWindow();
        }
        if (!measuring) return;
        if (System.nanoTime() - windowStart >= WINDOW_NS) {
            report = new Report(Minecraft.getInstance().getFps(), results(frameTimes, frames), results(tickTimes, ticks));
            startWindow();
        }
        frames++;
    }

    public static void onTick() {
        if (measuring) ticks++;
    }

    private static void startWindow() {
        frameTimes.clear();
        tickTimes.clear();
        frames = 0;
        ticks = 0;
        windowStart = System.nanoTime();
    }

    public static void frame(String name, Runnable task) {
        measure(frameTimes, name, task);
    }

    public static void tick(String name, Runnable task) {
        measure(tickTimes, name, task);
    }

    private static void measure(Map<String, long[]> times, String name, Runnable task) {
        if (!measuring) {
            task.run();
            return;
        }
        long start = System.nanoTime();
        try {
            task.run();
        } finally {
            times.computeIfAbsent(name, _ -> new long[1])[0] += System.nanoTime() - start;
        }
    }

    // For code that runs many times per frame, where a Runnable would cost too much. 0 means not measuring.
    public static long start() {
        return measuring ? System.nanoTime() : 0;
    }

    public static void stopFrame(String name, long start) {
        if (start != 0) frameTimes.computeIfAbsent(name, _ -> new long[1])[0] += System.nanoTime() - start;
    }

    private static List<Result> results(Map<String, long[]> times, int count) {
        List<Result> results = new ArrayList<>();
        times.forEach((name, total) -> results.add(new Result(name, total[0] / 1000.0 / Math.max(1, count))));
        results.sort(Comparator.comparingDouble(Result::average).reversed());
        return results;
    }

    public static Report report() {
        return report;
    }

    public static String format(double micros) {
        return micros >= 1000 ? String.format(Locale.ROOT, "%.2f ms", micros / 1000) : String.format(Locale.ROOT, "%.1f µs", micros);
    }

    public static void copy() {
        if (report == Report.EMPTY) {
            ModFunctions.sendSystemMessage("§cNothing measured yet, enable the meter with §e/ssu dev perf", false);
            return;
        }
        StringBuilder out = new StringBuilder("FPS: ").append(report.fps());
        append(out, "Per frame", report.frame(), report.frameTotal());
        append(out, "Per tick", report.tick(), report.tickTotal());
        ClipboardUtils.copyTextToClipboard(out.toString());
        ModFunctions.sendSystemMessage("§aCopied the performance results to your clipboard", false);
    }

    private static void append(StringBuilder out, String title, List<Result> results, double total) {
        out.append("\n\n").append(title).append(": ").append(format(total));
        for (Result result : results) out.append('\n').append(result.name()).append(": ").append(format(result.average()));
    }
}
