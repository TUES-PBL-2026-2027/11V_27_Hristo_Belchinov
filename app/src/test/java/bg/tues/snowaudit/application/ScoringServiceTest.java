package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.organization.ContractorRepository;
import bg.tues.snowaudit.domain.organization.DistrictRepository;
import bg.tues.snowaudit.domain.scoring.ScoreCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static bg.tues.snowaudit.application.ServiceFixtures.CONTRACTOR_A;
import static bg.tues.snowaudit.application.ServiceFixtures.CONTRACTOR_B;
import static bg.tues.snowaudit.application.ServiceFixtures.MLADOST;
import static bg.tues.snowaudit.application.ServiceFixtures.NOW;
import static bg.tues.snowaudit.application.ServiceFixtures.object;
import static bg.tues.snowaudit.application.ServiceFixtures.suspicious;
import static bg.tues.snowaudit.application.ServiceFixtures.verified;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoringServiceTest {

    private static final Instant FROM = NOW.minusSeconds(86_400);

    @Mock
    private DistrictRepository districts;
    @Mock
    private ContractorRepository contractors;
    @Mock
    private CleaningObjectRepository objects;
    @Mock
    private CleaningRecordRepository records;

    private ScoringService service;

    @BeforeEach
    void setUp() {
        service = new ScoringService(districts, contractors, objects, records, new ScoreCalculator());
    }

    @Test
    void districtScore_usesTheLatestRecordOfEachObject() {
        CleaningObject cleanedLater = object(10L, MLADOST);
        CleaningObject neverCleaned = object(11L, MLADOST);
        when(districts.findAll()).thenReturn(List.of(MLADOST));
        when(objects.findByDistrictId(MLADOST.getId())).thenReturn(List.of(cleanedLater, neverCleaned));
        when(records.findForDistrictBetween(MLADOST.getId(), FROM, NOW)).thenReturn(List.of(
                suspicious(cleanedLater, NOW.minusSeconds(7200)),
                verified(cleanedLater, NOW.minusSeconds(3600))));

        List<GroupScore> scores = service.scoreDistricts(FROM, NOW);

        // coverage 1/2, trustworthiness 1 - 1/2 -> 50
        assertEquals(1, scores.size());
        assertEquals("Младост", scores.get(0).name());
        assertEquals(50, scores.get(0).score().value());
    }

    @Test
    void contractorsWithoutObjects_areLeftOut() {
        when(contractors.findAll()).thenReturn(List.of(CONTRACTOR_A, CONTRACTOR_B));
        when(objects.findByContractorId(CONTRACTOR_A.getId())).thenReturn(List.of(object(10L, MLADOST)));
        when(objects.findByContractorId(CONTRACTOR_B.getId())).thenReturn(List.of());
        when(records.findForContractorBetween(CONTRACTOR_A.getId(), FROM, NOW)).thenReturn(List.of());

        List<GroupScore> scores = service.scoreContractors(FROM, NOW);

        assertEquals(List.of(CONTRACTOR_A.getName()), scores.stream().map(GroupScore::name).toList());
    }

    @Test
    void aPeriodThatDoesNotMoveForward_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.scoreDistricts(NOW, NOW));
    }
}
