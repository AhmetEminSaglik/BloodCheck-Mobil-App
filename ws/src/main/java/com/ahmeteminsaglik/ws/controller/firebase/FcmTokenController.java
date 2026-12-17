package com.ahmeteminsaglik.ws.controller.firebase;

import com.ahmeteminsaglik.ws.business.abstracts.firebase.token.FcmTokenService;
import com.ahmeteminsaglik.ws.model.firebase.FcmToken;
import com.ahmeteminsaglik.ws.utility.result.DataResult;
import com.ahmeteminsaglik.ws.utility.result.SuccessDataResult;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/firebase/token")
@CrossOrigin
public class FcmTokenController {
    private final FcmTokenService service;

    public FcmTokenController(FcmTokenService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("@ownership.isSelfOrAdmin(#newFcmToken.userId)")
    public ResponseEntity<DataResult<FcmToken>> save(@RequestBody FcmToken newFcmToken) {
        FcmToken saved = service.saveOrUpdate(newFcmToken);
        return ResponseEntity.status(HttpStatus.CREATED).body(new SuccessDataResult<>(saved, "FcmToken is saved."));
    }

    @GetMapping("/user/{id}")
    @PreAuthorize("@ownership.isSelfOrAdmin(#id)")
    public ResponseEntity<DataResult<FcmToken>> findTokenByUserId(@PathVariable long id) {
        FcmToken fcmToken = service.findByUserId(id);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(fcmToken, "FcmToken is retrieved by user ID=" + id));
    }

    @DeleteMapping
    @PreAuthorize("@ownership.isSelfOrAdmin(#fcmToken.userId)")
    public ResponseEntity<DataResult<FcmToken>> delete(@RequestBody FcmToken fcmToken) {
        FcmToken remaining = service.deleteAndFindRemaining(fcmToken);
        return ResponseEntity.status(HttpStatus.OK).body(new SuccessDataResult<>(remaining, "FcmToken is deleted."));
    }
}
