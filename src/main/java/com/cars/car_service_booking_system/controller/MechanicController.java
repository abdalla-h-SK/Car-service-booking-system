package com.cars.car_service_booking_system.controller;

import com.cars.car_service_booking_system.dto.response.AppointmentResponse;
import com.cars.car_service_booking_system.dto.response.ApiResponse;
import com.cars.car_service_booking_system.dto.response.PageResponse;
import com.cars.car_service_booking_system.dto.request.CreateMechanicRequest;
import com.cars.car_service_booking_system.dto.response.MechanicResponse;
import com.cars.car_service_booking_system.service.MechanicService;
import com.cars.car_service_booking_system.dto.response.MechanicScheduleResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/mechanics")
@RequiredArgsConstructor
public class MechanicController {

    private final MechanicService mechanicService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/")
    public ResponseEntity<ApiResponse<PageResponse<MechanicResponse>>> getAllMechanics(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {
        PageResponse<MechanicResponse> response = mechanicService.findAllMechanics(page, size);

        return ResponseEntity.ok(
                ApiResponse.<PageResponse<MechanicResponse>>builder()
                        .success(true)
                        .data(response)
                        .message("All mechanics")
                        .build()
        );
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<PageResponse<MechanicResponse>>> getAvailableMechanics(
            @RequestParam(name = "page", defaultValue = "1", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam LocalDate date
    ) {
        PageResponse<MechanicResponse> response = mechanicService.findAvailableMechanics(page, size, date);

        return ResponseEntity.ok(
                ApiResponse.<PageResponse<MechanicResponse>>builder()
                        .success(true)
                        .data(response)
                        .message("Available Mechanics...")
                        .build()
        );
    }

    @GetMapping("/mechanic/{id}")
    public ResponseEntity<ApiResponse<MechanicResponse>> getMechanicById(@PathVariable("id") Integer id){
        return ResponseEntity.ok(
                ApiResponse.<MechanicResponse>builder()
                        .success(true)
                        .data(mechanicService.findMechanicById(id))
                        .message(null)
                        .build()
        );
    }

    @PreAuthorize("hasRole('MECHANIC')")
    @GetMapping("/my/schedules")
    public ResponseEntity<ApiResponse<PageResponse<MechanicScheduleResponse>>> getMySchedules(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Authentication auth){

        String userId = ((Jwt)auth.getPrincipal()).getSubject();
        PageResponse<MechanicScheduleResponse> response = mechanicService.findMySchedules(page, size, userId);

        return ResponseEntity.ok(ApiResponse.<PageResponse<MechanicScheduleResponse>>builder()
                .success(true)
                .data(response)
                .message("My schedules..")
                .build());

    }

    @PreAuthorize("hasRole('MECHANIC')")
    @GetMapping("/my/appointments")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> getMyAppointments(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Authentication auth){

        String userId = ((Jwt)auth.getPrincipal()).getSubject();
        PageResponse<AppointmentResponse> response = mechanicService.findMyAppointments(page, size, userId);

        return ResponseEntity.ok(ApiResponse.<PageResponse<AppointmentResponse>>builder()
                .success(true)
                .data(response)
                .message("My schedules..")
                .build());

    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<MechanicResponse>> createMechanic(@Valid @RequestBody CreateMechanicRequest request) {

        MechanicResponse response = mechanicService.addNewMechanic(request);

        return ResponseEntity.ok(ApiResponse.<MechanicResponse>builder()
                .success(true)
                .data(response)
                .message("Mechanic created successfully")
                .build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/mechanic/{id}/status/update")
    public ResponseEntity<ApiResponse<MechanicResponse>> updateMechanicStatus(
            @PathVariable Integer id
    ) {

        MechanicResponse response = mechanicService.updateMechanicStatus(id);

        return ResponseEntity.ok(ApiResponse.<MechanicResponse>builder()
                .success(true)
                .data(response)
                .message("Mechanic updated successfully")
                .build());

    }
}