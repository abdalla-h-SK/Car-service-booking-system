package com.cars.car_service_booking_system.dto.response;

import com.cars.car_service_booking_system.entity.Appointment.AppointmentStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointmentResponse {
    private Integer id;
    private String serviceName;
    private String mechanicName;
    private LocalDate appointmentDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private AppointmentStatus status;
}