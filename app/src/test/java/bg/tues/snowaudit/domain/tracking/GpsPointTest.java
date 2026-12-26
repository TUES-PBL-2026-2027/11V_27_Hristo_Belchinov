package bg.tues.snowaudit.domain.tracking;

import bg.tues.snowaudit.domain.organization.Contractor;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GpsPointTest {

    private static final Crew CREW = new Crew("Снегорин А-1", CrewType.SNOWPLOW, new Contractor("Фирма А (демо)"));
    private static final Instant NOW = Instant.parse("2026-12-26T08:00:00Z");

    @Test
    void validPoint_keepsItsValues() {
        GpsPoint point = new GpsPoint(CREW, NOW, 42.6505, 23.3741, 12.5);

        assertEquals(42.6505, point.getLat(), 1e-9);
        assertEquals(12.5, point.getSpeedKmh(), 1e-9);
    }

    @Test
    void coordinatesOutsideTheEarth_areRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GpsPoint(CREW, NOW, 91, 23.37, 10));
        assertThrows(IllegalArgumentException.class, () -> new GpsPoint(CREW, NOW, 42.65, -181, 10));
    }

    @Test
    void negativeSpeed_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GpsPoint(CREW, NOW, 42.65, 23.37, -1));
    }
}
