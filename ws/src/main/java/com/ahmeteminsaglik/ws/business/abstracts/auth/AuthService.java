package com.ahmeteminsaglik.ws.business.abstracts.auth;

import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.LoginCredentials;

public interface AuthService {

    /**
     * Kullaniciyi dogrular ve JWT uretir. Ayni kullanici adi + istemci icin cok fazla
     * hatali deneme olursa TooManyLoginAttemptsException firlatir.
     */
    JwtAuthResponse login(LoginCredentials credentials, String clientAddress);
}
