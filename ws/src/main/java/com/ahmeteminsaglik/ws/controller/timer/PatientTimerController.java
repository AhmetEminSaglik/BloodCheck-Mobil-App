package com.ahmeteminsaglik.ws.controller.timer;

import com.ahmeteminsaglik.ws.business.abstracts.timer.PatientTimerService;
import com.ahmeteminsaglik.ws.model.timer.PatientTimer;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/timers")
@CrossOrigin
public class PatientTimerController {
    private final PatientTimerService service;

    public PatientTimerController(PatientTimerService service) {
        this.service = service;
    }

    @PostMapping()
    @PreAuthorize("@ownership.canAccessPatient(#patientTimer.patientId)")
    public ResponseEntity<DataResult<PatientTimer>> savePatientTimer(@RequestBody PatientTimer patientTimer) {
        PatientTimer created = service.create(patientTimer);
        return ResponseEntity.status(HttpStatus.CREATED).body(new SuccessDataResult<>(created, "Patient Timer is created."));
    }

    @PutMapping()
    @PreAuthorize("@ownership.canAccessPatient(#patientTimer.patientId)")
    public ResponseEntity<DataResult<PatientTimer>> updatePatientTimer(@RequestBody PatientTimer patientTimer) {
        PatientTimer updated = service.updateAndNotify(patientTimer);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(updated, "Patient Timer is updated"));
    }

    @GetMapping("/patients/{id}")
    @PreAuthorize("@ownership.canAccessPatient(#id)")
    public ResponseEntity<DataResult<PatientTimer>> findPatientTimerByPatientId(@PathVariable long id) {
        PatientTimer timer = service.findByPatientId(id);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(timer, "PatientTimer belongs to Patient ID " + id + " is retrieved."));
    }

    /** Tum zamanlayicilar: sadece ADMIN (SecurityConfig). */
    @GetMapping
    public ResponseEntity<DataResult<List<PatientTimer>>> findAllPatientTimers() {
        List<PatientTimer> list = service.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(list, "All patientTimers are retrieved (Size:" + list.size() + ")."));
    }
}
