package bg.tues.snowaudit.application;

import bg.tues.snowaudit.domain.cleaning.CleaningObject;
import bg.tues.snowaudit.domain.cleaning.CleaningObjectRepository;
import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import bg.tues.snowaudit.domain.cleaning.DeclarationRejectedException;
import bg.tues.snowaudit.domain.common.NotFoundException;
import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.tracking.CrewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** UC3: a crew declares that it cleaned an object. The record is verified straight away. */
@Service
public class DeclareCleaningService {

    private final CrewRepository crews;
    private final CleaningObjectRepository objects;
    private final CleaningRecordRepository records;
    private final VerificationService verification;
    private final Clock clock;

    public DeclareCleaningService(CrewRepository crews, CleaningObjectRepository objects,
                                  CleaningRecordRepository records, VerificationService verification,
                                  Clock clock) {
        this.crews = crews;
        this.objects = objects;
        this.records = records;
        this.verification = verification;
        this.clock = clock;
    }

    @Transactional
    public CleaningRecord declare(Long crewId, Long objectId, Instant cleanedAt) {
        Crew crew = crews.findById(crewId).orElseThrow(() -> new NotFoundException("Crew", crewId));
        CleaningObject object = objects.findById(objectId)
                .orElseThrow(() -> new NotFoundException("Cleaning object", objectId));

        if (!crew.isResponsibleFor(object.getDistrict())) {
            throw new DeclarationRejectedException(
                    "Crew " + crew.getName() + " does not serve district " + object.getDistrict().getName());
        }
        if (cleanedAt.isAfter(clock.instant())) {
            throw new DeclarationRejectedException("Cleaning time " + cleanedAt + " is in the future");
        }

        CleaningRecord record = records.save(new CleaningRecord(object, crew, cleanedAt));
        verification.verify(record);
        return record;
    }
}
