package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.tracking.GpsPoint;
import bg.tues.snowaudit.domain.tracking.GpsTrackRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GpsTrackRepositoryTest extends PostgisIntegrationTest {

    private static final Instant DECLARED_AT = Instant.parse("2026-12-28T08:00:00Z");
    private static final Duration WINDOW = Duration.ofMinutes(30);

    @Autowired
    private GpsTrackRepository gpsTrack;

    @Test
    void findNearObject_keepsOnlyThisCrewsPointsNearTheObjectInsideTheWindow() {
        Crew plowA = crew("Снегорин А-1");
        Crew plowB = crew("Снегорин Б-1");
        CleaningObject stop = object("Младост – спирка 1"); // POINT(23.3740 42.6505)

        GpsPoint near = gpsTrack.save(new GpsPoint(plowA, DECLARED_AT, 42.65052, 23.37402, 12));
        gpsTrack.save(new GpsPoint(plowA, DECLARED_AT.plusSeconds(10), 42.65140, 23.37400, 12));   // ~100 m away
        gpsTrack.save(new GpsPoint(plowA, DECLARED_AT.plus(Duration.ofMinutes(40)), 42.65052, 23.37402, 12));
        gpsTrack.save(new GpsPoint(plowB, DECLARED_AT, 42.65052, 23.37402, 12));                   // other crew
        flushAndClear();

        List<GpsPoint> found = gpsTrack.findNearObject(plowA.getId(), stop.getId(),
                DECLARED_AT.minus(WINDOW), DECLARED_AT.plus(WINDOW), 25);

        assertEquals(List.of(near.getId()), found.stream().map(GpsPoint::getId).toList());
    }

    @Test
    void pointsAreReturnedOldestFirst_withTheirSpeed() {
        Crew plowA = crew("Снегорин А-1");
        CleaningObject stop = object("Младост – спирка 1");
        gpsTrack.save(new GpsPoint(plowA, DECLARED_AT.plusSeconds(20), 42.6505, 23.3740, 14.5));
        gpsTrack.save(new GpsPoint(plowA, DECLARED_AT, 42.6505, 23.3740, 11.0));
        flushAndClear();

        List<GpsPoint> found = gpsTrack.findNearObject(plowA.getId(), stop.getId(),
                DECLARED_AT.minus(WINDOW), DECLARED_AT.plus(WINDOW), 25);

        assertEquals(List.of(11.0, 14.5), found.stream().map(GpsPoint::getSpeedKmh).toList());
    }
}
