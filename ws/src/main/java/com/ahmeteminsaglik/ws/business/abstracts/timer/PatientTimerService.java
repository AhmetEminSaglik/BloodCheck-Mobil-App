package com.ahmeteminsaglik.ws.business.abstracts.timer;

import com.ahmeteminsaglik.ws.business.abstracts.util.DeleteService;
import com.ahmeteminsaglik.ws.model.timer.PatientTimer;

import java.util.List;

public interface PatientTimerService extends DeleteService {
    PatientTimer save(PatientTimer patientTimer);

    /** Hastanin zaten bir zamanlayicisi varsa 409 (CONFLICT) firlatir. */
    PatientTimer create(PatientTimer patientTimer);

    /** Yeni kayit olan hasta icin varsayilan zamanlayiciyi olusturur (zaten varsa mevcut olani dondurur). */
    PatientTimer createDefaultTimer(long patientId);

    PatientTimer findByPatientId(long patientId);

    List<PatientTimer> findAll();

    PatientTimer update(PatientTimer patientTimer);

    /** Zamanlayiciyi gunceller ve hastanin cihazina bildirim gonderir. */
    PatientTimer updateAndNotify(PatientTimer patientTimer);

    void deleteByPatientId(long patientId);
}
