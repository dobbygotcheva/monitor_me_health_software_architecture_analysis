package com.stayhealthy.monitor.bloodpressure;

import com.stayhealthy.monitor.shared.alerts.AlertEvaluator;
import com.stayhealthy.monitor.shared.alerts.AlertNotifier;
import com.stayhealthy.monitor.shared.alerts.ThresholdConfig;
import com.stayhealthy.monitor.shared.events.EventBus;
import com.stayhealthy.monitor.shared.persistence.DocumentStoreClient;
import com.stayhealthy.monitor.shared.service.BasicVitalSignService;

public final class BloodPressureMonitorService extends BasicVitalSignService {
    private static final ThresholdConfig BLOOD_PRESSURE_THRESHOLD = new ThresholdConfig(90, 140);

    public BloodPressureMonitorService(DocumentStoreClient documentStoreClient,
                                       AlertEvaluator alertEvaluator,
                                       AlertNotifier alertNotifier,
                                       EventBus eventBus) {
        super("blood-pressure-readings", documentStoreClient, BLOOD_PRESSURE_THRESHOLD, alertEvaluator, alertNotifier, eventBus);
    }
}

