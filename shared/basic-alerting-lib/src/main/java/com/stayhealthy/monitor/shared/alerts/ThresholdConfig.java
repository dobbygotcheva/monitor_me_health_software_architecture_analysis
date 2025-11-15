package com.stayhealthy.monitor.shared.alerts;

public record ThresholdConfig(double min, double max) {
    public boolean isWithinRange(double value) {
        return value >= min && value <= max;
    }
}

