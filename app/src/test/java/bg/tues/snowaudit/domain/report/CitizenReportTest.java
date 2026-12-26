package bg.tues.snowaudit.domain.report;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.ObjectType;
import bg.tues.snowaudit.domain.organization.Contractor;
import bg.tues.snowaudit.domain.organization.District;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CitizenReportTest {

    private static final CleaningObject STOP = new CleaningObject("Младост – спирка 1", ObjectType.BUS_STOP,
            new District("Младост", new Contractor("Фирма А (демо)")));
    private static final Instant NOW = Instant.parse("2026-12-26T09:00:00Z");

    private static CitizenReport report(String description, String photoUrl) {
        return new CitizenReport(STOP, 7L, ReportType.UNCLEANED, description, photoUrl, NOW);
    }

    @Test
    void descriptionAndPhoto_areOptional() {
        assertDoesNotThrow(() -> report(null, null));
    }

    @Test
    void photoUrl_mustBeHttpOrHttps() {
        assertDoesNotThrow(() -> report(null, "https://example.com/snow.jpg"));
        assertThrows(IllegalArgumentException.class, () -> report(null, "ftp://example.com/snow.jpg"));
    }

    @Test
    void tooLongDescription_isRejected() {
        String tooLong = "a".repeat(CitizenReport.MAX_TEXT_LENGTH + 1);

        assertThrows(IllegalArgumentException.class, () -> report(tooLong, null));
    }
}
