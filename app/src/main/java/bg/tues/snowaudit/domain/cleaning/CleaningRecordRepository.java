package bg.tues.snowaudit.domain.cleaning;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Stores cleaning records. The domain defines what it needs; infrastructure decides how. */
public interface CleaningRecordRepository {

    CleaningRecord save(CleaningRecord record);

    Optional<CleaningRecord> findById(Long id);

    /** The most recent record for an object, by declared time. */
    Optional<CleaningRecord> findLatestForObject(Long objectId);

    List<CleaningRecord> findByStatus(RecordStatus status);

    /** Records for objects in a district, declared in [from, to). */
    List<CleaningRecord> findForDistrictBetween(Long districtId, Instant from, Instant to);

    /** Records declared by crews of a contractor in [from, to). */
    List<CleaningRecord> findForContractorBetween(Long contractorId, Instant from, Instant to);
}
