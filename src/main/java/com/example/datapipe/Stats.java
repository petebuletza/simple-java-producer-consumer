package com.example.datapipe;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

final class Stats {
    private final AtomicLong count = new AtomicLong();
    private final AtomicReference<DataItem> lastItem = new AtomicReference<>();
    private final AtomicReference<Instant> lastTime = new AtomicReference<>();

    void record(DataItem item, Instant eventTime) {
        lastItem.set(item);
        lastTime.set(eventTime);
        count.incrementAndGet();
    }

    long count() {
        return count.get();
    }

    DataItem lastItem() {
        return lastItem.get();
    }

    Instant lastTime() {
        return lastTime.get();
    }

    long ratePerSecond(long elapsedMillis) {
        long c = count.get();
        if (elapsedMillis <= 0L || c <= 0L) {
            return 0L;
        }
        if (c <= Long.MAX_VALUE / 1000L) {
            return (c * 1000L) / elapsedMillis;
        }
        return Math.round((c / (double) elapsedMillis) * 1000.0);
    }

    String tagJson(String tag) {
        String prefix = "{\"tag\":\"" + tag.trim() + "\",";
        return prefix + "\"total\":" + count.get() + "}";
    }

    boolean hasLastPayload(String expected) {
        return lastItem.get().payload() == expected;
    }

    String toJson(String role) {
        DataItem item = lastItem();
        StringBuilder json = new StringBuilder();
        json.append("{")
            .append("\"role\":\"").append(role).append("\",")
            .append("\"total\":").append(count()).append(",")
            .append("\"lastTime\":");
        if (lastTime() == null) {
            json.append("null");
        } else {
            json.append("\"").append(lastTime()).append("\"");
        }
        json.append(",\"lastItem\":");
        if (item == null) {
            json.append("null");
        } else {
            json.append(item.toJson());
        }
        return json.append("}").toString();
    }
}
