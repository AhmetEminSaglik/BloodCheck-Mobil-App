package com.ahmeteminsaglik.ws.business.concretes.timer;

import com.ahmeteminsaglik.ws.business.abstracts.firebase.notification.FcmService;
import com.ahmeteminsaglik.ws.business.abstracts.firebase.token.FcmTokenService;
import com.ahmeteminsaglik.ws.business.abstracts.timer.PatientTimerService;
import com.ahmeteminsaglik.ws.dataaccess.timer.PatientTimerRepository;
import com.ahmeteminsaglik.ws.model.enums.EnumFcmMessageReason;
import com.ahmeteminsaglik.ws.model.firebase.FcmData;
import com.ahmeteminsaglik.ws.model.firebase.FcmMessage;
import com.ahmeteminsaglik.ws.model.firebase.FcmNotification;
import com.ahmeteminsaglik.ws.model.firebase.FcmToken;
import com.ahmeteminsaglik.ws.model.timer.PatientTimer;
import com.ahmeteminsaglik.ws.utility.exception.ApiRequestException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientTimerManager implements PatientTimerService {
    private static final Logger log = LoggerFactory.getLogger(PatientTimerManager.class);

    private final PatientTimerRepository repository;
    private final FcmService fcmService;
    private final FcmTokenService fcmTokenService;

    public PatientTimerManager(PatientTimerRepository repository, FcmService fcmService, FcmTokenService fcmTokenService) {
        this.repository = repository;
        this.fcmService = fcmService;
        this.fcmTokenService = fcmTokenService;
    }

    @Override
    public PatientTimer save(PatientTimer patientTimer) {
        return repository.save(patientTimer);
    }

    @Override
    public PatientTimer create(PatientTimer patientTimer) {
        if (findByPatientId(patientTimer.getPatientId()) != null) {
            throw new ApiRequestException(HttpStatus.CONFLICT, "PatientTimer is not created. Because patient has already a patientTimer.");
        }
        return repository.save(patientTimer);
    }

    @Override
    public PatientTimer createDefaultTimer(long patientId) {
        PatientTimer existing = findByPatientId(patientId);
        if (existing != null) {
            return existing;
        }
        PatientTimer patientTimer = new PatientTimer();
        patientTimer.setPatientId(patientId);
        return repository.save(patientTimer);
    }

    @Override
    public PatientTimer findByPatientId(long patientId) {
        return repository.findByPatientId(patientId);
    }

    @Override
    public List<PatientTimer> findAll() {
        return repository.findAll();
    }

    @Override
    public PatientTimer update(PatientTimer patientTimer) {
        PatientTimer existing = findByPatientId(patientTimer.getPatientId());
        if (existing == null) {
            throw new ApiRequestException(HttpStatus.NOT_FOUND, "PatientTimer is not found.");
        }
        existing.setHours(patientTimer.getHours());
        existing.setMinutes(patientTimer.getMinutes());
        return repository.save(existing);
    }

    @Override
    public PatientTimer updateAndNotify(PatientTimer patientTimer) {
        PatientTimer updated = update(patientTimer);
        sendTimerUpdatedNotification(updated.getPatientId());
        return updated;
    }

    @Override
    public void deleteByPatientId(long patientId) {
        PatientTimer existing = findByPatientId(patientId);
        if (existing != null) {
            repository.delete(existing);
        }
    }

    @Override
    @Transactional
    public void deleteAll() {
        repository.deleteAll();
        repository.resetAutoIncrement();
    }

    private void sendTimerUpdatedNotification(long patientId) {
        FcmToken token = fcmTokenService.findByUserId(patientId);
        if (token == null) {
            log.info("Patient {} has no FCM token. Timer update notification is skipped.", patientId);
            return;
        }
        String msgTitle = "Updated Notification";
        String msgBody = "Patient Timer is Updated";

        FcmNotification notification = new FcmNotification();
        notification.setTitle(msgTitle);
        notification.setBody(msgBody);

        FcmData data = new FcmData();
        data.setPatientId(patientId);
        data.setShowNotification(false);
        data.setReasonSend(EnumFcmMessageReason.UPDATE_SENSOR_TIMER.getReason());
        data.setReasonCode(EnumFcmMessageReason.UPDATE_SENSOR_TIMER.getCode());
        data.setMsgTitle(msgTitle);
        data.setMsg(msgBody);

        FcmMessage fcmMessage = new FcmMessage();
        fcmMessage.setTo(token.getToken());
        fcmMessage.setNotification(notification);
        fcmMessage.setData(data);
        fcmService.sendNotification(fcmMessage);
        log.info("Timer update notification is sent to patient {}.", patientId);
    }
}
