package com.ahmeteminsaglik.ws.business.abstracts.user;

import com.ahmeteminsaglik.ws.model.JwtAuthResponse;
import com.ahmeteminsaglik.ws.model.users.User;

public interface UserProfileService {

    /**
     * Bos olmayan alanlari (kullanici adi, ad, soyad, sifre) mevcut kullaniciya uygular,
     * kaydeder ve yeni bir token ile dondurur. Kullanici adi degisebilecegi icin token yenilenir.
     */
    JwtAuthResponse updateProfile(User incoming);
}
