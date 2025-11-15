package com.stayhealthy.monitor.bloodpressure;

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

public final class BloodPressureServiceApp {
    public static void main(String[] args) {
        DocumentStoreClient documentStoreClient = new InMemoryDocumentStoreClient();
        EventBus eventBus = new InMemoryEventBus();

        BloodPressureMonitorService service = new BloodPressureMonitorService(
                documentStoreClient,
                new AlertEvaluator(),
                new AlertNotifier(),
                eventBus
        );

        AlertPreference preference = new AlertPreference(
                "patient-002",
                "doctor.maria",
                "nurse-station-2",
                EnumSet.of(NotificationChannel.ASSIGNED_CLINICIAN)
        );

        Instant base = Instant.now();
        for (int iteration = 0; iteration < 3; iteration++) {
            double systolic = iteration == 2 ? 160 : 120;
            service.ingest(new VitalSignReading(
                    preference.patientId(),
                    VitalSignType.BLOOD_PRESSURE_SYSTOLIC,
                    systolic,
                    base.plusSeconds(300L * iteration)
            ), preference);
        }
    }
}

