package com.stayhealthy.monitor.shared.events;

import com.stayhealthy.monitor.shared.alerts.AlertMessage;

public record VitalSignThresholdBreached(AlertMessage alertMessage) { }

