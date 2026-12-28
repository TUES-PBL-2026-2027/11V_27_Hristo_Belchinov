package bg.tues.snowaudit.domain.tracking;

import java.time.Instant;
import java.util.List;

public interface GpsTrackRepository {

    GpsPoint save(GpsPoint point);

    /**
     * GPS points of one crew that are within {@code radiusMeters} of an object
     * and were recorded between {@code from} and {@code to} (inclusive), oldest first.
     */
    List<GpsPoint> findNearObject(Long crewId, Long objectId, Instant from, Instant to, int radiusMeters);
}
