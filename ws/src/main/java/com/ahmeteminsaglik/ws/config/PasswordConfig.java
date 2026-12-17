package com.ahmeteminsaglik.ws.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    /**
     * Tek PasswordEncoder. Delegating encoder sifreleri "{bcrypt}..." formatinda uretir;
     * veritabanindaki mevcut hash'ler de bu formatta oldugu icin geriye uyumludur.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
