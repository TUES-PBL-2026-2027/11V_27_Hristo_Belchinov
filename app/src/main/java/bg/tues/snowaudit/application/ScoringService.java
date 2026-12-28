package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.organization.ContractorRepository;
import bg.tues.snowaudit.domain.organization.DistrictRepository;
import bg.tues.snowaudit.domain.scoring.ReliabilityScore;
import bg.tues.snowaudit.domain.scoring.ScoreCalculator;
import bg.tues.snowaudit.domain.scoring.ScoreInput;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

/** UC8: ranks districts or contractors by their reliability score for a period. */
@Service
public class ScoringService {

    private static final Comparator<GroupScore> BEST_FIRST =
            Comparator.comparingInt((GroupScore g) -> g.score().value()).reversed();

    private final DistrictRepository districts;
    private final ContractorRepository contractors;
    private final CleaningObjectRepository objects;
    private final CleaningRecordRepository records;
    private final ScoreCalculator calculator;

    public ScoringService(DistrictRepository districts, ContractorRepository contractors,
                          CleaningObjectRepository objects, CleaningRecordRepository records,
                          ScoreCalculator calculator) {
        this.districts = districts;
        this.contractors = contractors;
        this.objects = objects;
        this.records = records;
        this.calculator = calculator;
    }

    /** Scores for every district that has objects, best first, for records declared in [from, to). */
    @Transactional(readOnly = true)
    public List<GroupScore> scoreDistricts(Instant from, Instant to) {
        checkPeriod(from, to);
        return districts.findAll().stream()
                .map(d -> Map.entry(d, objects.findByDistrictId(d.getId())))
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> new GroupScore(entry.getKey().getId(), entry.getKey().getName(), score(
                        entry.getValue(),
                        records.findForDistrictBetween(entry.getKey().getId(), from, to))))
                .sorted(BEST_FIRST)
                .toList();
    }

    /** Scores for every contractor that serves at least one object, best first. */
    @Transactional(readOnly = true)
    public List<GroupScore> scoreContractors(Instant from, Instant to) {
        checkPeriod(from, to);
        return contractors.findAll().stream()
                .map(c -> Map.entry(c, objects.findByContractorId(c.getId())))
                .filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> new GroupScore(entry.getKey().getId(), entry.getKey().getName(), score(
                        entry.getValue(),
                        records.findForContractorBetween(entry.getKey().getId(), from, to))))
                .sorted(BEST_FIRST)
                .toList();
    }

    /** An object counts as cleaned when its latest record in the period says so. */
    private ReliabilityScore score(List<CleaningObject> groupObjects, List<CleaningRecord> groupRecords) {
        Map<Long, CleaningRecord> latestPerObject = groupRecords.stream()
                .collect(Collectors.toMap(
                        r -> r.getObject().getId(),
                        r -> r,
                        BinaryOperator.maxBy(Comparator.comparing(CleaningRecord::getDeclaredAt))));

        int cleaned = (int) groupObjects.stream()
                .map(o -> latestPerObject.get(o.getId()))
                .filter(r -> r != null && r.countsAsCleaned())
                .count();
        int flagged = (int) groupRecords.stream().filter(CleaningRecord::isFlagged).count();

        return calculator.calculate(new ScoreInput(groupObjects.size(), cleaned, groupRecords.size(), flagged));
    }

    private static void checkPeriod(Instant from, Instant to) {
        if (!from.isBefore(to)) {
            throw new IllegalArgumentException("The period must start before it ends");
        }
    }
}
