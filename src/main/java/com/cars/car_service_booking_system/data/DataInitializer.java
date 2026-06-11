package com.cars.car_service_booking_system.data;

import com.cars.car_service_booking_system.entity.CarService;
import com.cars.car_service_booking_system.repository.CarServiceRepository;
import com.cars.car_service_booking_system.entity.Mechanic;
import com.cars.car_service_booking_system.repository.MechanicRepository;
import com.cars.car_service_booking_system.entity.MechanicSchedule;
import com.cars.car_service_booking_system.repository.MechanicScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final CarServiceRepository carServiceRepository;
    private final MechanicRepository mechanicRepository;
    private final MechanicScheduleRepository scheduleRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void init() {

        // ===== 1. SERVICES =====
        if (carServiceRepository.count() == 0) {

            List<CarService> services = List.of(
                    CarService.builder()
                            .name("Oil Change")
                            .description("Engine oil replacement")
                            .price(500.0)
                            .durationMinutes(30)
                            .build(),

                    CarService.builder()
                            .name("Brake Inspection")
                            .description("Full brake system check")
                            .price(300.0)
                            .durationMinutes(20)
                            .build(),

                    CarService.builder()
                            .name("Tire Replacement")
                            .description("Replace all tires")
                            .price(1200.0)
                            .durationMinutes(60)
                            .build(),

                    CarService.builder()
                            .name("Battery Check")
                            .description("Battery testing and replacement")
                            .price(200.0)
                            .durationMinutes(15)
                            .build()
            );

            carServiceRepository.saveAll(services);
        }

        // ===== 2. MECHANIC =====
        String keycloakId = "e9420258-ef8e-4610-b035-54d6c7a43312";

        Optional<Mechanic> existing = mechanicRepository.findByKeycloakUserId(keycloakId);

        Mechanic mechanic;

        if (existing.isEmpty()) {

            mechanic = Mechanic.builder()
                    .keycloakUserId(keycloakId)
                    .name("boody")
                    .email("boody@yopmail.com")
                    .phone("+20 1009035232")
                    .isActive(true)
                    .build();

            mechanic = mechanicRepository.save(mechanic);

        } else {
            mechanic = existing.get();
        }

        // ===== 3. SCHEDULE =====
        DayOfWeek day = DayOfWeek.MONDAY;

        boolean scheduleExists =
                scheduleRepository.findByMechanicIdAndDayOfWeek(mechanic.getId(), day)
                        .isPresent();

        if (!scheduleExists) {
            MechanicSchedule schedule = MechanicSchedule.builder()
                    .mechanic(mechanic)
                    .dayOfWeek(day)
                    .startTime(LocalTime.of(9, 0))
                    .endTime(LocalTime.of(17, 0))
                    .build();

            scheduleRepository.save(schedule);
        }
    }
}
