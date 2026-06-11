package com.cars.car_service_booking_system.dto.response;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SlotResponse {
    private List<LocalTime> availableSlots;
    private LocalDate date;
    private Integer mechanicId;
    private Integer serviceId;
}