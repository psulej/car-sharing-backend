package psulej.dev.carsharing.carrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import psulej.dev.carsharing.carrental.domain.RentalEntity;

import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<RentalEntity, Long> {

    Optional<RentalEntity> findByCarId(long carId);

    @Modifying
    void deleteByCarId(long carId);
}
