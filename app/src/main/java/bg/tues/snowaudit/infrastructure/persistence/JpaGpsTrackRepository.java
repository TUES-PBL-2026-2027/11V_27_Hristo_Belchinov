package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.tracking.GpsPoint;
import bg.tues.snowaudit.domain.tracking.GpsTrackRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.time.Instant;
import java.util.List;

interface JpaGpsTrackRepository extends Repository<GpsPoint, Long>, GpsTrackRepository {

    /**
     * Native SQL because JPQL has no spatial functions. The crew and time conditions use the
     * (crew_id, recorded_at) index; ST_DWithin on geography measures metres and uses the GiST index.
     */
    @Override
    @Query(value = """
            SELECT g.id, g.crew_id, g.recorded_at, g.lat, g.lon, g.speed_kmh
            FROM gps_point g
            JOIN cleaning_object o ON o.id = :objectId
            WHERE g.crew_id = :crewId
              AND g.recorded_at BETWEEN :from AND :to
              AND ST_DWithin(g.location, CAST(o.geom AS geography), :radiusMeters)
            ORDER BY g.recorded_at
            """, nativeQuery = true)
    List<GpsPoint> findNearObject(Long crewId, Long objectId, Instant from, Instant to, int radiusMeters);
}
