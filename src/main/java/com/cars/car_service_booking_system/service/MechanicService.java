package com.cars.car_service_booking_system.service;

import com.cars.car_service_booking_system.entity.Appointment;
import com.cars.car_service_booking_system.dto.request.CreateMechanicRequest;
import com.cars.car_service_booking_system.dto.response.MechanicResponse;
import com.cars.car_service_booking_system.repository.AppointmentRepository;
import com.cars.car_service_booking_system.dto.response.AppointmentResponse;
import com.cars.car_service_booking_system.dto.response.PageResponse;
import com.cars.car_service_booking_system.entity.Mechanic;
import com.cars.car_service_booking_system.exception.BusinessException;
import com.cars.car_service_booking_system.exception.NotFoundException;
import com.cars.car_service_booking_system.entity.MechanicSchedule;
import com.cars.car_service_booking_system.repository.MechanicRepository;
import com.cars.car_service_booking_system.repository.MechanicScheduleRepository;
import com.cars.car_service_booking_system.dto.response.MechanicScheduleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MechanicService {

    private final MechanicRepository mechanicRepository;
    private final MechanicScheduleRepository mechanicScheduleRepository;
    private final MechanicScheduleService mechanicScheduleService;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentService appointmentService;


    public MechanicResponse addNewMechanic(CreateMechanicRequest request) {
        return toMechanicResponse(mechanicRepository.save(toMechanic(request)));
    }

    public MechanicResponse updateMechanicStatus(Integer id) {
        Mechanic mechanic = mechanicRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Mechanic not found"));

        mechanic.setActive(!mechanic.isActive());
        var saveMechanic = mechanicRepository.save(mechanic);

        return toMechanicResponse(saveMechanic);
    }

    public PageResponse<MechanicResponse> findAvailableMechanics(int page, int size, LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();

        Pageable pageable = PageRequest.of(page-1, size);

        Page<Mechanic> mechanics = mechanicRepository.findActiveMechanicsByDay(pageable, day);

        List<MechanicResponse> mechanicResponseList = mechanics.stream()
                .map(this::toMechanicResponse)
                .toList();

        return PageResponse.<MechanicResponse>builder()
                .content(mechanicResponseList)
                .number(mechanics.getNumber()+1)
                .size(mechanics.getSize())
                .totalElements(mechanics.getTotalElements())
                .totalPages(mechanics.getTotalPages())
                .first(mechanics.isFirst())
                .last(mechanics.isLast())
                .build();
    }

    public PageResponse<MechanicResponse> findAllMechanics(int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Mechanic> mechanics = mechanicRepository.findAll(pageable);

        List<MechanicResponse> mechanicResponseList = mechanics.stream()
                .map(this::toMechanicResponse)
                .toList();

        return PageResponse.<MechanicResponse>builder()
                .content(mechanicResponseList)
                .number(mechanics.getNumber() + 1)
                .size(mechanics.getSize())
                .totalElements(mechanics.getTotalElements())
                .totalPages(mechanics.getTotalPages())
                .first(mechanics.isFirst())
                .last(mechanics.isLast())
                .build();
    }

    public MechanicResponse findMechanicById(Integer id) {
        return mechanicRepository.findById(id)
                .map(this::toMechanicResponse)
                .orElseThrow(() -> new BusinessException("Mechanic not found..."));
    }

    public PageResponse<MechanicScheduleResponse> findMySchedules(int page, int size, String userId) {
        Pageable pageable = PageRequest.of(page-1, size);
        Mechanic mechanic = mechanicRepository.findByKeycloakUserId(userId)
                .orElseThrow(() -> new BusinessException("Mechanic not found"));

        Page<MechanicSchedule> schedulePage = mechanicScheduleRepository.findByMechanicId(pageable, mechanic.getId());
        List<MechanicScheduleResponse> mechanicScheduleResponses = schedulePage.stream()
                .map(mechanicScheduleService::toMechanicScheduleResponse)
                .toList();

        return PageResponse.<MechanicScheduleResponse>builder()
                .content(mechanicScheduleResponses)
                .number(schedulePage.getNumber()+1)
                .size(schedulePage.getSize())
                .totalElements(schedulePage.getTotalElements())
                .totalPages(schedulePage.getTotalPages())
                .first(schedulePage.isFirst())
                .last(schedulePage.isLast())
                .build();

    }

    public PageResponse<AppointmentResponse> findMyAppointments(int page, int size, String userId) {
        Pageable pageable = PageRequest.of(page-1, size);
        Mechanic mechanic = mechanicRepository.findByKeycloakUserId(userId)
                .orElseThrow(() -> new BusinessException("Mechanic not found"));

        Page<Appointment> appointmentPage = appointmentRepository.findByMechanicId(pageable, mechanic.getId());
        List<AppointmentResponse> appointmentResponses = appointmentPage.stream()
                .map(appointmentService::toAppointmentResponse)
                .toList();

        return PageResponse.<AppointmentResponse>builder()
                .content(appointmentResponses)
                .number(appointmentPage.getNumber()+1)
                .size(appointmentPage.getSize())
                .totalPages(appointmentPage.getTotalPages())
                .totalElements(appointmentPage.getTotalElements())
                .first(appointmentPage.isFirst())
                .last(appointmentPage.isLast())
                .build();
    }

    private Mechanic toMechanic(CreateMechanicRequest request) {
        return Mechanic.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .isActive(request.isActive())
                .keycloakUserId(request.getKeycloakUserId())
                .build();
    }

    public MechanicResponse toMechanicResponse(Mechanic mechanic){
        return MechanicResponse.builder()
                .id(mechanic.getId())
                .name(mechanic.getName())
                .email(mechanic.getEmail())
                .phone(mechanic.getPhone())
                .isActive(mechanic.isActive())
                .build();
    }
}