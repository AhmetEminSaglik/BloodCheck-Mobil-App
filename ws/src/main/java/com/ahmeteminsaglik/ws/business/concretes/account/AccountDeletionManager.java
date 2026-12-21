package com.ahmeteminsaglik.ws.business.concretes.account;

import com.ahmeteminsaglik.ws.business.abstracts.account.AccountDeletionService;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.business.abstracts.firebase.token.FcmTokenService;
import com.ahmeteminsaglik.ws.business.abstracts.login.LoginAttemptService;
import com.ahmeteminsaglik.ws.business.abstracts.timer.PatientTimerService;
import com.ahmeteminsaglik.ws.business.abstracts.user.PatientService;
import com.ahmeteminsaglik.ws.business.abstracts.user.UserService;
import com.ahmeteminsaglik.ws.model.LoginCredentials;
import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import com.ahmeteminsaglik.ws.model.firebase.FcmToken;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import com.ahmeteminsaglik.ws.utility.exception.response.TooManyLoginAttemptsException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AccountDeletionManager implements AccountDeletionService {
    private static final Logger log = LoggerFactory.getLogger(AccountDeletionManager.class);

    private final UserService userService;
    private final PatientService patientService;
    private final BloodResultService bloodResultService;
    private final PatientTimerService patientTimerService;
    private final FcmTokenService fcmTokenService;
    private final AuthenticationManager authenticationManager;
    private final LoginAttemptService loginAttemptService;

    public AccountDeletionManager(UserService userService, PatientService patientService, BloodResultService bloodResultService,
                                  PatientTimerService patientTimerService, FcmTokenService fcmTokenService,
                                  AuthenticationManager authenticationManager, LoginAttemptService loginAttemptService) {
        this.userService = userService;
        this.patientService = patientService;
        this.bloodResultService = bloodResultService;
        this.patientTimerService = patientTimerService;
        this.fcmTokenService = fcmTokenService;
        this.authenticationManager = authenticationManager;
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    @Transactional
    public void deleteAccount(User user) {
        if (user.getRoleId() == EnumAuthority.ROLE_ADMIN.getId()) {
            throw new ApiRequestException(HttpStatus.FORBIDDEN, "Admin account can not be deleted.");
        }
        long userId = user.getId();
        if (user.getRoleId() == EnumAuthority.ROLE_PATIENT.getId()) {
            bloodResultService.deleteAllByPatientId(userId);
            patientTimerService.deleteByPatientId(userId);
        } else if (user.getRoleId() == EnumAuthority.ROLE_DOCTOR.getId()) {
            // Hastasi olan doktor silinirse hastalari doktorsuz kalir ve acilamaz; bu yuzden silinmez.
            if (!patientService.findAllPatientByDoctorId(userId).isEmpty()) {
                throw new ApiRequestException(HttpStatus.CONFLICT, "Doctor has patients and can not be deleted.");
            }
        }
        for (FcmToken token : fcmTokenService.findAllByUserId(userId)) {
            fcmTokenService.delete(token);
        }
        userService.delete(user);
        log.info("Account {} (role {}) and its data are deleted.", userId, user.getRoleId());
    }

    @Override
    @Transactional
    public void deleteAccountWithCredentials(LoginCredentials credentials, String clientAddress) {
        String username = credentials.getUsername();
        // Giris ile ayni deneme sayaci: sifre tahmini icin ayri bir kapi olusmasin
        String attemptKey = (username == null ? "" : username.toLowerCase(Locale.ROOT)) + "|" + clientAddress;
        if (loginAttemptService.isBlocked(attemptKey)) {
            throw new TooManyLoginAttemptsException();
        }
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, credentials.getPassword()));
        } catch (AuthenticationException e) {
            loginAttemptService.loginFailed(attemptKey);
            throw e;
        }
        loginAttemptService.loginSucceeded(attemptKey);

        User user = userService.findByUsername(authentication.getName());
        if (user == null) {
            throw new BadCredentialsException("User not found after authentication.");
        }
        deleteAccount(user);
    }
}
