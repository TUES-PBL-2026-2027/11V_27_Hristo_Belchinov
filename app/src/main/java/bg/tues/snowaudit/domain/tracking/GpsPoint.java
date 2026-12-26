package bg.tues.snowaudit.domain.tracking;

import java.time.Instant;
import java.util.Objects;

/** One position report from a crew's GPS device. */
public class GpsPoint {

    private Long id;
    private Crew crew;
    private Instant recordedAt;
    private double lat;
    private double lon;
    private double speedKmh;

    public GpsPoint(Crew crew, Instant recordedAt, double lat, double lon, double speedKmh) {
        if (lat < -90 || lat > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90, got " + lat);
        }
        if (lon < -180 || lon > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180, got " + lon);
        }
        if (speedKmh < 0) {
            throw new IllegalArgumentException("Speed must not be negative, got " + speedKmh);
        }
        this.crew = Objects.requireNonNull(crew, "crew");
        this.recordedAt = Objects.requireNonNull(recordedAt, "recordedAt");
        this.lat = lat;
        this.lon = lon;
        this.speedKmh = speedKmh;
    }

    public Long getId() {
        return id;
    }

    public Crew getCrew() {
        return crew;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }

    public double getSpeedKmh() {
        return speedKmh;
    }
}
