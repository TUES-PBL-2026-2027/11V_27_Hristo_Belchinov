package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.RecordStatus;
import bg.tues.snowaudit.domain.common.NotFoundException;
import bg.tues.snowaudit.domain.inspection.Decision;
import bg.tues.snowaudit.domain.inspection.InspectionDecision;
import bg.tues.snowaudit.domain.inspection.InspectionDecisionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;

/** UC6 and UC7: the inspector's queue of suspicious records and the decisions on them. */
@Service
public class InspectionService {

    private static final Comparator<CleaningRecord> MOST_SUSPICIOUS_FIRST =
            Comparator.comparingInt((CleaningRecord r) -> r.getFindings().size()).reversed()
                    .thenComparing(CleaningRecord::getDeclaredAt);

    private final CleaningRecordRepository records;
    private final InspectionDecisionRepository decisions;
    private final Clock clock;

    public InspectionService(CleaningRecordRepository records, InspectionDecisionRepository decisions,
                             Clock clock) {
        this.records = records;
        this.decisions = decisions;
        this.clock = clock;
    }

    /** Suspicious records, the ones with the most findings first, then the oldest first. */
    @Transactional(readOnly = true)
    public List<CleaningRecord> queue() {
        return records.findByStatus(RecordStatus.SUSPICIOUS).stream()
                .sorted(MOST_SUSPICIOUS_FIRST)
                .toList();
    }

    /**
     * Records the inspector's decision. The record's state decides whether this is allowed:
     * only a suspicious record can be decided, and only once.
     *
     * @param note optional comment, may be null
     */
    @Transactional
    public InspectionDecision decide(Long recordId, Long inspectorId, Decision decision, String note) {
        CleaningRecord record = records.findById(recordId)
                .orElseThrow(() -> new NotFoundException("Cleaning record", recordId));

        switch (decision) {
            case VIOLATION_CONFIRMED -> record.confirmViolation();
            case DISMISSED -> record.dismiss();
        }
        records.save(record);
        return decisions.save(new InspectionDecision(record, inspectorId, decision, note, clock.instant()));
    }
}
