package com.stayhealthy.monitor.shared.service;

import com.stayhealthy.monitor.shared.VitalSignReading;
import com.stayhealthy.monitor.shared.alerts.AlertEvaluator;
import com.stayhealthy.monitor.shared.alerts.AlertNotifier;
import com.stayhealthy.monitor.shared.alerts.AlertPreference;
import com.stayhealthy.monitor.shared.alerts.ThresholdConfig;
import com.stayhealthy.monitor.shared.events.EventBus;
import com.stayhealthy.monitor.shared.events.VitalSignThresholdBreached;
import com.stayhealthy.monitor.shared.persistence.DocumentStoreClient;
import com.stayhealthy.monitor.shared.window.RollingWindow;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class BasicVitalSignService {
    private final String collectionName;
    private final DocumentStoreClient documentStoreClient;
    private final ThresholdConfig thresholdConfig;
    private final AlertEvaluator alertEvaluator;
    private final AlertNotifier alertNotifier;
    private final EventBus eventBus;
    private final RollingWindow<VitalSignReading> window;

    protected BasicVitalSignService(String collectionName,
                                    DocumentStoreClient documentStoreClient,
                                    ThresholdConfig thresholdConfig,
                                    AlertEvaluator alertEvaluator,
                                    AlertNotifier alertNotifier,
                                    EventBus eventBus) {
        this.collectionName = collectionName;
        this.documentStoreClient = documentStoreClient;
        this.thresholdConfig = thresholdConfig;
        this.alertEvaluator = alertEvaluator;
        this.alertNotifier = alertNotifier;
        this.eventBus = eventBus;
        this.window = new RollingWindow<>(Duration.ofMinutes(5));
    }

    public void ingest(VitalSignReading reading, AlertPreference preference) {
        window.add(reading, reading.timestamp());
        persistSnapshot(reading.patientId(), reading.vitalSignType().name(), window.snapshot());
        alertEvaluator.evaluate(reading, thresholdConfig)
                .ifPresent(alert -> {
                    alertNotifier.notify(preference, alert);
                    eventBus.publish(new VitalSignThresholdBreached(alert));
                });
    }

    private void persistSnapshot(String patientId, String vitalSign, List<VitalSignReading> snapshot) {
        List<Map<String, Object>> readings = snapshot.stream()
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("timestamp", entry.timestamp().toString());
                    map.put("value", entry.value());
                    return map;
                })
                .collect(Collectors.toList());
        Map<String, Object> payload = new HashMap<>();
        payload.put("patientId", patientId);
        payload.put("vitalSign", vitalSign);
        payload.put("readings", readings);
        documentStoreClient.save(collectionName, patientId, payload);
    }
}

