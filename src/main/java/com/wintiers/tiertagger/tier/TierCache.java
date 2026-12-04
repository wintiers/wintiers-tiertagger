package com.wintiers.tiertagger.tier;

import com.wintiers.tiertagger.WinTiersTagger;
import com.wintiers.tiertagger.api.PlayerTiers;
import com.wintiers.tiertagger.api.WinTiersApi;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public final class TierCache {
    private static final long ENTRY_TTL_MS = TimeUnit.MINUTES.toMillis(10);
    private static final long FLUSH_INTERVAL_MS = 2_500;
    private static final long MAX_BACKOFF_MS = TimeUnit.MINUTES.toMillis(2);

    private final WinTiersApi api;
    private final Map<UUID, Entry> entries = new ConcurrentHashMap<>();
    private final Set<UUID> queued = ConcurrentHashMap.newKeySet();
    private final Set<UUID> inFlight = ConcurrentHashMap.newKeySet();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "WinTiers Tier Tagger");
        thread.setDaemon(true);
        return thread;
    });

    private volatile long backoffMs;
    private volatile long nextFlushAt;

    public TierCache(WinTiersApi api) {
        this.api = api;
        scheduler.scheduleWithFixedDelay(this::flush, FLUSH_INTERVAL_MS, FLUSH_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    public Optional<PlayerTiers> get(UUID uuid) {
        if (uuid.version() != 4) {
            return Optional.empty();
        }
        Entry entry = entries.get(uuid);
        if ((entry == null || entry.isExpired()) && !inFlight.contains(uuid)) {
            queued.add(uuid);
        }
        return entry == null ? Optional.empty() : Optional.ofNullable(entry.tiers());
    }

    public void put(UUID uuid, PlayerTiers tiers) {
        entries.put(uuid, new Entry(tiers, System.currentTimeMillis() + ENTRY_TTL_MS));
    }

    public void clear() {
        entries.clear();
        queued.clear();
    }

    private void flush() {
        try {
            sendQueued();
        } catch (RuntimeException e) {
            WinTiersTagger.LOGGER.warn("Tier lookup failed", e);
        }
    }

    private void sendQueued() {
        if (queued.isEmpty() || System.currentTimeMillis() < nextFlushAt) {
            return;
        }
        List<UUID> batch = new ArrayList<>(WinTiersApi.BATCH_LIMIT);
        Iterator<UUID> iterator = queued.iterator();
        while (iterator.hasNext() && batch.size() < WinTiersApi.BATCH_LIMIT) {
            batch.add(iterator.next());
            iterator.remove();
        }
        inFlight.addAll(batch);

        api.tiers(batch).whenComplete((found, error) -> {
            batch.forEach(inFlight::remove);
            if (error != null) {
                queued.addAll(batch);
                backoffMs = backoffMs == 0 ? 5_000 : Math.min(backoffMs * 2, MAX_BACKOFF_MS);
                nextFlushAt = System.currentTimeMillis() + backoffMs;
                WinTiersTagger.LOGGER.debug("Tier lookup failed, retrying in {} ms", backoffMs, error);
                return;
            }
            backoffMs = 0;
            long expiresAt = System.currentTimeMillis() + ENTRY_TTL_MS;
            for (UUID uuid : batch) {
                entries.put(uuid, new Entry(found.get(uuid), expiresAt));
            }
        });
    }

    private record Entry(PlayerTiers tiers, long expiresAt) {
        boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }
}
