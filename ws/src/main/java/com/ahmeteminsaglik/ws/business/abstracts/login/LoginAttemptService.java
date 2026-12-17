package com.ahmeteminsaglik.ws.business.abstracts.login;

/**
 * Basarisiz giris denemelerini sayar; limit asilinca bir sure girisi engeller (brute-force korumasi).
 */
public interface LoginAttemptService {
    boolean isBlocked(String key);

    void loginFailed(String key);

    void loginSucceeded(String key);
}
