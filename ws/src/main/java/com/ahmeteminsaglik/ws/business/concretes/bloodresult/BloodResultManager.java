package com.ahmeteminsaglik.ws.business.concretes.bloodresult;

import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultAssessmentService;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultParseService;
import com.ahmeteminsaglik.ws.business.abstracts.bloodresult.BloodResultService;
import com.ahmeteminsaglik.ws.dataaccess.diabetic.BloodResultRepository;
import com.ahmeteminsaglik.ws.model.bloodresult.BloodResult;
import com.ahmeteminsaglik.ws.utility.CustomUTCTime;
import com.ahmeteminsaglik.ws.utility.exception.response.InvalidRequestedBloodResultDateException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BloodResultManager implements BloodResultService {
    static final int ONE_DAY_MINUTES = 60 * 24;
    static final int ONE_WEEK_MINUTES = ONE_DAY_MINUTES * 7;
    static final int ONE_MONTH_MINUTES = ONE_DAY_MINUTES * 30;
    static final int SIX_MONTHS_MINUTES = ONE_MONTH_MINUTES * 6;

    private final BloodResultRepository repository;
    private final BloodResultParseService parseService;
    private final BloodResultAssessmentService assessmentService;

    public BloodResultManager(BloodResultRepository repository, BloodResultParseService parseService, BloodResultAssessmentService assessmentService) {
        this.repository = repository;
        this.parseService = parseService;
        this.assessmentService = assessmentService;
    }

    @Override
    public BloodResult save(BloodResult bloodResult) {
        return repository.save(bloodResult);
    }

    @Override
    public BloodResult saveAndAssess(BloodResult bloodResult) {
        BloodResult saved = repository.save(bloodResult);
        assessmentService.assessToSendFcmMsg(saved);
        return saved;
    }

    @Override
    public List<BloodResult> saveList(List<BloodResult> list) {
        return repository.saveAll(list);
    }

    @Override
    public List<BloodResult> findAll() {
        return repository.findAll();
    }

    @Override
    public List<BloodResult> findAllByPatientIdAndCreatedAtAfter(long patientId, LocalDateTime time) {
        return repository.findAllByPatientIdAndCreatedAtAfterOrderByIdDesc(patientId, time);
    }

    @Override
    public List<BloodResult> findAllByPatientIdInLastMinutes(long patientId, int minutes) {
        if (minutes > SIX_MONTHS_MINUTES) {
            throw new InvalidRequestedBloodResultDateException(minutes);
        }
        LocalDateTime time = CustomUTCTime.getUTCTime().minusMinutes(minutes);
        return findAllByPatientIdAndCreatedAtAfter(patientId, time);
    }

    @Override
    public List<BloodResult> findDailyResults(long patientId) {
        return parseService.parseToDaily(findAllByPatientIdInLastMinutes(patientId, ONE_DAY_MINUTES));
    }

    @Override
    public List<BloodResult> findWeeklyResults(long patientId) {
        return parseService.parseToWeekly(findAllByPatientIdInLastMinutes(patientId, ONE_WEEK_MINUTES));
    }

    @Override
    public List<BloodResult> findMonthlyResults(long patientId) {
        return parseService.parseToMonthly(findAllByPatientIdInLastMinutes(patientId, ONE_MONTH_MINUTES));
    }

    @Override
    public List<BloodResult> findSixMonthResults(long patientId) {
        return findAllByPatientIdInLastMinutes(patientId, SIX_MONTHS_MINUTES);
    }

    @Override
    public List<BloodResult> findAllBloodResultByPatientId(long patientId) {
        return repository.findAllBloodResultByPatientIdOrderByIdDesc(patientId);
    }

    @Override
    public List<BloodResult> findAllPatientByOrderByIdDesc() {
        return repository.findAllPatientByOrderByIdDesc();
    }

    @Override
    @Transactional
    public void deleteAll() {
        repository.deleteAll();
        repository.resetAutoIncrement();
    }
}
