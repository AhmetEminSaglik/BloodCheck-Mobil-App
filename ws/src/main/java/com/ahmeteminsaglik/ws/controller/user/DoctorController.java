package com.ahmeteminsaglik.ws.controller.user;

import com.ahmeteminsaglik.ws.business.abstracts.user.DoctorService;
import com.ahmeteminsaglik.ws.business.abstracts.user.PatientService;
import com.ahmeteminsaglik.ws.business.abstracts.user.RegistrationService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserProfileService;
import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/doctors")
@CrossOrigin
public class DoctorController {
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final RegistrationService registrationService;
    private final UserProfileService userProfileService;

    public DoctorController(DoctorService doctorService, PatientService patientService, RegistrationService registrationService, UserProfileService userProfileService) {
        this.doctorService = doctorService;
        this.patientService = patientService;
        this.registrationService = registrationService;
        this.userProfileService = userProfileService;
    }

    @PostMapping()
    public ResponseEntity<DataResult<User>> saveDoctor(@RequestBody Doctor user) {
        DataResult<User> dataResult = registrationService.registerDoctor(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(dataResult);
    }

    @GetMapping
    public ResponseEntity<DataResult<List<Doctor>>> findAllDoctorList() {
        List<Doctor> doctors = doctorService.findAll();
        String msg = "All doctors are retrieved Successfully. (Size: " + doctors.size() + ")";
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(doctors, msg));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.canAccessDoctor(#id)")
    public ResponseEntity<DataResult<Doctor>> findById(@PathVariable long id) {
        Doctor doctor = doctorService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(doctor, "Doctor retrieved Successfully."));
    }

    @GetMapping("/{id}/patients")
    @PreAuthorize("@ownership.isSelfOrAdmin(#id)")
    public ResponseEntity<DataResult<List<Patient>>> findPatientListOfDoctorId(@PathVariable long id) {
        List<Patient> patientList = patientService.findAllPatientByDoctorId(id);
        String msg = "All patients that belongs to Doctor (ID:" + id + ") is retrieved.";
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(patientList, msg));
    }

    @PutMapping()
    @PreAuthorize("@ownership.isSelfOrAdmin(#newUser.id)")
    public ResponseEntity<DataResult<JwtAuthResponse>> updateDoctor(@RequestBody Doctor newUser) {
        JwtAuthResponse response = userProfileService.updateProfile(newUser);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(response, "Doctor is updated"));
    }
}
