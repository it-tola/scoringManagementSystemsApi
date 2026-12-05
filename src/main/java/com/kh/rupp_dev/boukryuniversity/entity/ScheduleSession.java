package com.kh.rupp_dev.boukryuniversity.entity;

import com.kh.rupp_dev.boukryuniversity.constant.ClassSessionStatus;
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
@Table(name = "tbl_schedule_session",
        uniqueConstraints = @UniqueConstraint(name = "uk_schedule_session_date", columnNames = {"course_schedule_id", "session_date"}),
        indexes = @Index(name = "idx_schedule_session_date_status", columnList = "session_date,session_status"))
@Getter
@Setter
@NoArgsConstructor
public class ScheduleSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "schedule_session_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_schedule_id", nullable = false)
    private CourseSchedule courseSchedule;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_status", nullable = false, length = 32)
    private ClassSessionStatus status = ClassSessionStatus.SCHEDULED;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "holiday_config_id")
    private HolidayConfig holidayConfig;

    @Column(name = "attendance_processed", nullable = false)
    private boolean attendanceProcessed;

    @Column(name = "manual_override", nullable = false)
    private boolean manualOverride;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by_user_id")
    private User updatedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
