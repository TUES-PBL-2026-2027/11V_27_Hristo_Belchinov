package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.cleaning.CleaningRecord;
import bg.tues.snowaudit.domain.cleaning.CleaningRecordRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data implements the domain interface: save, findById and findByStatus come for free,
 * the rest are written as JPQL below.
 */
interface JpaCleaningRecordRepository extends Repository<CleaningRecord, Long>, CleaningRecordRepository {

    @Override
    @Query("select r from CleaningRecord r where r.object.id = :objectId order by r.declaredAt desc limit 1")
    Optional<CleaningRecord> findLatestForObject(Long objectId);

    @Override
    @Query("""
            select r from CleaningRecord r
            where r.object.district.id = :districtId and r.declaredAt >= :from and r.declaredAt < :to
            """)
    List<CleaningRecord> findForDistrictBetween(Long districtId, Instant from, Instant to);

    @Override
    @Query("""
            select r from CleaningRecord r
            where r.crew.contractor.id = :contractorId and r.declaredAt >= :from and r.declaredAt < :to
            """)
    List<CleaningRecord> findForContractorBetween(Long contractorId, Instant from, Instant to);
}
