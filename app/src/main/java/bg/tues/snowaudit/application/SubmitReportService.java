package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import bg.tues.snowaudit.domain.common.NotFoundException;
import bg.tues.snowaudit.domain.report.CitizenReport;
import bg.tues.snowaudit.domain.report.CitizenReportRepository;
import bg.tues.snowaudit.domain.report.ReportType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** UC2: a citizen reports a problem. The object's latest record is checked again straight away. */
@Service
public class SubmitReportService {

    private final CleaningObjectRepository objects;
    private final CitizenReportRepository reports;
    private final VerificationService verification;
    private final Clock clock;

    public SubmitReportService(CleaningObjectRepository objects, CitizenReportRepository reports,
                               VerificationService verification, Clock clock) {
        this.objects = objects;
        this.reports = reports;
        this.verification = verification;
        this.clock = clock;
    }

    /**
     * @param description optional free text, may be null
     * @param photoUrl    optional http(s) link to a photo, may be null
     */
    @Transactional
    public CitizenReport submit(Long reporterId, Long objectId, ReportType type,
                                String description, String photoUrl) {
        CleaningObject object = objects.findById(objectId)
                .orElseThrow(() -> new NotFoundException("Cleaning object", objectId));

        CitizenReport report = reports.save(
                new CitizenReport(object, reporterId, type, description, photoUrl, clock.instant()));
        verification.reverifyLatestFor(objectId);
        return report;
    }
}
