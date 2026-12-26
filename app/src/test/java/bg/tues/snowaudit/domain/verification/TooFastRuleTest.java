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

class TooFastRuleTest {

    private final TooFastRule rule = new TooFastRule();

    @Test
    void firesWhenSnowplowMedianIsAboveItsLimit() {
        CleaningRecord record = record(CrewType.SNOWPLOW);

        Optional<Finding> finding = rule.evaluate(evidence(record, pointsWithSpeeds(record, 55, 60, 65), List.of()));

        assertTrue(finding.isPresent());
        assertEquals(TooFastRule.CODE, finding.get().ruleCode());
    }

    @Test
    void staysSilentAtExactlyTheLimit() {
        CleaningRecord record = record(CrewType.SNOWPLOW);

        assertTrue(rule.evaluate(evidence(record, pointsWithSpeeds(record, 30, 40, 50), List.of())).isEmpty());
    }

    @Test
    void oneFastPointDoesNotDecideAlone() {
        CleaningRecord record = record(CrewType.SNOWPLOW);

        assertTrue(rule.evaluate(evidence(record, pointsWithSpeeds(record, 15, 18, 90), List.of())).isEmpty());
    }

    @Test
    void usesTheLimitOfTheCrewType() {
        CleaningRecord footTeam = record(CrewType.FOOT_TEAM);

        assertTrue(rule.evaluate(evidence(footTeam, pointsWithSpeeds(footTeam, 25, 30, 35), List.of())).isPresent());
    }

    @Test
    void staysSilentWithoutPoints() {
        CleaningRecord record = record(CrewType.SNOWPLOW);

        assertTrue(rule.evaluate(evidence(record, List.of(), List.of())).isEmpty());
    }

    @Test
    void medianOfEvenCount_isTheAverageOfTheTwoMiddleValues() {
        CleaningRecord record = record(CrewType.SNOWPLOW);

        assertEquals(25.0, TooFastRule.medianSpeed(pointsWithSpeeds(record, 40, 10, 30, 20)), 1e-9);
    }
}
