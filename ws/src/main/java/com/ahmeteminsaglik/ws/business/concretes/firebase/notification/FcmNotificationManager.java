package com.ahmeteminsaglik.ws.business.concretes.firebase.notification;

import com.ahmeteminsaglik.ws.business.abstracts.firebase.notification.FcmNotificationService;
import com.ahmeteminsaglik.ws.mapper.FcmToMessageMapper;
import com.ahmeteminsaglik.ws.model.firebase.FcmMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.FileInputStream;

@Service
public class FcmNotificationManager implements FcmNotificationService {
    private static final Logger log = LoggerFactory.getLogger(FcmNotificationManager.class);
    static boolean isFirebaseInitialized = false;

    /**
     * Firebase admin anahtari imaja gomulmez; dosya yolu {@code FIREBASE_CREDENTIALS_PATH} env ile verilir
     * (prod'da read-only volume). Lokal calismada varsayilan yol kullanilir.
     */
    public FcmNotificationManager(@Value("${app.firebase.credentials-path:src/main/resources/service-key.json}") String credentialsPath) {
        init(credentialsPath);
    }

    private static synchronized void init(String credentialsPath) {
        if (isFirebaseInitialized) {
            return;
        }
        isFirebaseInitialized = true;
        try (FileInputStream serviceAccount = new FileInputStream(credentialsPath)) {
            FirebaseOptions options = new FirebaseOptions.Builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            log.info("Firebase initialized.");
        } catch (Exception e) {
            log.warn("Firebase could not be initialized from '{}', push notifications are disabled: {}", credentialsPath, e.getMessage());
        }
    }

    @Override
    public ResponseEntity<String> sendNotification(FcmMessage fcmMessage/*@RequestBody FcmMessage fcmMessage*/) {
        try {
            Message message = FcmToMessageMapper.map(fcmMessage);
            FirebaseMessaging.getInstance().send(message);
            return ResponseEntity.status(HttpStatus.OK).body("Success");
        } catch (FirebaseMessagingException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("Firebase Sending message has been OCCURRED an error.");
        }

    }
}
