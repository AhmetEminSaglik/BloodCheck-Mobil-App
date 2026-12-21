package com.ahmeteminsaglik.ws.business.concretes.sensor;

import com.ahmeteminsaglik.ws.business.concretes.database.DatabaseResetState;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.business.abstracts.timer.PatientTimerService;
import com.ahmeteminsaglik.ws.model.bloodresult.BloodResult;
import com.ahmeteminsaglik.ws.model.timer.PatientTimer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SensorSimulatorTest {
    private final PatientTimerService timerService = mock(PatientTimerService.class);
    private final BloodResultService bloodResultService = mock(BloodResultService.class);
    private final SensorSimulator simulator = new SensorSimulator(timerService, bloodResultService, new Random(42), new DatabaseResetState());

    @Test
    void createsMeasurementWhenNoResultInSensorInterval() {
        PatientTimer timer = timer(7, 0, 2); // 2 dakikada bir
        when(timerService.findAll()).thenReturn(List.of(timer));
        when(bloodResultService.findAllByPatientIdInLastMinutes(7, 2)).thenReturn(List.of());

        simulator.generateDueMeasurements();

        ArgumentCaptor<BloodResult> captor = ArgumentCaptor.forClass(BloodResult.class);
        verify(bloodResultService).saveAndAssess(captor.capture());
        BloodResult saved = captor.getValue();
        assertEquals(7, saved.getPatientId());
        assertTrue(saved.getBloodSugar() >= 20 && saved.getBloodSugar() <= 100);
    }

    @Test
    void skipsWhenAMeasurementExistsInSensorInterval() {
        PatientTimer timer = timer(8, 1, 0); // saatte bir
        when(timerService.findAll()).thenReturn(List.of(timer));
        when(bloodResultService.findAllByPatientIdInLastMinutes(8, 60)).thenReturn(List.of(new BloodResult()));

        simulator.generateDueMeasurements();

        verify(bloodResultService, never()).saveAndAssess(any());
    }

    @Test
    void oneFailingPatientDoesNotStopOthers() {
        when(timerService.findAll()).thenReturn(List.of(timer(1, 0, 5), timer(2, 0, 5)));
        when(bloodResultService.findAllByPatientIdInLastMinutes(anyLong(), anyInt())).thenReturn(List.of());
        when(bloodResultService.saveAndAssess(any()))
                .thenThrow(new RuntimeException("db down"))
                .thenReturn(new BloodResult());

        simulator.generateDueMeasurements();

        verify(bloodResultService, times(2)).saveAndAssess(any());
    }

    @Test
    void zeroIntervalIsTreatedAsOneMinute() {
        assertEquals(1, SensorSimulator.intervalMinutes(timer(1, 0, 0)));
        assertEquals(90, SensorSimulator.intervalMinutes(timer(1, 1, 30)));
    }

    private static PatientTimer timer(long patientId, int hours, int minutes) {
        PatientTimer timer = new PatientTimer();
        timer.setPatientId(patientId);
        timer.setHours(hours);
        timer.setMinutes(minutes);
        return timer;
    }
}
