package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.RecordStatus;
import bg.tues.snowaudit.domain.verification.EvidenceContext;
import bg.tues.snowaudit.domain.verification.SuspicionRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static bg.tues.snowaudit.application.ServiceFixtures.FINDING;
import static bg.tues.snowaudit.application.ServiceFixtures.MLADOST;
import static bg.tues.snowaudit.application.ServiceFixtures.NOW;
import static bg.tues.snowaudit.application.ServiceFixtures.object;
import static bg.tues.snowaudit.application.ServiceFixtures.record;
import static bg.tues.snowaudit.application.ServiceFixtures.suspicious;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationServiceTest {

    private static final SuspicionRule FIRING_RULE = evidence -> Optional.of(FINDING);
    private static final SuspicionRule SILENT_RULE = evidence -> Optional.empty();

    @Mock
    private EvidenceCollector evidenceCollector;
    @Mock
    private CleaningRecordRepository records;

    private VerificationService serviceWith(SuspicionRule... rules) {
        return new VerificationService(evidenceCollector, List.of(rules), records);
    }

    private void givenEvidenceFor(CleaningRecord record) {
        when(evidenceCollector.collect(record)).thenReturn(new EvidenceContext(record, List.of(), List.of()));
    }

    @Test
    void verify_storesTheFindingsOfEveryRuleThatFired() {
        CleaningRecord record = record(object(10L, MLADOST), NOW);
        givenEvidenceFor(record);

        serviceWith(SILENT_RULE, FIRING_RULE).verify(record);

        assertEquals(RecordStatus.SUSPICIOUS, record.getStatus());
        assertEquals(List.of(FINDING), record.getFindings());
        verify(records).save(record);
    }

    @Test
    void verify_withNoFindings_marksTheRecordVerified() {
        CleaningRecord record = record(object(10L, MLADOST), NOW);
        givenEvidenceFor(record);

        serviceWith(SILENT_RULE, SILENT_RULE).verify(record);

        assertEquals(RecordStatus.VERIFIED, record.getStatus());
    }

    @Test
    void verify_leavesDecidedRecordsAlone() {
        CleaningRecord record = suspicious(object(10L, MLADOST), NOW);
        record.dismiss();

        serviceWith(FIRING_RULE).verify(record);

        verifyNoInteractions(evidenceCollector);
        verify(records, never()).save(any());
    }

    @Test
    void reverifyLatestFor_doesNothingWhenTheObjectHasNoRecord() {
        when(records.findLatestForObject(10L)).thenReturn(Optional.empty());

        serviceWith(FIRING_RULE).reverifyLatestFor(10L);

        verifyNoInteractions(evidenceCollector);
    }
}
