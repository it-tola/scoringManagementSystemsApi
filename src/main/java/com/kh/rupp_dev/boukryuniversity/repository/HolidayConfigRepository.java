package com.kh.rupp_dev.boukryuniversity.repository;

import com.kh.rupp_dev.boukryuniversity.entity.HolidayConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HolidayConfigRepository extends JpaRepository<HolidayConfig, UUID> {

    @Query("""
            select h from HolidayConfig h left join fetch h.department d
            where (:yearStart is null or h.endDate >= :yearStart)
              and (:yearEnd is null or h.startDate <= :yearEnd)
              and (:departmentId is null or h.department is null or d.id = :departmentId)
            order by h.startDate, h.nameEn
            """)
    List<HolidayConfig> findForCalendar(
            @Param("yearStart") LocalDate yearStart,
            @Param("yearEnd") LocalDate yearEnd,
            @Param("departmentId") UUID departmentId
    );

    @Query("""
            select h from HolidayConfig h left join fetch h.department d
            where h.active = true and h.startDate <= :date and h.endDate >= :date
              and (h.department is null or d.id = :departmentId)
            order by case when h.department is null then 1 else 0 end, h.startDate
            """)
    List<HolidayConfig> findActiveForDateAndDepartment(
            @Param("date") LocalDate date,
            @Param("departmentId") UUID departmentId
    );

    Optional<HolidayConfig> findFirstByNameEnAndStartDateAndEndDateAndTypeAndDepartmentIsNull(
            String nameEn, LocalDate startDate, LocalDate endDate,
            com.kh.rupp_dev.boukryuniversity.constant.HolidayType type
    );
}
