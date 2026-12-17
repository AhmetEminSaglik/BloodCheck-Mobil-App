package com.ahmeteminsaglik.ws.business.concretes.user;

import com.ahmeteminsaglik.ws.business.abstracts.auth.AuthorityService;
import com.ahmeteminsaglik.ws.business.abstracts.firebase.notification.FcmService;
import com.ahmeteminsaglik.ws.business.abstracts.firebase.token.FcmTokenService;
import com.ahmeteminsaglik.ws.business.abstracts.timer.PatientTimerService;
import com.ahmeteminsaglik.ws.business.abstracts.user.RegistrationService;
import com.ahmeteminsaglik.ws.business.concretes.signup.SignupUser;
import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import com.ahmeteminsaglik.ws.model.firebase.FcmData;
import com.ahmeteminsaglik.ws.model.firebase.FcmMessage;
import com.ahmeteminsaglik.ws.model.firebase.FcmNotification;
import com.ahmeteminsaglik.ws.model.firebase.FcmToken;
import com.ahmeteminsaglik.ws.model.users.Doctor;
import com.ahmeteminsaglik.ws.model.users.Patient;
import com.ahmeteminsaglik.ws.model.users.User;
import com.ahmeteminsaglik.ws.utility.exception.response.FailedSendNotificationToDoctorException;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RegistrationManager implements RegistrationService {
    private static final Logger log = LoggerFactory.getLogger(RegistrationManager.class);

    private final SignupUser signupUser;
    private final AuthorityService authorityService;
    private final PatientTimerService patientTimerService;
    private final FcmTokenService fcmTokenService;
    private final FcmService fcmService;

    public RegistrationManager(SignupUser signupUser, AuthorityService authorityService, PatientTimerService patientTimerService, FcmTokenService fcmTokenService, FcmService fcmService) {
        this.signupUser = signupUser;
        this.authorityService = authorityService;
        this.patientTimerService = patientTimerService;
        this.fcmTokenService = fcmTokenService;
        this.fcmService = fcmService;
    }

    @Override
    public DataResult<User> registerPatient(Patient patient) {
        patient.setRoleId(EnumAuthority.ROLE_PATIENT.getId());
        patient.addAuthority(authorityService.findByAuthority(EnumAuthority.ROLE_PATIENT));

        DataResult<User> dataResult = signupUser.signup(patient);
        Patient saved = (Patient) dataResult.getData();
        patientTimerService.createDefaultTimer(saved.getId());

        if (!notifyDoctorAboutNewPatient(saved)) {
            String msg = FailedSendNotificationToDoctorException.customErrorMsg + " " + dataResult.getMessage();
            return new SuccessDataResult<>(saved, msg);
        }
        return dataResult;
    }

    @Override
    public DataResult<User> registerDoctor(Doctor doctor) {
        doctor.setRoleId(EnumAuthority.ROLE_DOCTOR.getId());
        doctor.addAuthority(authorityService.findByAuthority(EnumAuthority.ROLE_DOCTOR));
        doctor.addAuthority(authorityService.findByAuthority(EnumAuthority.ROLE_PATIENT));
        return signupUser.signup(doctor);
    }

    /** @return bildirim gonderildiyse true; doktorun FCM token'i yoksa veya gonderim hata verirse false. */
    private boolean notifyDoctorAboutNewPatient(Patient patient) {
        FcmToken doctorToken = fcmTokenService.findByUserId(patient.getDoctorId());
        if (doctorToken == null || doctorToken.getToken() == null) {
            log.info("Doctor {} has no FCM token. New patient notification is skipped.", patient.getDoctorId());
            return false;
        }
        try {
            String msgTitle = "New Patient Is Assigned";
            String msgBody = patient.getName() + " " + patient.getLastname() + " is assigned to you.";

            FcmNotification notification = new FcmNotification();
            notification.setTitle(msgTitle);
            notification.setBody(msgBody);

            FcmData data = new FcmData();
            data.setMsgTitle(msgTitle);
            data.setMsg(msgBody);

            FcmMessage fcmMessage = fcmService.generateFcmMsg(doctorToken.getToken(), notification, data);
            fcmMessage.getData().setShowNotification(true);
            fcmService.sendNotification(fcmMessage);
            return true;
        } catch (RuntimeException e) {
            log.error("New patient notification could not be sent.", e);
            return false;
        }
    }
}
