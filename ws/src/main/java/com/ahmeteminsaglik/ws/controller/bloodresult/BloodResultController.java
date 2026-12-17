package com.ahmeteminsaglik.ws.controller.bloodresult;

import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.model.bloodresult.BloodResult;
import com.ahmeteminsaglik.ws.model.bloodresult.BloodResultBound;
import com.ahmeteminsaglik.ws.model.bloodresult.ItemRangeValue;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bloodresults")
@CrossOrigin
public class BloodResultController {
    private static final Logger log = LoggerFactory.getLogger(BloodResultController.class);

    private final BloodResultService service;

    public BloodResultController(BloodResultService service) {
        this.service = service;
    }

    /** Tum hastalarin sonuclari: sadece ADMIN (SecurityConfig). */
    @GetMapping
    public ResponseEntity<DataResult<List<BloodResult>>> findAllBloodResult() {
        List<BloodResult> list = service.findAllPatientByOrderByIdDesc();
        return ok(list, "All Blood Results are retrieved. Size : " + list.size() + '.');
    }

    @PostMapping
    @PreAuthorize("@ownership.canAccessPatient(#bloodResult.patientId)")
    public ResponseEntity<DataResult<BloodResult>> saveBloodResult(@RequestBody BloodResult bloodResult) {
        log.info("POST > saveBloodResult (patientId: {})", bloodResult.getPatientId());
        BloodResult saved = service.saveAndAssess(bloodResult);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(saved, "Blood Results is saved, Notification is send"));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("@ownership.canAccessPatient(#patientId)")
    public ResponseEntity<DataResult<List<BloodResult>>> findPatientIdAllBloodResults(@PathVariable long patientId) {
        List<BloodResult> list = service.findAllBloodResultByPatientId(patientId);
        return ok(list, "BloodResult List belongs to Patient ID " + patientId + " is retrieved. Size : " + list.size() + '.');
    }

    @GetMapping("/patient/{patientId}/minutes/{min}")
    @PreAuthorize("@ownership.canAccessPatient(#patientId)")
    public ResponseEntity<DataResult<List<BloodResult>>> findAllBloodResultByPatientIdRequestedMinutes(@PathVariable long patientId, @PathVariable int min) {
        List<BloodResult> list = service.findAllByPatientIdInLastMinutes(patientId, min);
        return ok(list, "BloodResult List belongs to Patient ID " + patientId + " is retrieved. Size : " + list.size() + '.');
    }

    @GetMapping("/patient/{patientId}/sixmonth")
    @PreAuthorize("@ownership.canAccessPatient(#patientId)")
    public ResponseEntity<DataResult<List<BloodResult>>> findSixMonthBloodResultData(@PathVariable long patientId) {
        List<BloodResult> list = service.findSixMonthResults(patientId);
        return ok(list, "BloodResult List belongs to Patient ID " + patientId + " is retrieved for 6 months data. Size of List is : " + list.size() + '.');
    }

    @GetMapping("/patient/{patientId}/daily")
    @PreAuthorize("@ownership.canAccessPatient(#patientId)")
    public ResponseEntity<DataResult<List<BloodResult>>> retrieveDailyData(@PathVariable long patientId) {
        List<BloodResult> list = service.findDailyResults(patientId);
        return ok(list, "BloodResult List belongs to Patient ID " + patientId + " is retrieved for DAILY data. Size of List is : " + list.size() + '.');
    }

    @GetMapping("/patient/{patientId}/weekly")
    @PreAuthorize("@ownership.canAccessPatient(#patientId)")
    public ResponseEntity<DataResult<List<BloodResult>>> retrieveWeeklyData(@PathVariable long patientId) {
        List<BloodResult> list = service.findWeeklyResults(patientId);
        return ok(list, "BloodResult List belongs to Patient ID " + patientId + " is retrieved for WEEKLY data. Size of List is : " + list.size() + '.');
    }

    @GetMapping("/patient/{patientId}/monthly")
    @PreAuthorize("@ownership.canAccessPatient(#patientId)")
    public ResponseEntity<DataResult<List<BloodResult>>> retrieveMonthlyData(@PathVariable long patientId) {
        List<BloodResult> list = service.findMonthlyResults(patientId);
        return ok(list, "BloodResult List belongs to Patient ID " + patientId + " is retrieved for MONTHLY data. Size of List is : " + list.size() + '.');
    }

    @GetMapping("/bounds")
    public ResponseEntity<DataResult<Map<String, ItemRangeValue>>> getBloodResultAssessmentValue() {
        BloodResultBound bounds = new BloodResultBound();
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(bounds.getRangeMap()));
    }

    private ResponseEntity<DataResult<List<BloodResult>>> ok(List<BloodResult> list, String msg) {
        log.info(msg);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(list, msg));
    }
}
