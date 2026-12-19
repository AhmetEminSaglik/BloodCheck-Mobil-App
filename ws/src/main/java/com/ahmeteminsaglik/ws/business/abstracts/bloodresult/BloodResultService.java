package com.ahmeteminsaglik.ws.business.abstracts.bloodresult;

import com.ahmeteminsaglik.ws.business.abstracts.util.DeleteService;
import com.ahmeteminsaglik.ws.model.bloodresult.BloodResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface BloodResultService extends DeleteService {

    BloodResult save(BloodResult bloodResult);

    /** Sonucu kaydeder, degerleri degerlendirir ve gerekirse hasta + doktora bildirim gonderir. */
    BloodResult saveAndAssess(BloodResult bloodResult);

    List<BloodResult> saveList(List<BloodResult> list);

    List<BloodResult> findAll();

    List<BloodResult> findAllByPatientIdAndCreatedAtAfter(long patientId, LocalDateTime time);

    /** Son {@code minutes} dakikadaki sonuclar; en fazla 6 aylik veri istenebilir. */
    List<BloodResult> findAllByPatientIdInLastMinutes(long patientId, int minutes);

    List<BloodResult> findDailyResults(long patientId);

    List<BloodResult> findWeeklyResults(long patientId);

    List<BloodResult> findMonthlyResults(long patientId);

    List<BloodResult> findSixMonthResults(long patientId);

    List<BloodResult> findAllBloodResultByPatientId(long patientId);

    List<BloodResult> findAllPatientByOrderByIdDesc();

    long count();

    long countCreatedAfter(LocalDateTime time);

    /** patientId -> kayitli olcum sayisi ve son olcum zamani (her olcum 4 degeri birlikte tasir, 1 sayilir) */
    Map<Long, PatientMeasurementInfo> measurementInfoByPatient();

    record PatientMeasurementInfo(long count, LocalDateTime lastMeasurementAt) {
    }

    /** Verilen zamandan (UTC) eski olcumleri siler; silinen kayit sayisini dondurur. */
    int deleteAllCreatedBefore(LocalDateTime time);

    void deleteAllByPatientId(long patientId);
}
