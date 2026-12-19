package com.skyblockutils.features.mining;

import com.skyblockutils.utils.TabListUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommissionTab {
    private static final Pattern COMMISSION = Pattern.compile("^(?<name>[A-Za-z' ]+): (?<progress>\\d+(?:\\.\\d+)?%|DONE)$");
    private static final long REFRESH_MS = 1000;

    public record Commission(String name, boolean done) {
    }

    private static List<Commission> cached = List.of();
    private static long lastRefresh = 0;

    private CommissionTab() {
    }

    public static List<Commission> commissions() {
        long now = System.currentTimeMillis();
        if (now - lastRefresh >= REFRESH_MS) {
            lastRefresh = now;
            cached = parse();
        }
        return cached;
    }

    public static boolean hasActive(String keyword) {
        for (Commission commission : commissions()) {
            if (!commission.done() && commission.name().contains(keyword)) return true;
        }
        return false;
    }

    private static List<Commission> parse() {
        List<Commission> result = new ArrayList<>();
        for (String line : TabListUtils.section("Commissions:")) {
            Matcher matcher = COMMISSION.matcher(line);
            if (!matcher.matches()) continue;
            result.add(new Commission(matcher.group("name").trim(), matcher.group("progress").equals("DONE")));
        }
        return result;
    }

    public static void reset() {
        cached = List.of();
        lastRefresh = 0;
    }
}
