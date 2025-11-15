package com.stayhealthy.monitor.heartrate;

import com.stayhealthy.monitor.shared.VitalSignReading;
import com.stayhealthy.monitor.shared.VitalSignType;
import com.stayhealthy.monitor.shared.alerts.AlertEvaluator;
import com.stayhealthy.monitor.shared.alerts.AlertNotifier;
import com.stayhealthy.monitor.shared.alerts.AlertPreference;
import com.stayhealthy.monitor.shared.alerts.NotificationChannel;
import com.stayhealthy.monitor.shared.events.EventBus;
import com.stayhealthy.monitor.shared.events.EventSubscriber;
import com.stayhealthy.monitor.shared.events.InMemoryEventBus;
import com.stayhealthy.monitor.shared.events.VitalSignThresholdBreached;
import com.stayhealthy.monitor.shared.persistence.DocumentStoreClient;
import com.stayhealthy.monitor.shared.persistence.InMemoryDocumentStoreClient;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Random;
import java.util.stream.IntStream;

public final class HeartRateServiceApp {
    public static void main(String[] args) {
        DocumentStoreClient documentStoreClient = new InMemoryDocumentStoreClient();
        EventBus eventBus = new InMemoryEventBus();
        registerDemoSubscriber(eventBus);

        HeartRateMonitorService service = new HeartRateMonitorService(
                documentStoreClient,
                new AlertEvaluator(),
                new AlertNotifier(),
                eventBus
        );

        AlertPreference preference = new AlertPreference(
                "patient-001",
                "nurse.alex",
                "nurse-station-3",
                EnumSet.of(NotificationChannel.ASSIGNED_CLINICIAN, NotificationChannel.NURSE_STATION)
        );

        Random random = new Random();
        IntStream.range(0, 10).forEach(iteration -> {
            double value = 60 + random.nextGaussian() * 10;
            // Force an out-of-range reading to showcase alerts
            if (iteration == 8) {
                value = 140;
            }
            service.ingest(new VitalSignReading(
                    preference.patientId(),
                    VitalSignType.HEART_RATE,
                    value,
                    Instant.now().plusSeconds(iteration)
            ), preference);
        });
    }

    private static void registerDemoSubscriber(EventBus eventBus) {
        EventSubscriber subscriber = event -> {
            if (event instanceof VitalSignThresholdBreached breached) {
                System.out.printf("[EVENT BUS] %s%n", breached.alertMessage());
            }
        };
        eventBus.subscribe(subscriber);
    }
}

