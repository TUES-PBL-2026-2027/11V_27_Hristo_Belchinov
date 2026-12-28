package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.cleaning.RecordStatus;
import bg.tues.snowaudit.domain.tracking.Crew;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CleaningRecordRepositoryTest extends PostgisIntegrationTest {

    private static final Instant MORNING = Instant.parse("2026-12-28T08:00:00Z");
    private static final Finding TOO_FAST = new Finding("TOO_FAST", "Твърде бързо");
    private static final Finding NO_GPS = new Finding("NO_GPS_COVERAGE", "Няма GPS");

    @Autowired
    private CleaningRecordRepository records;

    @Test
    void statusAndFindings_surviveAReload() {
        CleaningRecord record = new CleaningRecord(object("Младост – спирка 1"), crew("Снегорин А-1"), MORNING);
        record.applyFindings(List.of(TOO_FAST));
        Long id = records.save(record).getId();
        flushAndClear();

        CleaningRecord loaded = records.findById(id).orElseThrow();

        assertEquals(RecordStatus.SUSPICIOUS, loaded.getStatus());
        assertEquals(List.of(TOO_FAST), loaded.getFindings());
    }

    @Test
    void runningTheSameRuleAgain_addsOnlyTheNewFinding() {
        CleaningRecord record = new CleaningRecord(object("Младост – спирка 1"), crew("Снегорин А-1"), MORNING);
        record.applyFindings(List.of(TOO_FAST));
        Long id = records.save(record).getId();
        flushAndClear();

        CleaningRecord loaded = records.findById(id).orElseThrow();
        loaded.applyFindings(List.of(TOO_FAST, NO_GPS));
        records.save(loaded);
        flushAndClear();

        assertEquals(2, records.findById(id).orElseThrow().getFindings().size());
    }

    @Test
    void findLatestForObject_returnsTheMostRecentlyDeclaredRecord() {
        CleaningObject stop = object("Младост – спирка 1");
        Crew crew = crew("Снегорин А-1");
        records.save(new CleaningRecord(stop, crew, MORNING));
        CleaningRecord later = records.save(new CleaningRecord(stop, crew, MORNING.plusSeconds(3600)));
        flushAndClear();

        assertEquals(later.getId(), records.findLatestForObject(stop.getId()).orElseThrow().getId());
    }

    @Test
    void findForContractorBetween_keepsOnlyThatContractorsCrewsInThePeriod() {
        Crew crewA = crew("Снегорин А-1");
        Crew crewB = crew("Снегорин Б-1");
        CleaningRecord inside = records.save(new CleaningRecord(object("Младост – спирка 1"), crewA, MORNING));
        records.save(new CleaningRecord(object("Люлин – спирка 1"), crewB, MORNING));
        records.save(new CleaningRecord(object("Младост – тротоар 1"), crewA, MORNING.plusSeconds(86_400)));
        flushAndClear();

        List<CleaningRecord> found = records.findForContractorBetween(
                crewA.getContractor().getId(), MORNING, MORNING.plusSeconds(3600));

        assertEquals(List.of(inside.getId()), found.stream().map(CleaningRecord::getId).toList());
    }
}
