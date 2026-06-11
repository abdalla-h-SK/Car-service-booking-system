package com.cars.car_service_booking_system.repository;

import com.cars.car_service_booking_system.entity.Mechanic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.util.Optional;

public interface MechanicRepository extends JpaRepository<Mechanic, Integer> {

    Optional<Mechanic> findByKeycloakUserId(String keycloakUserId);


        @Query("""
        SELECT DISTINCT m FROM Mechanic m
        JOIN MechanicSchedule ms ON ms.mechanic.id = m.id
        WHERE m.isActive = true
        AND ms.dayOfWeek = :dayOfWeek
    """)
        Page<Mechanic> findActiveMechanicsByDay(Pageable pageable, @Param("dayOfWeek") DayOfWeek dayOfWeek);


}
