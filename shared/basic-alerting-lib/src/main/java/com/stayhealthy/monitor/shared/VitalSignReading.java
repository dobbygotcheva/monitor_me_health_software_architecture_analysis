package com.stayhealthy.monitor.shared;

import java.time.Instant;

public record VitalSignReading(
        String patientId,
        VitalSignType vitalSignType,
        double value,
        Instant timestamp
) { }

