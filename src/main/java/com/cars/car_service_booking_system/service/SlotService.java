package com.cars.car_service_booking_system.service;

import com.cars.car_service_booking_system.entity.Appointment;
import com.cars.car_service_booking_system.repository.AppointmentRepository;
import com.cars.car_service_booking_system.repository.CarServiceRepository;
import com.cars.car_service_booking_system.entity.CarService;
import com.cars.car_service_booking_system.exception.NotFoundException;
import com.cars.car_service_booking_system.entity.MechanicSchedule;
import com.cars.car_service_booking_system.repository.MechanicScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final MechanicScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final CarServiceRepository serviceRepository;

    public List<LocalTime> getAvailableSlots(
            Integer mechanicId,
            Integer serviceId,
            LocalDate date
    ) {

        DayOfWeek day = date.getDayOfWeek();

        MechanicSchedule schedule = scheduleRepository
                .findByMechanicIdAndDayOfWeek(mechanicId, day)
                .orElseThrow(() -> new NotFoundException("schedule not found..."));

        CarService service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new NotFoundException("service not found..."));


        List<Appointment> appointments =
                appointmentRepository.findByMechanicIdAndAppointmentDateOrderByStartTime(mechanicId, date);

        LocalTime[][] intervals = new LocalTime[appointments.size()][2];
        for(int i = 0; i < intervals.length; i++){
            intervals[i] = new LocalTime[]{appointments.get(i).getStartTime(), appointments.get(i).getEndTime()};
        }

        List<LocalTime> availableSlots = new ArrayList<>();

        LocalTime current = schedule.getStartTime();
        LocalTime end = schedule.getEndTime();

        int duration = service.getDurationMinutes();


        int i = 0;
        LocalTime[] interval;
        while (current.plusMinutes(duration).isBefore(end)
                || current.plusMinutes(duration).equals(end)) {

            if (i < intervals.length) {
                interval = intervals[i];
            }else {
                interval = new LocalTime[]{LocalTime.MAX, LocalTime.MAX};
            }

            LocalTime slotEnd = current.plusMinutes(duration);

            boolean isBooked = current.isBefore(interval[1]) && slotEnd.isAfter(interval[0]);

            if (!isBooked) {
                availableSlots.add(current);
                current = current.plusMinutes(duration);
            }else{
                current = interval[1];
                i += 1;
            }

        }

        return availableSlots;
    }
}
