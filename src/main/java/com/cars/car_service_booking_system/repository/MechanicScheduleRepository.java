package com.cars.car_service_booking_system.repository;

import com.cars.car_service_booking_system.entity.MechanicSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.Optional;

public interface MechanicScheduleRepository extends JpaRepository<MechanicSchedule, Integer> {

    Optional<MechanicSchedule> findByMechanicIdAndDayOfWeek(
            Integer mechanicId,
            DayOfWeek dayOfWeek
    );

    Page<MechanicSchedule> findByMechanicId(Pageable pageable, Integer MechanicId);
}
