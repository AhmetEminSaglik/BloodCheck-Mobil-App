package com.ahmeteminsaglik.ws.business.concretes.retention;

import com.ahmeteminsaglik.ws.business.concretes.database.DatabaseResetState;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.utility.CustomUTCTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Demo veritabani sismesin diye eski olcumleri temizler.
 * Varsayilan: her gece 00:00 (Europe/Istanbul), 3 aydan eski olcumler silinir.
 */
@Component
@ConditionalOnProperty(name = "app.data-retention.enabled", havingValue = "true", matchIfMissing = true)
public class DataRetentionJob {
    private static final Logger log = LoggerFactory.getLogger(DataRetentionJob.class);

    private final BloodResultService bloodResultService;
    private final int retentionMonths;
    private final DatabaseResetState resetState;

    public DataRetentionJob(BloodResultService bloodResultService,
                            @Value("${app.data-retention.months:3}") int retentionMonths,
                            DatabaseResetState resetState) {
        this.bloodResultService = bloodResultService;
        this.resetState = resetState;
        this.retentionMonths = retentionMonths;
    }

    @Scheduled(cron = "${app.data-retention.cron:0 0 0 * * *}", zone = "${app.data-retention.zone:Europe/Istanbul}")
    public void deleteOldMeasurements() {
        if (resetState.isInProgress()) {
            log.info("Data retention skipped: database reset is in progress.");
            return;
        }
        LocalDateTime threshold = threshold();
        int deleted = bloodResultService.deleteAllCreatedBefore(threshold);
        log.info("Data retention: {} measurement(s) older than {} (UTC) deleted.", deleted, threshold);
    }

    /** Olcumler UTC kaydedildigi icin esik de UTC hesaplanir. */
    LocalDateTime threshold() {
        return CustomUTCTime.getUTCTime().minusMonths(retentionMonths);
    }

    public int getRetentionMonths() {
        return retentionMonths;
    }
}
