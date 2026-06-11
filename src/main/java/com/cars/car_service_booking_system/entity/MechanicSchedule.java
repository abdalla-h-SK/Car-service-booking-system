package com.cars.car_service_booking_system.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Entity
@Table(
        name = "mechanic_schedules",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"mechanic_id", "day_of_week"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MechanicSchedule{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mechanic_id")
    private Mechanic mechanic;

    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime startTime; // from 09:00 AM

    @Column(nullable = false)
    private LocalTime endTime;   // to   05:00 PM               for example
}
