package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.DeclarationRejectedException;
import bg.tues.snowaudit.domain.cleaning.Finding;
import bg.tues.snowaudit.domain.cleaning.RecordStatus;
import bg.tues.snowaudit.domain.report.ReportType;
import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.verification.NoGpsCoverageRule;
import bg.tues.snowaudit.domain.verification.ReportsAfterCleaningRule;
import bg.tues.snowaudit.infrastructure.persistence.PostgisIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The whole verification flow with the real services and the real database. */
class VerificationFlowTest extends PostgisIntegrationTest {

    // An hour ago, so reports created "now" fall inside the two-hour observation window.
    private static final Instant CLEANED_AT = Instant.now().minus(Duration.ofHours(1)).truncatedTo(ChronoUnit.SECONDS);

    @Autowired
    private DeclareCleaningService declareCleaning;
    @Autowired
    private GpsTrackingService gpsTracking;
    @Autowired
    private SubmitReportService submitReport;
    @Autowired
    private CleaningRecordRepository records;

    @Test
    void declaringWithoutAnyGps_makesTheRecordSuspicious() {
        Crew crew = crew("Снегорин А-1");
        CleaningObject stop = object("Младост – спирка 1");

        CleaningRecord record = declareCleaning.declare(crew.getId(), stop.getId(), CLEANED_AT);

        assertEquals(RecordStatus.SUSPICIOUS, record.getStatus());
        assertTrue(ruleCodes(record).contains(NoGpsCoverageRule.CODE));
    }

    @Test
    void slowPassNearTheObject_isVerified_untilThreeCitizensComplain() {
        Crew crew = crew("Снегорин А-1");
        CleaningObject stop = object("Младост – спирка 1"); // POINT(23.3740 42.6505)
        gpsTracking.record(crew.getId(), List.of(
                new GpsReading(CLEANED_AT.minusSeconds(120), 42.65049, 23.37398, 8),
                new GpsReading(CLEANED_AT, 42.65050, 23.37400, 7),
                new GpsReading(CLEANED_AT.plusSeconds(120), 42.65051, 23.37402, 9)));

        Long recordId = declareCleaning.declare(crew.getId(), stop.getId(), CLEANED_AT).getId();
        flushAndClear();
        assertEquals(RecordStatus.VERIFIED, records.findById(recordId).orElseThrow().getStatus());

        for (int i = 0; i < 3; i++) {
            submitReport.submit(newCitizenId(), stop.getId(), ReportType.UNCLEANED, null, null);
        }
        flushAndClear();

        CleaningRecord reloaded = records.findById(recordId).orElseThrow();
        assertEquals(RecordStatus.SUSPICIOUS, reloaded.getStatus());
        assertEquals(List.of(ReportsAfterCleaningRule.CODE), ruleCodes(reloaded));
    }

    @Test
    void aCrewCannotDeclareInAnotherContractorsDistrict() {
        Crew crewOfB = crew("Снегорин Б-1");
        CleaningObject stopInMladost = object("Младост – спирка 1");

        assertThrows(DeclarationRejectedException.class,
                () -> declareCleaning.declare(crewOfB.getId(), stopInMladost.getId(), CLEANED_AT));
    }

    private static List<String> ruleCodes(CleaningRecord record) {
        return record.getFindings().stream().map(Finding::ruleCode).toList();
    }
}
