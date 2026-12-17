package com.ahmeteminsaglik.ws.business.concretes.user;

import com.ahmeteminsaglik.ws.business.abstracts.user.DoctorService;
import com.ahmeteminsaglik.ws.dataaccess.user.DoctorRepository;
import com.ahmeteminsaglik.ws.dataaccess.user.UserRepository;
import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorManager implements DoctorService {
    private final DoctorRepository repository;
    private final UserRepository userRepository;

    public DoctorManager(DoctorRepository repository, UserRepository userRepository) {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Doctor> findAll() {
        return repository.findAll();
    }

    @Override
    public Doctor findById(long id) {
        User user = userRepository.findById(id).orElse(null);
        if (!(user instanceof Doctor doctor)) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND, "Doctor is not found.");
        }
        return doctor;
    }
}
