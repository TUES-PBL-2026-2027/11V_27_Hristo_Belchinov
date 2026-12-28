package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import bg.tues.snowaudit.domain.common.NotFoundException;
import bg.tues.snowaudit.domain.report.CitizenReport;
import bg.tues.snowaudit.domain.report.CitizenReportRepository;
import bg.tues.snowaudit.domain.report.ReportType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static bg.tues.snowaudit.application.ServiceFixtures.CLOCK;
import static bg.tues.snowaudit.application.ServiceFixtures.MLADOST;
import static bg.tues.snowaudit.application.ServiceFixtures.NOW;
import static bg.tues.snowaudit.application.ServiceFixtures.object;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmitReportServiceTest {

    @Mock
    private CleaningObjectRepository objects;
    @Mock
    private CitizenReportRepository reports;
    @Mock
    private VerificationService verification;

    private SubmitReportService service;

    @BeforeEach
    void setUp() {
        service = new SubmitReportService(objects, reports, verification, CLOCK);
    }

    @Test
    void submit_storesTheReportWithTheCurrentTime_andChecksTheObjectAgain() {
        when(objects.findById(10L)).thenReturn(Optional.of(object(10L, MLADOST)));
        when(reports.save(any())).then(returnsFirstArg());

        CitizenReport report = service.submit(7L, 10L, ReportType.ICE, "Заледено", null);

        assertEquals(NOW, report.getCreatedAt());
        assertEquals(7L, report.getReporterId());
        verify(verification).reverifyLatestFor(10L);
    }

    @Test
    void submit_failsForAnUnknownObject() {
        when(objects.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.submit(7L, 99L, ReportType.ICE, null, null));
        verifyNoInteractions(reports, verification);
    }
}
