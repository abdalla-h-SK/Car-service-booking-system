package com.cars.car_service_booking_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@SpringBootApplication
public class CarServiceBookingSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(CarServiceBookingSystemApplication.class, args);
	}

}
