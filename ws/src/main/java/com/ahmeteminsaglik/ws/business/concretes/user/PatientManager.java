package com.ahmeteminsaglik.ws.business.concretes.user;

import com.ahmeteminsaglik.ws.business.abstracts.user.PatientService;
import com.ahmeteminsaglik.ws.dataaccess.user.PatientRepository;
import com.ahmeteminsaglik.ws.dataaccess.user.UserRepository;
import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientManager implements PatientService {
    private final PatientRepository repository;
    private final UserRepository userRepository;

    public PatientManager(PatientRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Patient> findAllPatientByDoctorId(long doctorId) {
        return repository.findAllPatientByDoctorIdOrderByIdDesc(doctorId);
    }

    @Override
    public Patient findById(long patientId) {
        return repository.findById(patientId);
    }

    @Override
    public List<Patient> findAll() {
        return repository.findAll();
    }

    @Override
    public Doctor findResponsibleDoctor(long patientId) {
        Patient patient = repository.findById(patientId);
        if (patient == null) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND, "Patient is not found.");
        }
        User doctor = userRepository.findById(patient.getDoctorId()).orElse(null);
        if (!(doctor instanceof Doctor)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND, "Responsible doctor is not found.");
        }
        return (Doctor) doctor;
    }
}
