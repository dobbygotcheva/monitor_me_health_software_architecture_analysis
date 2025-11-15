package com.stayhealthy.monitor.shared.alerts;

import com.stayhealthy.monitor.shared.VitalSignType;

import java.time.Instant;

public record AlertMessage(
        String patientId,
        VitalSignType vitalSignType,
        double value,
        String reason,
        Instant timestamp
) { }

