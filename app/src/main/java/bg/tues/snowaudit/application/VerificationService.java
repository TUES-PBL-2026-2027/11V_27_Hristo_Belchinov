package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.verification.EvidenceContext;
import bg.tues.snowaudit.domain.verification.SuspicionRule;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Runs every suspicion rule against a record. It does not know which rules exist:
 * Spring passes in all {@link SuspicionRule} beans, so a new rule needs no change here.
 */
@Service
public class VerificationService {

    private final EvidenceCollector evidenceCollector;
    private final List<SuspicionRule> rules;
    private final CleaningRecordRepository records;

    public VerificationService(EvidenceCollector evidenceCollector, List<SuspicionRule> rules,
                               CleaningRecordRepository records) {
        this.evidenceCollector = evidenceCollector;
        this.rules = List.copyOf(rules);
        this.records = records;
    }

    @Transactional
    public void verify(CleaningRecord record) {
        if (record.isFinal()) {
            // An inspector has already decided; new evidence no longer changes the record.
            return;
        }
        EvidenceContext evidence = evidenceCollector.collect(record);
        List<Finding> findings = rules.stream()
                .map(rule -> rule.evaluate(evidence))
                .flatMap(Optional::stream)
                .toList();
        record.applyFindings(findings);
        records.save(record);
    }

    /** Checks the object's latest record again, for example after a new citizen report. */
    @Transactional
    public void reverifyLatestFor(Long objectId) {
        records.findLatestForObject(objectId).ifPresent(this::verify);
    }
}
