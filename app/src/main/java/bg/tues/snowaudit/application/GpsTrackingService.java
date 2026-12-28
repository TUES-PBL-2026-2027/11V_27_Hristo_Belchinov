package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.common.NotFoundException;
import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.tracking.CrewRepository;
import bg.tues.snowaudit.domain.tracking.GpsPoint;
import bg.tues.snowaudit.domain.tracking.GpsTrackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** UC4: stores a batch of GPS readings from a crew's device. */
@Service
public class GpsTrackingService {

    private final CrewRepository crews;
    private final GpsTrackRepository gpsTrack;

    public GpsTrackingService(CrewRepository crews, GpsTrackRepository gpsTrack) {
        this.crews = crews;
        this.gpsTrack = gpsTrack;
    }

    /** Stores all readings or none of them. Returns how many were stored. */
    @Transactional
    public int record(Long crewId, List<GpsReading> readings) {
        Crew crew = crews.findById(crewId).orElseThrow(() -> new NotFoundException("Crew", crewId));
        for (GpsReading reading : readings) {
            gpsTrack.save(new GpsPoint(crew, reading.recordedAt(), reading.lat(), reading.lon(), reading.speedKmh()));
        }
        return readings.size();
    }
}
