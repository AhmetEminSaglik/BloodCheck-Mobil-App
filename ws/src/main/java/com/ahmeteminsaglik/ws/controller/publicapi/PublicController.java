package com.ahmeteminsaglik.ws.controller.publicapi;

import com.ahmeteminsaglik.ws.business.concretes.database.DatabaseResetState;
import com.ahmeteminsaglik.ws.business.abstracts.account.AccountDeletionService;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.LoginCredentials;
import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import com.ahmeteminsaglik.ws.utility.CustomUTCTime;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.Result;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/** Giris gerektirmeyen uclar: web ana sayfasindaki ozet ve hesap silme linki. */
@RestController
@RequestMapping("/public")
public class PublicController {
    private final UserService userService;
    private final BloodResultService bloodResultService;
    private final AccountDeletionService accountDeletionService;
    private final boolean sensorSimulatorEnabled;
    private final int retentionMonths;
    private final DatabaseResetState resetState;

    public PublicController(UserService userService, BloodResultService bloodResultService, AccountDeletionService accountDeletionService, DatabaseResetState resetState,
                            @Value("${app.sensor-simulator.enabled:false}") boolean sensorSimulatorEnabled,
                            @Value("${app.data-retention.months:3}") int retentionMonths) {
        this.userService = userService;
        this.bloodResultService = bloodResultService;
        this.accountDeletionService = accountDeletionService;
        this.sensorSimulatorEnabled = sensorSimulatorEnabled;
        this.retentionMonths = retentionMonths;
        this.resetState = resetState;
    }

    /** Web admin paneli sifirlamanin bitip bitmedigini bununla takip eder. Sifirlama surerken de calisir. */
    @GetMapping("/db-reset-status")
    public DataResult<Map<String, Object>> databaseResetStatus() {
        return new SuccessDataResult<>(Map.of("inProgress", resetState.isInProgress()), "Database reset status");
    }

    /** Demo istatistikleri (kisisel veri icermez). */
    @GetMapping("/summary")
    public DataResult<Map<String, Object>> summary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("doctorCount", userService.findAllByRoleId(EnumAuthority.ROLE_DOCTOR.getId()).size());
        summary.put("patientCount", userService.findAllByRoleId(EnumAuthority.ROLE_PATIENT.getId()).size());
        summary.put("measurementCount", bloodResultService.count());
        summary.put("measurementsLast24h", bloodResultService.countCreatedAfter(CustomUTCTime.getUTCTime().minusDays(1)));
        summary.put("sensorSimulatorEnabled", sensorSimulatorEnabled);
        summary.put("retentionMonths", retentionMonths);
        return new SuccessDataResult<>(summary, "Summary retrieved successfully.");
    }

    /** Uygulamaya girmeden hesap silme: kullanici adi + sifre dogrulanir, hesap ve verileri silinir. */
    @PostMapping("/account/delete")
    public ResponseEntity<Result> deleteAccount(@RequestBody LoginCredentials credentials, HttpServletRequest request) {
        accountDeletionService.deleteAccountWithCredentials(credentials, request.getRemoteAddr());
        return ResponseEntity.ok(new SuccessResult("Account and its data are deleted."));
    }
}
