package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.cleaning.InvalidTransitionException;
import bg.tues.snowaudit.domain.cleaning.RecordStatus;
import bg.tues.snowaudit.domain.common.NotFoundException;
import bg.tues.snowaudit.domain.inspection.Decision;
import bg.tues.snowaudit.domain.inspection.InspectionDecision;
import bg.tues.snowaudit.domain.inspection.InspectionDecisionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static bg.tues.snowaudit.application.ServiceFixtures.CLOCK;
import static bg.tues.snowaudit.application.ServiceFixtures.MLADOST;
import static bg.tues.snowaudit.application.ServiceFixtures.NOW;
import static bg.tues.snowaudit.application.ServiceFixtures.object;
import static bg.tues.snowaudit.application.ServiceFixtures.suspicious;
import static bg.tues.snowaudit.application.ServiceFixtures.verified;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InspectionServiceTest {

    private static final Finding SECOND = new Finding("SECOND_RULE", "Втора находка");

    @Mock
    private CleaningRecordRepository records;
    @Mock
    private InspectionDecisionRepository decisions;

    private InspectionService service;
    private final CleaningObject stop = object(10L, MLADOST);

    @BeforeEach
    void setUp() {
        service = new InspectionService(records, decisions, CLOCK);
    }

    @Test
    void confirmingAViolation_closesTheRecordAndStoresTheDecision() {
        CleaningRecord record = suspicious(stop, NOW.minusSeconds(3600));
        when(records.findById(5L)).thenReturn(Optional.of(record));
        when(decisions.save(any())).then(returnsFirstArg());

        InspectionDecision decision = service.decide(5L, 3L, Decision.VIOLATION_CONFIRMED, "Потвърдено на място");

        assertEquals(RecordStatus.VIOLATION_CONFIRMED, record.getStatus());
        assertEquals(NOW, decision.getDecidedAt());
        assertEquals(3L, decision.getInspectorId());
        verify(records).save(record);
    }

    @Test
    void dismissing_makesTheObjectCountAsCleaned() {
        CleaningRecord record = suspicious(stop, NOW.minusSeconds(3600));
        when(records.findById(5L)).thenReturn(Optional.of(record));
        when(decisions.save(any())).then(returnsFirstArg());

        service.decide(5L, 3L, Decision.DISMISSED, null);

        assertEquals(RecordStatus.DISMISSED, record.getStatus());
    }

    @Test
    void aVerifiedRecordCannotBeDecided_andNothingIsStored() {
        when(records.findById(5L)).thenReturn(Optional.of(verified(stop, NOW)));

        assertThrows(InvalidTransitionException.class,
                () -> service.decide(5L, 3L, Decision.VIOLATION_CONFIRMED, null));
        verify(decisions, never()).save(any());
    }

    @Test
    void decidingAnUnknownRecord_fails() {
        when(records.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.decide(99L, 3L, Decision.DISMISSED, null));
    }

    @Test
    void queue_showsRecordsWithMoreFindingsFirst_thenTheOldest() {
        CleaningRecord olderOneFinding = suspicious(stop, NOW.minusSeconds(7200));
        CleaningRecord twoFindings = suspicious(stop, NOW.minusSeconds(60), ServiceFixtures.FINDING, SECOND);
        CleaningRecord newerOneFinding = suspicious(stop, NOW.minusSeconds(600));
        when(records.findByStatus(RecordStatus.SUSPICIOUS))
                .thenReturn(List.of(newerOneFinding, olderOneFinding, twoFindings));

        assertEquals(List.of(twoFindings, olderOneFinding, newerOneFinding), service.queue());
    }
}
