package com.stayhealthy.monitor.temperature;

import com.stayhealthy.monitor.shared.alerts.AlertEvaluator;
import com.stayhealthy.monitor.shared.alerts.AlertNotifier;
import com.stayhealthy.monitor.shared.alerts.ThresholdConfig;
import com.stayhealthy.monitor.shared.events.EventBus;
import com.stayhealthy.monitor.shared.persistence.DocumentStoreClient;
import com.stayhealthy.monitor.shared.service.BasicVitalSignService;

public final class TemperatureMonitorService extends BasicVitalSignService {
    private static final ThresholdConfig TEMPERATURE_THRESHOLD = new ThresholdConfig(35.5, 38.0);

    public TemperatureMonitorService(DocumentStoreClient documentStoreClient,
                                     AlertEvaluator alertEvaluator,
                                     AlertNotifier alertNotifier,
                                     EventBus eventBus) {
        super("temperature-readings", documentStoreClient, TEMPERATURE_THRESHOLD, alertEvaluator, alertNotifier, eventBus);
    }
}

