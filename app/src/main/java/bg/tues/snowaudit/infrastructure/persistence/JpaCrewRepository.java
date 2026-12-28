package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.tracking.Crew;
import bg.tues.snowaudit.domain.tracking.CrewRepository;
import org.springframework.data.repository.Repository;

interface JpaCrewRepository extends Repository<Crew, Long>, CrewRepository {
}
