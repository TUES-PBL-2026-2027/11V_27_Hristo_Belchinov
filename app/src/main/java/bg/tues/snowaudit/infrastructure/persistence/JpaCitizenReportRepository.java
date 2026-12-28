package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.report.CitizenReport;
import bg.tues.snowaudit.domain.report.CitizenReportRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.time.Instant;
import java.util.List;

interface JpaCitizenReportRepository extends Repository<CitizenReport, Long>, CitizenReportRepository {

    @Override
    @Query("""
            select r from CitizenReport r
            where r.object.id = :objectId and r.createdAt between :from and :to
            order by r.createdAt
            """)
    List<CitizenReport> findForObjectBetween(Long objectId, Instant from, Instant to);
}
