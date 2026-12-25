package bg.tues.snowaudit.domain.tracking;

/**
 * Kind of crew. Each kind has its own speed limit for real cleaning work,
 * so the limits live here instead of as magic numbers inside the rules.
 */
public enum CrewType {
    SNOWPLOW(40.0),
    FOOT_TEAM(10.0);

    private final double maxWorkingSpeedKmh;

    CrewType(double maxWorkingSpeedKmh) {
        this.maxWorkingSpeedKmh = maxWorkingSpeedKmh;
    }

    /** Above this speed the crew cannot be doing actual cleaning. */
    public double maxWorkingSpeedKmh() {
        return maxWorkingSpeedKmh;
    }
}
