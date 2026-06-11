package com.cars.car_service_booking_system.controller;

import com.cars.car_service_booking_system.dto.response.ApiResponse;
import com.cars.car_service_booking_system.dto.response.PageResponse;
import com.cars.car_service_booking_system.dto.request.CreateMechanicScheduleRequest;
import com.cars.car_service_booking_system.dto.response.MechanicScheduleResponse;
import com.cars.car_service_booking_system.service.MechanicScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class MechanicScheduleController {

    private final MechanicScheduleService mechanicScheduleService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/schedule")
    public ResponseEntity<ApiResponse<MechanicScheduleResponse>> assignSchedule(@Valid @RequestBody CreateMechanicScheduleRequest request) {

        MechanicScheduleResponse response = mechanicScheduleService.assignMechanicToSchedule(request);

        return ResponseEntity.ok(ApiResponse.<MechanicScheduleResponse>builder()
                .success(true)
                .data(response)
                .message("Schedule assigned successfully")
                .build());
    }

    @GetMapping("/")
    public ResponseEntity<ApiResponse<PageResponse<MechanicScheduleResponse>>> getAllSchedules(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ){
        PageResponse<MechanicScheduleResponse> response = mechanicScheduleService.findAllSchedules(page, size);

        return ResponseEntity.ok(ApiResponse.<PageResponse<MechanicScheduleResponse>>builder()
                .success(true)
                .data(response)
                .message("All mechanic Schedules...")
                .build());
    }

    @GetMapping("/schedule/{id}")
    public ResponseEntity<ApiResponse<MechanicScheduleResponse>> getScheduleById(
            @PathVariable("id") Integer id
    ){
        return ResponseEntity.ok(
                ApiResponse.<MechanicScheduleResponse>builder()
                        .success(true)
                        .data(mechanicScheduleService.findScheduleById(id))
                        .message(null)
                        .build()
        );
    }


    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/schedule/{id}/delete")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Integer id){
        mechanicScheduleService.deleteSchedule(id);
        return ResponseEntity.accepted().build();
    }
}
