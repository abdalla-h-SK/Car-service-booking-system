package com.cars.car_service_booking_system.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CarServiceResponse {
    private Integer id;
    private String name;
    private String description;
    private Double price;
    private Integer durationMinutes;
}