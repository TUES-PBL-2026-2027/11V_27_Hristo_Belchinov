package bg.tues.snowaudit.infrastructure.persistence;

import bg.tues.snowaudit.domain.organization.District;
import bg.tues.snowaudit.domain.organization.DistrictRepository;
import org.springframework.data.repository.Repository;

interface JpaDistrictRepository extends Repository<District, Long>, DistrictRepository {
}
