package com.stayhealthy.monitor.shared.alerts;

import java.util.EnumSet;
import java.util.Set;

public record AlertPreference(
        String patientId,
        String clinicianContact,
        String nurseStationTopic,
        Set<NotificationChannel> channels
) {
    public AlertPreference {
        channels = channels == null || channels.isEmpty()
                ? EnumSet.noneOf(NotificationChannel.class)
                : EnumSet.copyOf(channels);
    }

    public boolean wantsChannel(NotificationChannel channel) {
        return channels.contains(channel);
    }
}

