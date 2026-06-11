package com.cars.car_service_booking_system.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MechanicResponse {
    private Integer id;
    private String name;
    private String email;
    private String phone;
    private boolean isActive;
}