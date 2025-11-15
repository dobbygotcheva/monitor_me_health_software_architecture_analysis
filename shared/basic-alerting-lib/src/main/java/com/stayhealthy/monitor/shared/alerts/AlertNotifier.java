package com.stayhealthy.monitor.shared.alerts;

import java.util.Objects;

public final class AlertNotifier {

    public void notify(AlertPreference preference, AlertMessage message) {
        if (preference.wantsChannel(NotificationChannel.ASSIGNED_CLINICIAN)) {
            sendToClinician(preference.clinicianContact(), message);
        }
        if (preference.wantsChannel(NotificationChannel.NURSE_STATION)) {
            sendToNurseStation(preference.nurseStationTopic(), message);
        }
    }

    private void sendToClinician(String destination, AlertMessage message) {
        if (Objects.nonNull(destination)) {
            System.out.printf("[CLINICIAN %s] ALERT: %s%n", destination, message);
        }
    }

    private void sendToNurseStation(String destination, AlertMessage message) {
        if (Objects.nonNull(destination)) {
            System.out.printf("[NURSE STATION %s] ALERT: %s%n", destination, message);
        }
    }
}

