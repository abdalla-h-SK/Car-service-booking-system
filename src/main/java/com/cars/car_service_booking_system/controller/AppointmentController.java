package com.cars.car_service_booking_system.controller;

import com.cars.car_service_booking_system.dto.response.AppointmentResponse;
import com.cars.car_service_booking_system.service.AppointmentService;
import com.cars.car_service_booking_system.entity.Appointment.AppointmentStatus;
import com.cars.car_service_booking_system.dto.request.BookAppointmentRequest;
import com.cars.car_service_booking_system.dto.response.ApiResponse;
import com.cars.car_service_booking_system.dto.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping("/book")
    public ResponseEntity<ApiResponse<AppointmentResponse>> book(@Valid @RequestBody BookAppointmentRequest request) {
        AppointmentResponse response = appointmentService.bookAppointment(request);
        return ResponseEntity.ok(ApiResponse.<AppointmentResponse>builder()
                .success(true)
                .data(response)
                .message("Appointment booked successfully")
                .build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> findAllAppointments(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ){
        PageResponse<AppointmentResponse> response = appointmentService.findAllAppointments(page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<AppointmentResponse>>builder()
                .success(true)
                .data(response)
                .message("Appointments fetched successfully")
                .build());
    }


    @PreAuthorize("hasRole('ADMIN'), hasRole('MECHANIC')")
    @GetMapping("/appointment/{id}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> findAppointmentById(
            @PathVariable("id") Integer id
    ){
        return ResponseEntity.ok(
                ApiResponse.<AppointmentResponse>builder()
                        .success(true)
                        .data(appointmentService.findScheduleById(id))
                        .message(null)
                        .build()
        );
    }


    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PageResponse<AppointmentResponse>>> myAppointments(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            Authentication authentication) {

        String userId = ((Jwt) authentication.getPrincipal()).getSubject();
        PageResponse<AppointmentResponse> response = appointmentService.getMyAppointments(page, size, userId);

        return ResponseEntity.ok(ApiResponse.<PageResponse<AppointmentResponse>>builder()
                .success(true)
                .data(response)
                .message("Appointments fetched successfully")
                .build());
    }


    @PutMapping("/appointment/{id}/cancel")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Integer id, Authentication authentication) {
        String userId = ((Jwt) authentication.getPrincipal()).getSubject();
        appointmentService.cancelAppointment(id, userId);

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Appointment cancelled successfully")
                .build());
    }


    @PreAuthorize("hasRole('MECHANIC')")
    @PutMapping("/appointment/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Integer id,
                                          @RequestParam AppointmentStatus status,
                                          Authentication authentication) {

        String userId = ((Jwt) authentication.getPrincipal()).getSubject();

        appointmentService.updateStatus(id, userId, status);

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Appointment status updated successfully")
                .build());
    }

}