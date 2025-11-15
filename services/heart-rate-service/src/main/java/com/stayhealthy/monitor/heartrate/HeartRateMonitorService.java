package com.stayhealthy.monitor.heartrate;

import com.stayhealthy.monitor.shared.alerts.AlertEvaluator;
import com.stayhealthy.monitor.shared.alerts.AlertNotifier;
import com.stayhealthy.monitor.shared.alerts.ThresholdConfig;
import com.stayhealthy.monitor.shared.events.EventBus;
import com.stayhealthy.monitor.shared.persistence.DocumentStoreClient;
import com.stayhealthy.monitor.shared.service.BasicVitalSignService;

public final class HeartRateMonitorService extends BasicVitalSignService {
    private static final ThresholdConfig HEART_RATE_THRESHOLD = new ThresholdConfig(45, 120);

    public HeartRateMonitorService(DocumentStoreClient documentStoreClient,
                                   AlertEvaluator alertEvaluator,
                                   AlertNotifier alertNotifier,
                                   EventBus eventBus) {
        super("heart-rate-readings", documentStoreClient, HEART_RATE_THRESHOLD, alertEvaluator, alertNotifier, eventBus);
    }
}

