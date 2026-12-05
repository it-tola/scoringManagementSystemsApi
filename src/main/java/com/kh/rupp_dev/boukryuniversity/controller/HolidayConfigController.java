package com.kh.rupp_dev.boukryuniversity.controller;

import com.kh.rupp_dev.boukryuniversity.dto.request.HolidayConfigRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.HolidayConfigResponse;
import com.kh.rupp_dev.boukryuniversity.dto.response.HolidaySeedResponse;
import com.kh.rupp_dev.boukryuniversity.payload.SingleResponse;
import com.kh.rupp_dev.boukryuniversity.service.HolidayConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/holiday-configs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class HolidayConfigController {

    private final HolidayConfigService holidayConfigService;

    @GetMapping
    public ResponseEntity<SingleResponse<List<HolidayConfigResponse>>> getAll(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) UUID departmentId
    ) {
        return ResponseEntity.ok(SingleResponse.success("Successfully retrieved holiday configurations.",
                holidayConfigService.getAll(year, departmentId)));
    }

    @PostMapping
    public ResponseEntity<SingleResponse<HolidayConfigResponse>> create(@Valid @RequestBody HolidayConfigRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(SingleResponse.success(
                "Holiday configuration created.", HttpStatus.CREATED, holidayConfigService.create(request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SingleResponse<HolidayConfigResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody HolidayConfigRequest request
    ) {
        return ResponseEntity.ok(SingleResponse.success("Holiday configuration updated.", holidayConfigService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<SingleResponse<Void>> delete(@PathVariable UUID id) {
        holidayConfigService.delete(id);
        return ResponseEntity.ok(SingleResponse.success("Holiday configuration deleted.", null));
    }

    @PostMapping("/seed/{year}")
    public ResponseEntity<SingleResponse<HolidaySeedResponse>> seedCambodiaHolidays(@PathVariable int year) {
        return ResponseEntity.ok(SingleResponse.success("Cambodia public holidays seeded.", holidayConfigService.seedCambodiaHolidays(year)));
    }
}
