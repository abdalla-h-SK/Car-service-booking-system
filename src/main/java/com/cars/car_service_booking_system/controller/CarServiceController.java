package com.cars.car_service_booking_system.controller;

import com.cars.car_service_booking_system.dto.response.CarServiceResponse;
import com.cars.car_service_booking_system.service.CarServiceService;
import com.cars.car_service_booking_system.dto.response.ApiResponse;
import com.cars.car_service_booking_system.dto.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/car-services")
@RequiredArgsConstructor
public class CarServiceController {

    private final CarServiceService carServiceService;

    @GetMapping("/")
    public ResponseEntity<ApiResponse<PageResponse<CarServiceResponse>>> getAllCarServices(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ){
        PageResponse<CarServiceResponse> response = carServiceService.findAllCarServices(page, size);

        return ResponseEntity.ok(ApiResponse.<PageResponse<CarServiceResponse>>builder()
                .success(true)
                .data(response)
                .message("All car services")
                .build());
    }

    @GetMapping("/service/{id}")
    public ResponseEntity<ApiResponse<CarServiceResponse>> getCarService(@PathVariable("id") Integer id){
        CarServiceResponse response = carServiceService.findCarService(id);

        return ResponseEntity.ok(ApiResponse.<CarServiceResponse>builder()
                .success(true)
                .data(response)
                .message(null)
                .build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/service/{id}/price/update")
    public ResponseEntity<ApiResponse<CarServiceResponse>> updateServicePrice(
            @PathVariable("id") Integer id,
            @RequestParam(name = "price") Double price){

        CarServiceResponse response = carServiceService.updateServicePrice(id, price);

        return ResponseEntity.ok(ApiResponse.<CarServiceResponse>builder()
                .success(true)
                .data(response)
                .message("Service price updated successfully")
                .build());
    }
}
