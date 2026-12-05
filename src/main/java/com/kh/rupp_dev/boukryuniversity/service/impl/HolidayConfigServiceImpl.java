package com.kh.rupp_dev.boukryuniversity.service.impl;

import com.kh.rupp_dev.boukryuniversity.config.CambodiaHolidayCalendarSeeder;
import com.kh.rupp_dev.boukryuniversity.dto.request.HolidayConfigRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.HolidayConfigResponse;
import com.kh.rupp_dev.boukryuniversity.dto.response.HolidaySeedResponse;
import com.kh.rupp_dev.boukryuniversity.entity.Department;
import com.kh.rupp_dev.boukryuniversity.entity.HolidayConfig;
import com.kh.rupp_dev.boukryuniversity.exception.ResourceNotFoundException;
import com.kh.rupp_dev.boukryuniversity.repository.DepartmentRepository;
import com.kh.rupp_dev.boukryuniversity.repository.HolidayConfigRepository;
import com.kh.rupp_dev.boukryuniversity.service.HolidayConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class HolidayConfigServiceImpl implements HolidayConfigService {

    private final HolidayConfigRepository holidayConfigRepository;
    private final DepartmentRepository departmentRepository;
    private final CambodiaHolidayCalendarSeeder calendarSeeder;

    @Override
    @Transactional(readOnly = true)
    public List<HolidayConfigResponse> getAll(Integer year, UUID departmentId) {
        LocalDate from = year == null ? null : LocalDate.of(year, 1, 1);
        LocalDate through = year == null ? null : LocalDate.of(year, 12, 31);
        return holidayConfigRepository.findForCalendar(from, through, departmentId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public HolidayConfigResponse create(HolidayConfigRequest request) {
        validateDates(request);
        HolidayConfig config = new HolidayConfig();
        applyRequest(config, request);
        config.setSeeded(false);
        return toResponse(holidayConfigRepository.save(config));
    }

    @Override
    @Transactional
    public HolidayConfigResponse update(UUID id, HolidayConfigRequest request) {
        validateDates(request);
        HolidayConfig config = holidayConfigRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday configuration not found with id: " + id));
        applyRequest(config, request);
        return toResponse(holidayConfigRepository.save(config));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        HolidayConfig config = holidayConfigRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday configuration not found with id: " + id));
        holidayConfigRepository.delete(config);
    }

    @Override
    @Transactional
    public HolidaySeedResponse seedCambodiaHolidays(int year) {
        return calendarSeeder.seed(year);
    }

    private void applyRequest(HolidayConfig config, HolidayConfigRequest request) {
        config.setNameEn(request.getNameEn().trim());
        config.setNameKh(trimToNull(request.getNameKh()));
        config.setKhmerLunarLabel(trimToNull(request.getKhmerLunarLabel()));
        config.setStartDate(request.getStartDate());
        config.setEndDate(request.getEndDate());
        config.setType(request.getType());
        config.setAutoAttendanceAction(request.getAutoAttendanceAction());
        config.setActive(request.isActive());
        if (request.getDepartmentId() == null) {
            config.setDepartment(null);
        } else {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + request.getDepartmentId()));
            config.setDepartment(department);
        }
    }

    private void validateDates(HolidayConfigRequest request) {
        if (request.getStartDate() != null && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("endDate must be on or after startDate");
        }
    }

    private HolidayConfigResponse toResponse(HolidayConfig config) {
        return HolidayConfigResponse.builder()
                .id(config.getId())
                .nameEn(config.getNameEn())
                .nameKh(config.getNameKh())
                .khmerLunarLabel(config.getKhmerLunarLabel())
                .startDate(config.getStartDate())
                .endDate(config.getEndDate())
                .type(config.getType())
                .departmentId(config.getDepartment() == null ? null : config.getDepartment().getId())
                .departmentName(config.getDepartment() == null ? "All departments" : config.getDepartment().getName())
                .autoAttendanceAction(config.getAutoAttendanceAction())
                .active(config.isActive())
                .seeded(config.isSeeded())
                .build();
    }

    private String trimToNull(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }
}
