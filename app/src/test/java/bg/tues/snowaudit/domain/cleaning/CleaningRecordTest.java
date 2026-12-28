package bg.tues.snowaudit.domain.cleaning;

import bg.tues.snowaudit.domain.organization.Contractor;
import bg.tues.snowaudit.domain.organization.District;
import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.tracking.CrewType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CleaningRecordTest {

    private static final Finding TOO_FAST = new Finding("TOO_FAST", "Median speed 62 km/h, limit 40 km/h");
    private static final Finding NO_GPS = new Finding("NO_GPS_COVERAGE", "1 GPS point near the object, need 3");

    private static CleaningRecord newRecord() {
        Contractor contractor = new Contractor("Фирма А (демо)");
        District district = new District("Младост", contractor);
        return new CleaningRecord(
                new CleaningObject("Младост – спирка 1", ObjectType.BUS_STOP, district),
                new Crew("Снегорин А-1", CrewType.SNOWPLOW, contractor),
                Instant.parse("2026-12-24T08:00:00Z"));
    }

    private static CleaningRecord suspiciousRecord() {
        CleaningRecord record = newRecord();
        record.applyFindings(List.of(TOO_FAST));
        return record;
    }

    @Test
    void newRecord_isDeclared_andNotYetCountedAsCleaned() {
        CleaningRecord record = newRecord();

        assertEquals(RecordStatus.DECLARED, record.getStatus());
        assertFalse(record.countsAsCleaned());
        assertFalse(record.isFinal());
    }

    @Test
    void declaredRecord_withoutFindings_becomesVerified() {
        CleaningRecord record = newRecord();

        record.applyFindings(List.of());

        assertEquals(RecordStatus.VERIFIED, record.getStatus());
        assertTrue(record.countsAsCleaned());
    }

    @Test
    void declaredRecord_withFindings_becomesSuspicious() {
        CleaningRecord record = newRecord();

        record.applyFindings(List.of(TOO_FAST));

        assertEquals(RecordStatus.SUSPICIOUS, record.getStatus());
        assertEquals(List.of(TOO_FAST), record.getFindings());
        assertFalse(record.countsAsCleaned());
        assertTrue(record.isFlagged());
    }

    @Test
    void verifiedRecord_becomesSuspicious_whenNewEvidenceArrives() {
        CleaningRecord record = newRecord();
        record.applyFindings(List.of());

        record.applyFindings(List.of(NO_GPS));

        assertEquals(RecordStatus.SUSPICIOUS, record.getStatus());
    }

    @Test
    void suspiciousRecord_staysSuspicious_whenAnotherRunFindsNothing() {
        CleaningRecord record = suspiciousRecord();

        record.applyFindings(List.of());

        assertEquals(RecordStatus.SUSPICIOUS, record.getStatus());
        assertEquals(List.of(TOO_FAST), record.getFindings());
    }

    @Test
    void sameRule_isRecordedOnlyOnce() {
        CleaningRecord record = suspiciousRecord();

        record.applyFindings(List.of(TOO_FAST, NO_GPS));

        assertEquals(List.of(TOO_FAST, NO_GPS), record.getFindings());
    }

    @Test
    void suspiciousRecord_canBeConfirmedAsViolation() {
        CleaningRecord record = suspiciousRecord();

        record.confirmViolation();

        assertEquals(RecordStatus.VIOLATION_CONFIRMED, record.getStatus());
        assertFalse(record.countsAsCleaned());
        assertTrue(record.isFlagged());
        assertTrue(record.isFinal());
    }

    @Test
    void suspiciousRecord_canBeDismissed_andThenCountsAsCleaned() {
        CleaningRecord record = suspiciousRecord();

        record.dismiss();

        assertEquals(RecordStatus.DISMISSED, record.getStatus());
        assertTrue(record.countsAsCleaned());
        assertFalse(record.isFlagged());
        assertTrue(record.isFinal());
    }

    @Test
    void verifiedRecord_cannotBeConfirmedAsViolation() {
        CleaningRecord record = newRecord();
        record.applyFindings(List.of());

        assertThrows(InvalidTransitionException.class, record::confirmViolation);
        assertEquals(RecordStatus.VERIFIED, record.getStatus());
    }

    @Test
    void declaredRecord_cannotBeDismissed() {
        CleaningRecord record = newRecord();

        assertThrows(InvalidTransitionException.class, record::dismiss);
    }

    @Test
    void finalRecord_rejectsAnotherDecision() {
        CleaningRecord record = suspiciousRecord();
        record.confirmViolation();

        assertThrows(InvalidTransitionException.class, record::dismiss);
        assertThrows(InvalidTransitionException.class, record::confirmViolation);
    }

    @Test
    void finalRecord_rejectsVerification_andKeepsItsFindings() {
        CleaningRecord record = suspiciousRecord();
        record.dismiss();

        assertThrows(InvalidTransitionException.class, () -> record.applyFindings(List.of(NO_GPS)));
        assertEquals(List.of(TOO_FAST), record.getFindings());
    }

    @Test
    void findingsList_cannotBeChangedFromOutside() {
        CleaningRecord record = suspiciousRecord();

        assertThrows(UnsupportedOperationException.class, () -> record.getFindings().clear());
    }

    @Test
    void finding_requiresRuleCodeAndExplanation() {
        assertThrows(IllegalArgumentException.class, () -> new Finding(" ", "reason"));
        assertThrows(IllegalArgumentException.class, () -> new Finding("TOO_FAST", ""));
    }
}
