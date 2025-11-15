package com.stayhealthy.monitor.shared.events;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryEventBus implements EventBus {
    private final List<EventSubscriber> subscribers = new CopyOnWriteArrayList<>();

    @Override
    public void publish(Object event) {
        subscribers.forEach(subscriber -> subscriber.handle(event));
    }

    @Override
    public void subscribe(EventSubscriber subscriber) {
        subscribers.add(subscriber);
    }
}

