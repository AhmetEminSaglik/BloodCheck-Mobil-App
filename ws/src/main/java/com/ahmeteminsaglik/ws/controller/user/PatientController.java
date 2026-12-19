package com.ahmeteminsaglik.ws.controller.user;

import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.business.abstracts.timer.PatientTimerService;
import com.ahmeteminsaglik.ws.business.abstracts.user.PatientService;
import com.ahmeteminsaglik.ws.business.abstracts.user.RegistrationService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserProfileService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.dto.PatientStatsDto;
import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import com.ahmeteminsaglik.ws.model.timer.PatientTimer;
import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.CustomUTCTime;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/patients")
@CrossOrigin
public class PatientController {
    private final PatientService patientService;
    private final RegistrationService registrationService;
    private final UserProfileService userProfileService;
    private final UserService userService;
    private final PatientTimerService patientTimerService;
    private final BloodResultService bloodResultService;

    public PatientController(PatientService patientService, RegistrationService registrationService, UserProfileService userProfileService,
                             UserService userService, PatientTimerService patientTimerService, BloodResultService bloodResultService) {
        this.patientService = patientService;
        this.registrationService = registrationService;
        this.userProfileService = userProfileService;
        this.userService = userService;
        this.patientTimerService = patientTimerService;
        this.bloodResultService = bloodResultService;
    }

    /**
     * Hasta listeleri icin sensor zamanlayicisi + toplam olcum sayisi.
     * Admin tum hastalari, doktor kendi hastalarini, hasta sadece kendini gorur.
     */
    @GetMapping("/stats")
    public ResponseEntity<DataResult<List<PatientStatsDto>>> findPatientStats(Authentication authentication) {
        User current = userService.findByUsername(authentication.getName());
        if (current == null) {
            throw new ApiRequestException(HttpStatus.UNAUTHORIZED, "User is not found.");
        }
        Set<Long> patientIds = new HashSet<>();
        if (current.getRoleId() == EnumAuthority.ROLE_ADMIN.getId()) {
            patientService.findAll().forEach(p -> patientIds.add(p.getId()));
        } else if (current.getRoleId() == EnumAuthority.ROLE_DOCTOR.getId()) {
            patientService.findAllPatientByDoctorId(current.getId()).forEach(p -> patientIds.add(p.getId()));
        } else {
            patientIds.add(current.getId());
        }
        Map<Long, BloodResultService.PatientMeasurementInfo> infos = bloodResultService.measurementInfoByPatient();
        LocalDateTime now = CustomUTCTime.getUTCTime();
        Map<Long, PatientTimer> timers = new HashMap<>();
        patientTimerService.findAll().forEach(timer -> timers.put(timer.getPatientId(), timer));

        List<PatientStatsDto> stats = new ArrayList<>();
        for (Long id : patientIds) {
            PatientTimer timer = timers.get(id);
            BloodResultService.PatientMeasurementInfo info = infos.get(id);
            stats.add(new PatientStatsDto(id,
                    timer == null ? 0 : timer.getHours(),
                    timer == null ? 0 : timer.getMinutes(),
                    nextMeasurementAt(timer, info, now),
                    info == null ? 0 : info.count()));
        }
        return ResponseEntity.ok(new SuccessDataResult<>(stats, "Patient stats retrieved successfully."));
    }

    /** Simulator son olcumun uzerinden sensor suresi gecince yeni olcum alir; suresi gecmisse siradaki olcum hemen. */
    private static LocalDateTime nextMeasurementAt(PatientTimer timer, BloodResultService.PatientMeasurementInfo info, LocalDateTime now) {
        if (timer == null) {
            return null;
        }
        if (info == null || info.lastMeasurementAt() == null) {
            return now;
        }
        LocalDateTime next = info.lastMeasurementAt().plusMinutes(Math.max(1, timer.getHours() * 60L + timer.getMinutes()));
        return next.isBefore(now) ? now : next;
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
