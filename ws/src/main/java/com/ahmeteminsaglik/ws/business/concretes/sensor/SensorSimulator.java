package com.ahmeteminsaglik.ws.business.concretes.sensor;

import com.ahmeteminsaglik.ws.business.concretes.database.DatabaseResetState;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.business.abstracts.timer.PatientTimerService;
import com.ahmeteminsaglik.ws.model.bloodresult.BloodResult;
import com.ahmeteminsaglik.ws.model.timer.PatientTimer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Random;

/**
 * Gercek sensor yerine sahte olcum ureten simulator. Her hastanin sensor suresi
 * {@link PatientTimer} (saat + dakika) ile belirlenir; son olcumun uzerinden bu sure
 * gectiyse yeni bir olcum kaydedilir ve normal akistaki gibi degerlendirilir (anormalse bildirim gider).
 * Sadece {@code app.sensor-simulator.enabled=true} ise calisir.
 */
@Component
@ConditionalOnProperty(name = "app.sensor-simulator.enabled", havingValue = "true")
public class SensorSimulator {
    private static final Logger log = LoggerFactory.getLogger(SensorSimulator.class);
    // InitialDataLoader'daki demo verisiyle ayni aralik (20-100); bazi degerler normal disina cikar.
    private static final int MIN_VALUE = 20;
    private static final int VALUE_RANGE = 81;

    private final PatientTimerService timerService;
    private final BloodResultService bloodResultService;
    private final Random random;
    private final DatabaseResetState resetState;

    @Autowired
    public SensorSimulator(PatientTimerService timerService, BloodResultService bloodResultService, DatabaseResetState resetState) {
        this(timerService, bloodResultService, new Random(), resetState);
    }

    SensorSimulator(PatientTimerService timerService, BloodResultService bloodResultService, Random random, DatabaseResetState resetState) {
        this.resetState = resetState;
        this.timerService = timerService;
        this.bloodResultService = bloodResultService;
        this.random = random;
    }

    @Scheduled(fixedDelayString = "${app.sensor-simulator.check-interval-ms:60000}",
            initialDelayString = "${app.sensor-simulator.initial-delay-ms:60000}")
    public void generateDueMeasurements() {
        // Veritabani sifirlanirken olcum uretilmez; tablolar o an bos/yarim olabilir.
        if (resetState.isInProgress()) {
            return;
        }
        int created = 0;
        for (PatientTimer timer : timerService.findAll()) {
            try {
                if (isMeasurementDue(timer)) {
                    bloodResultService.saveAndAssess(createFakeResult(timer.getPatientId()));
                    created++;
                }
            } catch (RuntimeException e) {
                log.error("Fake measurement could not be created for patient {}", timer.getPatientId(), e);
            }
        }
        if (created > 0) {
            log.info("Sensor simulator created {} fake measurement(s).", created);
        }
    }

    /** Sensor suresi icinde hic olcum yoksa yeni olcum zamani gelmistir. */
    boolean isMeasurementDue(PatientTimer timer) {
        int intervalMinutes = intervalMinutes(timer);
        return bloodResultService.findAllByPatientIdInLastMinutes(timer.getPatientId(), intervalMinutes).isEmpty();
    }

    static int intervalMinutes(PatientTimer timer) {
        return Math.max(1, timer.getHours() * 60 + timer.getMinutes());
    }

    private BloodResult createFakeResult(long patientId) {
        BloodResult result = new BloodResult();
        result.setPatientId(patientId);
        result.setBloodSugar(randomValue());
        result.setBloodPressure(randomValue());
        result.setCalcium(randomValue());
        result.setMagnesium(randomValue());
        return result;
    }

    private int randomValue() {
        return MIN_VALUE + random.nextInt(VALUE_RANGE);
    }
}
