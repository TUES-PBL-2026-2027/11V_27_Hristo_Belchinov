package bg.tues.snowaudit.domain.tracking;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Objects;

/**
 * One position report from a crew's GPS device.
 * The database derives the PostGIS column location from lat and lon.
 */
@Entity
@Table(name = "gps_point")
public class GpsPoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crew_id")
    private Crew crew;
    private Instant recordedAt;
    private double lat;
    private double lon;
    @Column(name = "speed_kmh")
    @JdbcTypeCode(SqlTypes.NUMERIC)
    private double speedKmh;

    protected GpsPoint() {
        // for JPA
    }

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
