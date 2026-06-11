package com.cars.car_service_booking_system.dto.request;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateMechanicRequest {
    private String name;
    private String email;
    private String phone;
    private boolean isActive;
    private String keycloakUserId;
}
