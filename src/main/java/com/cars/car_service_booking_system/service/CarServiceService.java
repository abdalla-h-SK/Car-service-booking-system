package com.cars.car_service_booking_system.service;

import com.cars.car_service_booking_system.dto.response.CarServiceResponse;
import com.cars.car_service_booking_system.dto.response.PageResponse;
import com.cars.car_service_booking_system.entity.CarService;
import com.cars.car_service_booking_system.exception.NotFoundException;
import com.cars.car_service_booking_system.repository.CarServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CarServiceService {

    private final CarServiceRepository carServiceRepository;

    public CarServiceResponse updateServicePrice(Integer id, Double price) {
        CarService carService = carServiceRepository.findById(id).orElseThrow(
                () -> new NotFoundException("Car service not found...")
        );

         carService.setPrice(price);
         var saveCarService = carServiceRepository.save(carService);

        return toCarServiceResponse(saveCarService);
    }

    public PageResponse<CarServiceResponse> findAllCarServices(int page, int size) {
        Pageable pageable = PageRequest.of(page-1, size);
        Page<CarService> pageResponse = carServiceRepository.findAll(pageable);
        List<CarServiceResponse> carServiceResponseList = pageResponse.stream()
                .map(this::toCarServiceResponse)
                .toList();

        return new PageResponse<>(
                carServiceResponseList,
                pageResponse.getNumber()+1,
                pageResponse.getSize(),
                pageResponse.getTotalElements(),
                pageResponse.getTotalPages(),
                pageResponse.isFirst(),
                pageResponse.isLast()
        );
    }

    public CarServiceResponse findCarService(Integer id) {
        return carServiceRepository.findById(id)
                .map(this::toCarServiceResponse)
                .orElseThrow(() -> new NotFoundException("Car service not found"));
    }

    public CarServiceResponse toCarServiceResponse(CarService carService) {
        return CarServiceResponse.builder()
                .id(carService.getId())
                .name(carService.getName())
                .description(carService.getDescription())
                .price(carService.getPrice())
                .durationMinutes(carService.getDurationMinutes())
                .build();
    }
}
