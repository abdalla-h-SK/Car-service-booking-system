package com.cars.car_service_booking_system.service;

import com.cars.car_service_booking_system.dto.response.AppointmentResponse;
import com.cars.car_service_booking_system.entity.Appointment.AppointmentStatus;
import com.cars.car_service_booking_system.dto.request.BookAppointmentRequest;
import com.cars.car_service_booking_system.dto.response.PageResponse;
import com.cars.car_service_booking_system.entity.Appointment;
import com.cars.car_service_booking_system.exception.BusinessException;
import com.cars.car_service_booking_system.exception.ConflictException;
import com.cars.car_service_booking_system.exception.ForbiddenException;
import com.cars.car_service_booking_system.exception.NotFoundException;
import com.cars.car_service_booking_system.entity.Mechanic;
import com.cars.car_service_booking_system.repository.AppointmentRepository;
import com.cars.car_service_booking_system.repository.MechanicRepository;
import com.cars.car_service_booking_system.repository.CarServiceRepository;
import com.cars.car_service_booking_system.entity.CarService;
import com.cars.car_service_booking_system.entity.MechanicSchedule;
import com.cars.car_service_booking_system.repository.MechanicScheduleRepository;
import com.cars.car_service_booking_system.utils.NotificationUtil.Notification;
import com.cars.car_service_booking_system.utils.NotificationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final MechanicRepository mechanicRepository;
    private final CarServiceRepository serviceRepository;
    private final MechanicScheduleRepository scheduleRepository;
    private final NotificationUtil notificationService;

    @Transactional
    public AppointmentResponse bookAppointment(BookAppointmentRequest request) {

        if (request.getDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Cannot book in the past");
        }

        if (request.getDate().isAfter(LocalDate.now().plusMonths(1))) {
            throw new BusinessException("Booking too far ahead");
        }

        CarService service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new NotFoundException("service not found..."));

        Mechanic mechanic = mechanicRepository.findById(request.getMechanicId())
                .orElseThrow(() -> new NotFoundException("mechanic not found..."));

        if (!mechanic.isActive()) {
            throw new BusinessException("Mechanic not available");
        }

        MechanicSchedule schedule = scheduleRepository
                .findByMechanicIdAndDayOfWeek(request.getMechanicId(),request.getDate().getDayOfWeek())
                .orElseThrow(() -> new BusinessException("Mechanic not working this day"));

        LocalTime endTime = request.getStartTime().plusMinutes(service.getDurationMinutes());

        if (request.getStartTime().isBefore(schedule.getStartTime()) ||
                endTime.isAfter(schedule.getEndTime())) {
            throw new BusinessException("Outside working hours");
        }


        boolean exists = appointmentRepository.existsOverlappingAppointment(
                request.getMechanicId(),
                request.getDate(),
                request.getStartTime(),
                endTime
        );
        if (exists) {
            throw new ConflictException("Slot already booked");
        }

        Appointment appointment = Appointment.builder()
                .service(service)
                .mechanic(mechanic)
                .appointmentDate(request.getDate())
                .startTime(request.getStartTime())
                .endTime(endTime)
                .status(AppointmentStatus.PENDING)
                .build();

        try {
            return toAppointmentResponse(appointmentRepository.save(appointment));
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("Slot just got booked, try another time");
        }
    }

    public PageResponse<AppointmentResponse> findAllAppointments(int page, int size) {
        Pageable pageable = PageRequest.of(page-1, size);
        Page<Appointment> appointments = appointmentRepository.findAll(pageable);

        List<AppointmentResponse> dtos = appointments.stream()
                .map(this::toAppointmentResponse)
                .collect(Collectors.toList());

        return new PageResponse<>(
                dtos,
                appointments.getNumber()+1,
                appointments.getSize(),
                appointments.getTotalElements(),
                appointments.getTotalPages(),
                appointments.isFirst(),
                appointments.isLast()
        );
    }


    public PageResponse<AppointmentResponse> getMyAppointments(int page, int size, String userId) {
        Pageable pageable = PageRequest.of(page-1, size, Sort.by("createdDate").descending());
        Page<Appointment> appointments = appointmentRepository.findByUserId(pageable, userId);

        List<AppointmentResponse> dtos = appointments.stream()
                .map(this::toAppointmentResponse)
                .collect(Collectors.toList());

        return new PageResponse<>(
                dtos,
                appointments.getNumber()+1,
                appointments.getSize(),
                appointments.getTotalElements(),
                appointments.getTotalPages(),
                appointments.isFirst(),
                appointments.isLast()
        );
    }

    public AppointmentResponse findScheduleById(Integer id) {
        return appointmentRepository.findById(id)
                .map(this::toAppointmentResponse)
                .orElseThrow(() -> new NotFoundException("Appointment not found"));
    }


    @Transactional
    public void cancelAppointment(Integer appointmentId, String userId) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("appointment not found..."));

        if (!appointment.getCreatedBy().equals(userId)) {
            throw new ForbiddenException("Not allowed");
        }

        if (!isValidTransition(appointment.getStatus(), AppointmentStatus.CANCELLED)) {
            throw new BusinessException("operation already in progress, we can't cancel it now");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.delete(appointment);
    }


    @Transactional
    public void updateStatus(Integer appointmentId, String userId, AppointmentStatus status) {

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NotFoundException("appointment not found..."));

        Mechanic mechanic = mechanicRepository
                .findByKeycloakUserId(userId)
                .orElseThrow(() -> new NotFoundException("Mechanic not found"));


        if (!mechanic.isActive()) {
            throw new ForbiddenException("Inactive mechanic");
        }

        if (!appointment.getMechanic().getId().equals(mechanic.getId())) {
            throw new ForbiddenException("Not your appointment");
        }

        if (!isValidTransition(appointment.getStatus(), status)) {
            throw new BusinessException("Invalid status transition");
        }

        appointment.setStatus(status);
        notificationService.sendNotification(appointment.getCreatedBy(),
                Notification.builder()
                        .status(status)
                        .message("appointment status updated, current status: " + status)
                        .build());

        if (status == AppointmentStatus.CANCELLED || status == AppointmentStatus.DONE) appointmentRepository.delete(appointment);
    }



    private boolean isValidTransition(AppointmentStatus current, AppointmentStatus next) {

        return switch (current) {
            case PENDING -> next == AppointmentStatus.CONFIRMED
                    || next == AppointmentStatus.CANCELLED;

            case CONFIRMED -> next == AppointmentStatus.IN_PROGRESS
                    || next == AppointmentStatus.CANCELLED;

            case IN_PROGRESS -> next == AppointmentStatus.DONE;

            case DONE, CANCELLED -> false;
        };
    }


    public AppointmentResponse toAppointmentResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .serviceName(a.getService().getName())
                .mechanicName(a.getMechanic().getName())
                .appointmentDate(a.getAppointmentDate())
                .startTime(a.getStartTime())
                .endTime(a.getEndTime())
                .status(a.getStatus())
                .build();
    }
}