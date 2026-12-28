package bg.tues.snowaudit.application;

import java.time.Instant;

/** One position as a device sends it, before it is stored as a GpsPoint. */
public record GpsReading(Instant recordedAt, double lat, double lon, double speedKmh) {
}
