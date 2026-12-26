package bg.tues.snowaudit.domain.report;

/** What a citizen reports. Matches the CHECK constraint on citizen_report.report_type. */
public enum ReportType {
    UNCLEANED,
    ICE,
    BLOCKED_STOP,
    BLOCKED_SIDEWALK
}
