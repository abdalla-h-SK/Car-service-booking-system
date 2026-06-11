package com.cars.car_service_booking_system.entity;

import com.cars.car_service_booking_system.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
        name = "appointments",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"mechanic_id", "appointment_date", "start_time"}
                )
        },
        indexes = {
                @Index(name = "idx_mechanic_date_time", columnList = "mechanic_id, appointment_date, start_time"),
                @Index(name = "idx_created_by", columnList = "createdBy")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Appointment extends BaseEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "service_id")
    private CarService service;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mechanic_id")
    private Mechanic mechanic;

    @Column(nullable = false)
    private LocalDate appointmentDate;

    @Column(nullable = false)
    private LocalTime startTime; // from 10:30 AM

    @Column(nullable = false)
    private LocalTime endTime;   // to startTime + service duration minutes for example

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status;

    public enum AppointmentStatus {
        PENDING,
        CONFIRMED,
        IN_PROGRESS,
        DONE,
        CANCELLED
    }
}