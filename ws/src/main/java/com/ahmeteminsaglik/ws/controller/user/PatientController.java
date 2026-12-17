package com.ahmeteminsaglik.ws.controller.user;

import com.ahmeteminsaglik.ws.business.abstracts.user.PatientService;
import com.ahmeteminsaglik.ws.business.abstracts.user.RegistrationService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserProfileService;
import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patients")
@CrossOrigin
public class PatientController {
    private final PatientService patientService;
    private final RegistrationService registrationService;
    private final UserProfileService userProfileService;

    public PatientController(PatientService patientService, RegistrationService registrationService, UserProfileService userProfileService) {
        this.patientService = patientService;
        this.registrationService = registrationService;
        this.userProfileService = userProfileService;
    }

    @PostMapping()
    public ResponseEntity<DataResult<User>> savePatient(@RequestBody Patient user) {
        DataResult<User> dataResult = registrationService.registerPatient(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(dataResult);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.canAccessPatient(#id)")
    public ResponseEntity<DataResult<Patient>> findById(@PathVariable long id) {
        Patient patient = patientService.findById(id);
        if (patient == null) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND, "Patient is not found.");
        }
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(patient, "Patient is retrieved Successfully."));
    }

    /** Tum hastalar: sadece ADMIN (SecurityConfig). */
    @GetMapping
    public ResponseEntity<DataResult<List<Patient>>> getPatientList() {
        List<Patient> patientList = patientService.findAll();
        String msg = "All Patients are retrieved Successfully. (Size: " + patientList.size() + ")";
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(patientList, msg));
    }

    @GetMapping("/{id}/doctors")
    @PreAuthorize("@ownership.canAccessPatient(#id)")
    public ResponseEntity<DataResult<Doctor>> findResponsibleDoctorByPatientId(@PathVariable long id) {
        Doctor doctor = patientService.findResponsibleDoctor(id);
        String msg = "Doctor (" + doctor.getId() + ") who is responsible with patient ID(" + id + ") is retrieved.";
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(doctor, msg));
    }

    @PutMapping()
    @PreAuthorize("@ownership.isSelfOrAdmin(#newUser.id)")
    public ResponseEntity<DataResult<JwtAuthResponse>> updatePatient(@RequestBody Patient newUser) {
        JwtAuthResponse response = userProfileService.updateProfile(newUser);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(response, "Patient is updated"));
    }
}
