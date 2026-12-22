package com.skyblockutils.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

// Keeps values until the next client tick, or for a number of ticks, for things that are read every frame but rarely change.
// Only for static fields, and only on the main thread.
public final class TickCache<K, V> {
    private static final List<TickCache<?, ?>> ALL = new CopyOnWriteArrayList<>();

    private final int lifetime;
    private final Function<K, V> builder;
    private final Map<K, V> values = new HashMap<>();

    private int age = 0;

    public TickCache(Function<K, V> builder) {
        this(1, builder);
    }

    public TickCache(int lifetime, Function<K, V> builder) {
        this.lifetime = lifetime;
        this.builder = builder;
        ALL.add(this);
    }

    public static void nextTick() {
        for (TickCache<?, ?> cache : ALL) cache.tick();
    }

    private void tick() {
        if (++age < lifetime) return;
        age = 0;
        values.clear();
    }

    public V get(K key) {
        V value = values.get(key);
        if (value == null && !values.containsKey(key)) {
            value = builder.apply(key);
            values.put(key, value);
        }
        return value;
    }
}
