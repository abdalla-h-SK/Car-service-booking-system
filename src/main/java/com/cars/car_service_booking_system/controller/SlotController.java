package com.cars.car_service_booking_system.controller;

import com.cars.car_service_booking_system.dto.response.SlotResponse;
import com.cars.car_service_booking_system.service.SlotService;
import com.cars.car_service_booking_system.dto.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/slots")
@RequiredArgsConstructor
public class SlotController {

    private final SlotService slotService;

    @GetMapping
    public ResponseEntity<ApiResponse<SlotResponse>> getSlots(
            @RequestParam Integer mechanicId,
            @RequestParam Integer serviceId,
            @RequestParam LocalDate date) {

        List<LocalTime> slots = slotService.getAvailableSlots(mechanicId, serviceId, date);

        return ResponseEntity.ok(ApiResponse.<SlotResponse>builder()
                .success(true)
                .data(SlotResponse.builder()
                        .mechanicId(mechanicId)
                        .serviceId(serviceId)
                        .date(date)
                        .availableSlots(slots)
                        .build())
                .message("Available slots fetched successfully")
                .build());
    }
}
