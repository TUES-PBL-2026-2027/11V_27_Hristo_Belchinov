package bg.tues.snowaudit.domain.tracking;

import java.util.Optional;

public interface CrewRepository {

    Optional<Crew> findById(Long id);
}
