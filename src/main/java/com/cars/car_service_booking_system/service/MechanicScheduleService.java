package com.cars.car_service_booking_system.service;

import com.cars.car_service_booking_system.dto.response.PageResponse;
import com.cars.car_service_booking_system.entity.MechanicSchedule;
import com.cars.car_service_booking_system.exception.BusinessException;
import com.cars.car_service_booking_system.exception.NotFoundException;
import com.cars.car_service_booking_system.entity.Mechanic;
import com.cars.car_service_booking_system.dto.request.CreateMechanicScheduleRequest;
import com.cars.car_service_booking_system.dto.response.MechanicScheduleResponse;
import com.cars.car_service_booking_system.repository.MechanicRepository;
import com.cars.car_service_booking_system.repository.MechanicScheduleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MechanicScheduleService {

    private final MechanicRepository mechanicRepository;
    private final MechanicScheduleRepository mechanicScheduleRepository;

    public MechanicScheduleResponse assignMechanicToSchedule(CreateMechanicScheduleRequest request) {
        Mechanic mechanic = mechanicRepository.findById(request.getMechanicId())
                .orElseThrow(() -> new BusinessException("Mechanic not found"));

        return toMechanicScheduleResponse(mechanicScheduleRepository.save(toMechanicSchedule(request, mechanic)));
    }

    public PageResponse<MechanicScheduleResponse> findAllSchedules(int page, int size) {
        Page<MechanicSchedule> schedulePage = mechanicScheduleRepository.findAll(PageRequest.of(page-1, size));
        List<MechanicScheduleResponse> mechanicScheduleResponse = schedulePage.stream()
                .map(this::toMechanicScheduleResponse)
                .toList();

        return PageResponse.<MechanicScheduleResponse>builder()
                .content(mechanicScheduleResponse)
                .number(schedulePage.getNumber()+1)
                .size(schedulePage.getSize())
                .totalElements(schedulePage.getTotalElements())
                .totalPages(schedulePage.getTotalPages())
                .first(schedulePage.isFirst())
                .last(schedulePage.isLast())
                .build();
    }

    public MechanicScheduleResponse findScheduleById(Integer id) {
        return mechanicScheduleRepository.findById(id)
                .map(this::toMechanicScheduleResponse)
                .orElseThrow(() -> new NotFoundException("Schedule not found..."));
    }

    @Transactional
    public void deleteSchedule(Integer id) {
        MechanicSchedule mechanicSchedule = mechanicScheduleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Schedule not found..."));

        mechanicScheduleRepository.delete(mechanicSchedule);
    }



    public MechanicSchedule toMechanicSchedule(CreateMechanicScheduleRequest request, Mechanic mechanic){
        return MechanicSchedule.builder()
                .mechanic(mechanic)
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();
    }

    public MechanicScheduleResponse toMechanicScheduleResponse(MechanicSchedule mechanicSchedule){
        return MechanicScheduleResponse.builder()
                .id(mechanicSchedule.getId())
                .mechanicId(mechanicSchedule.getMechanic().getId())
                .dayOfWeek(mechanicSchedule.getDayOfWeek())
                .startTime(mechanicSchedule.getStartTime())
                .endTime(mechanicSchedule.getEndTime())
                .build();
    }
}
