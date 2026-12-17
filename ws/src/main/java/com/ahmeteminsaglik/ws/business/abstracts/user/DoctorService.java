package com.ahmeteminsaglik.ws.business.abstracts.user;

import com.ahmeteminsaglik.ws.model.users.Doctor;

import java.util.List;

public interface DoctorService {
    List<Doctor> findAll();

    /** Doktoru getirir; yoksa (veya id baska role aitse) 404 firlatir. */
    Doctor findById(long id);
}
