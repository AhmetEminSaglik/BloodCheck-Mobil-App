package com.ahmeteminsaglik.ws.model.dto;

import java.time.LocalDateTime;

/**
 * Hasta listelerinde gosterilen ozet: sensor zamanlayicisi, siradaki olcum zamani (UTC)
 * ve toplam olcum sayisi (her olcum 4 degeri birlikte tasir, 1 olcum sayilir).
 */
public record PatientStatsDto(long patientId, int timerHours, int timerMinutes,
                              LocalDateTime nextMeasurementAt, long measurementCount) {
}
