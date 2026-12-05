package com.kh.rupp_dev.boukryuniversity.entity;

import com.kh.rupp_dev.boukryuniversity.constant.AutoAttendanceAction;
import com.kh.rupp_dev.boukryuniversity.constant.HolidayType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tbl_holiday_config", indexes = {
        @Index(name = "idx_holiday_config_dates", columnList = "start_date,end_date,active"),
        @Index(name = "idx_holiday_config_department", columnList = "department_id")
})
@Getter
@Setter
@NoArgsConstructor
public class HolidayConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "holiday_config_id")
    private UUID id;

    @Column(name = "name_en", nullable = false, length = 150)
    private String nameEn;

    @Column(name = "name_kh", length = 150)
    private String nameKh;

    @Column(name = "khmer_lunar_label", length = 150)
    private String khmerLunarLabel;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "holiday_type", nullable = false, length = 32)
    private HolidayType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Enumerated(EnumType.STRING)
    @Column(name = "auto_attendance_action", nullable = false, length = 24)
    private AutoAttendanceAction autoAttendanceAction = AutoAttendanceAction.SKIP;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "seeded", nullable = false)
    private boolean seeded;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
