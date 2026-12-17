package com.ahmeteminsaglik.ws.business.abstracts.user;

import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.result.DataResult;

public interface RegistrationService {

    /** Hastayi kaydeder, varsayilan zamanlayiciyi olusturur ve doktoruna bildirim gondermeyi dener. */
    DataResult<User> registerPatient(Patient patient);

    DataResult<User> registerDoctor(Doctor doctor);
}
