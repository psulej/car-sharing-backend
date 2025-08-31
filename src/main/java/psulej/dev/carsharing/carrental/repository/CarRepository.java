package psulej.dev.carsharing.carrental.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import psulej.dev.carsharing.carrental.domain.CarEntity;

import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<CarEntity, Long>, JpaSpecificationExecutor<CarEntity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c from CarEntity c WHERE c.id = :id")
    Optional<CarEntity> findByIdWithLock(@Param("id") long id);
}
