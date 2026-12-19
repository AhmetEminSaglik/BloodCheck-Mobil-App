package com.ahmeteminsaglik.ws.dataaccess.diabetic;

import com.ahmeteminsaglik.ws.model.bloodresult.BloodResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BloodResultRepository extends JpaRepository<BloodResult, Long> {

    List<BloodResult> findAllPatientByOrderByIdDesc();

    List<BloodResult> findAllByPatientIdAndCreatedAtAfterOrderByIdDesc(
            long patientId, LocalDateTime time);

    List<BloodResult> findAllBloodResultByPatientIdOrderByIdDesc(long patientId);

    long countByCreatedAtAfter(LocalDateTime time);

    /** Hasta basina olcum sayisi ve son olcum zamani: [patientId, count, max(createdAt)] */
    @Query("SELECT b.patientId, COUNT(b), MAX(b.createdAt) FROM BloodResult b GROUP BY b.patientId")
    List<Object[]> countAndLastGroupByPatientId();

    /** Verilen zamandan eski tum olcumleri tek sorguda siler; silinen kayit sayisini dondurur. */
    @Modifying
    @Query("DELETE FROM BloodResult b WHERE b.createdAt < :time")
    int deleteAllCreatedBefore(@Param("time") LocalDateTime time);

    @Modifying
    @Query("DELETE FROM BloodResult b WHERE b.patientId = :patientId")
    int deleteAllByPatientId(@Param("patientId") long patientId);

    @Modifying
    @Query(value = "ALTER TABLE blood_results AUTO_INCREMENT = 1", nativeQuery = true)
    void resetAutoIncrement();
}
