package com.stayhealthy.monitor.shared.events;

@FunctionalInterface
public interface EventSubscriber {
    void handle(Object event);
}

