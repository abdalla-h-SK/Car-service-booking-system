package com.cars.car_service_booking_system.repository;

import com.cars.car_service_booking_system.entity.CarService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarServiceRepository extends JpaRepository<CarService, Integer> {
}
