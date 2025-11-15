package com.stayhealthy.monitor.shared.alerts;

import com.stayhealthy.monitor.shared.VitalSignReading;
import com.stayhealthy.monitor.shared.VitalSignType;

import java.time.Instant;
import java.util.Optional;

public final class AlertEvaluator {
    public Optional<AlertMessage> evaluate(VitalSignReading reading, ThresholdConfig config) {
        if (config.isWithinRange(reading.value())) {
            return Optional.empty();
        }
        String reason = reading.value() < config.min()
                ? "Reading below threshold"
                : "Reading above threshold";
        return Optional.of(new AlertMessage(
                reading.patientId(),
                reading.vitalSignType(),
                reading.value(),
                reason,
                Instant.now()
        ));
    }
}

