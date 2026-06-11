package com.cars.car_service_booking_system.repository;

import com.cars.car_service_booking_system.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    @Query("""
    SELECT a FROM Appointment a
    WHERE a.mechanic.id = :mechanicId
    AND a.appointmentDate = :date
""")
    List<Appointment> findByMechanicIdAndAppointmentDateOrderByStartTime(
            @Param("mechanicId") Integer mechanicId,
            @Param("date") LocalDate date
    );

    @Query("""
    SELECT COUNT(a) > 0 FROM Appointment a
    WHERE a.mechanic.id = :mechanicId
    AND a.appointmentDate = :date
    AND (
        :startTime < a.endTime AND :endTime > a.startTime
    )
""")
    boolean existsOverlappingAppointment(
            Integer mechanicId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime
    );

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.createdBy = :userId
    """)
    Page<Appointment> findByUserId(Pageable pageable, String userId);

    Page<Appointment> findByMechanicId(Pageable pageable, Integer mechanicId);
}
