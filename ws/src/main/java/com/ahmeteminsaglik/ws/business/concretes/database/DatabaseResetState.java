package com.ahmeteminsaglik.ws.business.concretes.database;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Veritabani sifirlamasinin o an surup surmedigini tutar.
 * Sifirlama bitene kadar yeni istekler bekletilmez, hemen reddedilir.
 */
@Component
public class DatabaseResetState {
    private final AtomicBoolean inProgress = new AtomicBoolean(false);

    /** Sifirlama baslatilabildiyse true; zaten suruyorsa false doner. */
    public boolean tryStart() {
        return inProgress.compareAndSet(false, true);
    }

    public void finish() {
        inProgress.set(false);
    }

    public boolean isInProgress() {
        return inProgress.get();
    }
}
