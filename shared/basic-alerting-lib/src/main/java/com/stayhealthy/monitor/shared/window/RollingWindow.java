package com.stayhealthy.monitor.shared.window;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

public final class RollingWindow<T> {
    private final Duration retention;
    private final Deque<TimedValue<T>> values = new ArrayDeque<>();

    public RollingWindow(Duration retention) {
        this.retention = retention;
    }

    public void add(T value, Instant timestamp) {
        values.addLast(new TimedValue<>(value, timestamp));
        trim(timestamp);
    }

    public List<T> snapshot() {
        return values.stream().map(TimedValue::value).collect(Collectors.toList());
    }

    private void trim(Instant now) {
        while (!values.isEmpty() && values.getFirst().timestamp().plus(retention).isBefore(now)) {
            values.removeFirst();
        }
    }

    private record TimedValue<T>(T value, Instant timestamp) { }
}

