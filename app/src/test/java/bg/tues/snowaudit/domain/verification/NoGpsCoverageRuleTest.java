package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.tracking.CrewType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static bg.tues.snowaudit.domain.verification.EvidenceFixtures.evidence;
import static bg.tues.snowaudit.domain.verification.EvidenceFixtures.pointsWithSpeeds;
import static bg.tues.snowaudit.domain.verification.EvidenceFixtures.record;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoGpsCoverageRuleTest {

    private final NoGpsCoverageRule rule = new NoGpsCoverageRule();
    private final CleaningRecord record = record(CrewType.SNOWPLOW);

    @Test
    void firesWhenThereAreNoPointsAtAll() {
        Optional<Finding> finding = rule.evaluate(evidence(record, List.of(), List.of()));

        assertTrue(finding.isPresent());
        assertEquals(NoGpsCoverageRule.CODE, finding.get().ruleCode());
    }

    @Test
    void firesWithOnePointLessThanTheMinimum() {
        var points = pointsWithSpeeds(record, 10, 12);

        assertTrue(rule.evaluate(evidence(record, points, List.of())).isPresent());
    }

    @Test
    void staysSilentAtExactlyTheMinimum() {
        var points = pointsWithSpeeds(record, 10, 12, 14);

        assertTrue(rule.evaluate(evidence(record, points, List.of())).isEmpty());
    }
}
