package psulej.dev.carsharing.carrental.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import psulej.dev.carsharing.carrental.domain.CarEntity;

import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<CarEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CarEntity> findByIdLocked(long id);
}
