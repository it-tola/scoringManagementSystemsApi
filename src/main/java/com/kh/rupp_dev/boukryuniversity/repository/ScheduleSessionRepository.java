package com.kh.rupp_dev.boukryuniversity.repository;

import com.kh.rupp_dev.boukryuniversity.entity.ScheduleSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ScheduleSessionRepository extends JpaRepository<ScheduleSession, UUID> {
    Optional<ScheduleSession> findByCourseScheduleIdAndSessionDate(UUID scheduleId, LocalDate sessionDate);
}
