package com.stayhealthy.monitor.shared.events;

public interface EventBus {
    void publish(Object event);
    void subscribe(EventSubscriber subscriber);
}

