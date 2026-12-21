package com.ahmeteminsaglik.ws.business.concretes.retention;

import com.ahmeteminsaglik.ws.business.concretes.database.DatabaseResetState;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class DataRetentionJobTest {

    @Test
    void deletesMeasurementsOlderThanConfiguredMonths() {
        BloodResultService service = mock(BloodResultService.class);
        DataRetentionJob job = new DataRetentionJob(service, 3, new DatabaseResetState());

        LocalDateTime before = LocalDateTime.now().minusMonths(3).minusDays(1);
        LocalDateTime after = LocalDateTime.now().minusMonths(3).plusDays(1);
        job.deleteOldMeasurements();

        ArgumentCaptor<LocalDateTime> captor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(service).deleteAllCreatedBefore(captor.capture());
        // Esik UTC'de ~3 ay once; saat dilimi farki 1 gunden az oldugu icin bu aralikta olmali
        assertTrue(captor.getValue().isAfter(before) && captor.getValue().isBefore(after));
    }
}
