package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.DeclarationRejectedException;
import bg.tues.snowaudit.domain.common.NotFoundException;
import bg.tues.snowaudit.domain.organization.District;
import bg.tues.snowaudit.domain.tracking.CrewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static bg.tues.snowaudit.application.ServiceFixtures.CLOCK;
import static bg.tues.snowaudit.application.ServiceFixtures.CREW_A;
import static bg.tues.snowaudit.application.ServiceFixtures.LYULIN;
import static bg.tues.snowaudit.application.ServiceFixtures.MLADOST;
import static bg.tues.snowaudit.application.ServiceFixtures.NOW;
import static bg.tues.snowaudit.application.ServiceFixtures.object;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeclareCleaningServiceTest {

    @Mock
    private CrewRepository crews;
    @Mock
    private CleaningObjectRepository objects;
    @Mock
    private CleaningRecordRepository records;
    @Mock
    private VerificationService verification;

    private DeclareCleaningService service;

    @BeforeEach
    void setUp() {
        service = new DeclareCleaningService(crews, objects, records, verification, CLOCK);
    }

    private CleaningObject givenObject(Long id, District district) {
        CleaningObject object = object(id, district);
        when(crews.findById(1L)).thenReturn(Optional.of(CREW_A));
        when(objects.findById(id)).thenReturn(Optional.of(object));
        return object;
    }

    @Test
    void declare_savesTheRecordAndVerifiesItRightAway() {
        CleaningObject stop = givenObject(10L, MLADOST);
        when(records.save(any())).then(returnsFirstArg());
        Instant cleanedAt = NOW.minusSeconds(600);

        CleaningRecord record = service.declare(1L, 10L, cleanedAt);

        assertSame(stop, record.getObject());
        assertEquals(cleanedAt, record.getDeclaredAt());
        verify(verification).verify(record);
    }

    @Test
    void declare_rejectsAnObjectOutsideTheCrewsDistricts() {
        givenObject(20L, LYULIN);

        assertThrows(DeclarationRejectedException.class, () -> service.declare(1L, 20L, NOW));
        verify(records, never()).save(any());
    }

    @Test
    void declare_rejectsACleaningTimeInTheFuture() {
        givenObject(10L, MLADOST);

        assertThrows(DeclarationRejectedException.class, () -> service.declare(1L, 10L, NOW.plusSeconds(60)));
        verify(records, never()).save(any());
    }

    @Test
    void declare_failsForAnUnknownCrew() {
        when(crews.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.declare(99L, 10L, NOW));
        verifyNoInteractions(records, verification);
    }
}
