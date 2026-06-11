package com.cars.car_service_booking_system.dto.request;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BookAppointmentRequest {
    private Integer serviceId;
    private Integer mechanicId;
    private LocalDate date;
    private LocalTime startTime;
}