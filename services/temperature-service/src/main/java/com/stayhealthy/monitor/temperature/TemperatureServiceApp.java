package com.stayhealthy.monitor.temperature;

import com.stayhealthy.monitor.shared.VitalSignReading;
import com.stayhealthy.monitor.shared.VitalSignType;
import com.stayhealthy.monitor.shared.alerts.AlertEvaluator;
import com.stayhealthy.monitor.shared.alerts.AlertNotifier;
import com.stayhealthy.monitor.shared.alerts.AlertPreference;
import com.stayhealthy.monitor.shared.alerts.NotificationChannel;
import com.stayhealthy.monitor.shared.events.EventBus;
import com.stayhealthy.monitor.shared.events.InMemoryEventBus;
import com.stayhealthy.monitor.shared.persistence.DocumentStoreClient;
import com.stayhealthy.monitor.shared.persistence.InMemoryDocumentStoreClient;

import java.time.Instant;
import java.util.EnumSet;

public final class TemperatureServiceApp {
    public static void main(String[] args) {
        DocumentStoreClient documentStoreClient = new InMemoryDocumentStoreClient();
        EventBus eventBus = new InMemoryEventBus();

        TemperatureMonitorService service = new TemperatureMonitorService(
                documentStoreClient,
                new AlertEvaluator(),
                new AlertNotifier(),
                eventBus
        );

        AlertPreference preference = new AlertPreference(
                "patient-003",
                null,
                "nurse-station-1",
                EnumSet.of(NotificationChannel.NURSE_STATION)
        );

        Instant base = Instant.now();
        for (int iteration = 0; iteration < 3; iteration++) {
            double temperature = iteration == 1 ? 38.5 : 37.0;
            service.ingest(new VitalSignReading(
                    preference.patientId(),
                    VitalSignType.BODY_TEMPERATURE,
                    temperature,
                    base.plusSeconds(300L * iteration)
            ), preference);
        }
    }
}

