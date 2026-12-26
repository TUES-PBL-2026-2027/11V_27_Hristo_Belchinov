package bg.tues.snowaudit.domain.verification;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.tracking.CrewType;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static bg.tues.snowaudit.domain.verification.EvidenceFixtures.evidence;
import static bg.tues.snowaudit.domain.verification.EvidenceFixtures.record;
import static bg.tues.snowaudit.domain.verification.EvidenceFixtures.report;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportsAfterCleaningRuleTest {

    private final ReportsAfterCleaningRule rule = new ReportsAfterCleaningRule();
    private final CleaningRecord record = record(CrewType.SNOWPLOW);

    @Test
    void firesWhenThreeDifferentCitizensReportWithinTheWindow() {
        var reports = List.of(
                report(1, Duration.ofMinutes(20)),
                report(2, Duration.ofMinutes(45)),
                report(3, Duration.ofMinutes(90)));

        Optional<Finding> finding = rule.evaluate(evidence(record, List.of(), reports));

        assertTrue(finding.isPresent());
        assertEquals(ReportsAfterCleaningRule.CODE, finding.get().ruleCode());
    }

    @Test
    void oneCitizenWithThreeReports_isNotEnough() {
        var reports = List.of(
                report(1, Duration.ofMinutes(10)),
                report(1, Duration.ofMinutes(20)),
                report(1, Duration.ofMinutes(30)));

        assertTrue(rule.evaluate(evidence(record, List.of(), reports)).isEmpty());
    }

    @Test
    void reportExactlyAtTheEndOfTheWindow_counts() {
        var reports = List.of(
                report(1, Duration.ofMinutes(10)),
                report(2, Duration.ofMinutes(20)),
                report(3, EvidenceSettings.OBSERVATION_WINDOW));

        assertTrue(rule.evaluate(evidence(record, List.of(), reports)).isPresent());
    }

    @Test
    void reportOneMinuteAfterTheWindow_doesNotCount() {
        var reports = List.of(
                report(1, Duration.ofMinutes(10)),
                report(2, Duration.ofMinutes(20)),
                report(3, EvidenceSettings.OBSERVATION_WINDOW.plusMinutes(1)));

        assertTrue(rule.evaluate(evidence(record, List.of(), reports)).isEmpty());
    }

    @Test
    void reportAtTheDeclaredMoment_doesNotCount() {
        var reports = List.of(
                report(1, Duration.ZERO),
                report(2, Duration.ofMinutes(20)),
                report(3, Duration.ofMinutes(30)));

        assertTrue(rule.evaluate(evidence(record, List.of(), reports)).isEmpty());
    }
}
