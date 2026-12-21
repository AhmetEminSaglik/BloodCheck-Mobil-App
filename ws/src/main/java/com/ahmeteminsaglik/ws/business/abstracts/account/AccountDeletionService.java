package com.ahmeteminsaglik.ws.business.abstracts.account;

import com.ahmeteminsaglik.ws.model.LoginCredentials;
import com.ahmeteminsaglik.ws.model.users.User;

/**
 * Hesap silme: kullanici ve ona ait veriler (olcumler, sensor zamanlayicisi, bildirim token'lari) birlikte silinir.
 * Admin hesabi ve hastasi olan doktor silinemez.
 */
public interface AccountDeletionService {

    /** Giris yapmis kullanicinin (veya admin'in sectigi) hesabini siler. */
    void deleteAccount(User user);

    /** Giris yapmadan, kullanici adi + sifre ile hesap silme (Google Play'deki hesap silme linki). */
    void deleteAccountWithCredentials(LoginCredentials credentials, String clientAddress);
}
