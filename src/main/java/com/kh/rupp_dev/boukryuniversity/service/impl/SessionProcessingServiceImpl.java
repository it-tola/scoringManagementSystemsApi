package com.kh.rupp_dev.boukryuniversity.service.impl;

import com.kh.rupp_dev.boukryuniversity.constant.AttendanceStatus;
import com.kh.rupp_dev.boukryuniversity.constant.AutoAttendanceAction;
import com.kh.rupp_dev.boukryuniversity.constant.ClassSessionStatus;
import com.kh.rupp_dev.boukryuniversity.dto.request.MarkNoClassRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.ScheduleSessionResponse;
import com.kh.rupp_dev.boukryuniversity.entity.Attendance;
import com.kh.rupp_dev.boukryuniversity.entity.Class;
import com.kh.rupp_dev.boukryuniversity.entity.CourseSchedule;
import com.kh.rupp_dev.boukryuniversity.entity.HolidayConfig;
import com.kh.rupp_dev.boukryuniversity.entity.ScheduleSession;
import com.kh.rupp_dev.boukryuniversity.entity.Student;
import com.kh.rupp_dev.boukryuniversity.entity.Subject;
import com.kh.rupp_dev.boukryuniversity.entity.User;
import com.kh.rupp_dev.boukryuniversity.exception.ResourceNotFoundException;
import com.kh.rupp_dev.boukryuniversity.repository.AttendanceRepository;
import com.kh.rupp_dev.boukryuniversity.repository.CourseScheduleRepository;
import com.kh.rupp_dev.boukryuniversity.repository.HolidayConfigRepository;
import com.kh.rupp_dev.boukryuniversity.repository.ScheduleSessionRepository;
import com.kh.rupp_dev.boukryuniversity.repository.StudentRepository;
import com.kh.rupp_dev.boukryuniversity.repository.SubjectRepository;
import com.kh.rupp_dev.boukryuniversity.service.SessionProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionProcessingServiceImpl implements SessionProcessingService {

    private static final ZoneId CAMBODIA_ZONE = ZoneId.of("Asia/Phnom_Penh");
    private static final String AUTO_REMARK_PREFIX = "Auto-recorded:";

    private final CourseScheduleRepository courseScheduleRepository;
    private final ScheduleSessionRepository scheduleSessionRepository;
    private final HolidayConfigRepository holidayConfigRepository;
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    @Value("${attendance.auto-mark-unheld-sessions:false}")
    private boolean autoMarkUnheldSessions;

    @Value("${attendance.auto-mark-teacher-no-class-status:EXCUSED}")
    private String teacherNoClassAttendanceStatus;

    @Value("${attendance.auto-mark-unheld-lookback-days:7}")
    private int unheldLookbackDays;

    @Override
    @Transactional
    public void processDate(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("date is required");
        for (CourseSchedule schedule : courseScheduleRepository.findAllWithCourseDetails()) {
            if (!isScheduledOn(schedule, date)) continue;
            processScheduleDate(schedule, date);
        }
    }

    @Scheduled(cron = "${attendance.processing-cron:0 10 0 * * *}", zone = "Asia/Phnom_Penh")
    @Transactional
    public void runDailyAttendanceProcessing() {
        LocalDate today = LocalDate.now(CAMBODIA_ZONE);
        int lookback = Math.max(1, Math.min(unheldLookbackDays, 31));
        for (int daysAgo = lookback; daysAgo >= 0; daysAgo--) {
            processDate(today.minusDays(daysAgo));
        }
    }

    @Override
    @Transactional
    public ScheduleSessionResponse getSession(UUID scheduleId, LocalDate date) {
        CourseSchedule schedule = getSchedule(scheduleId);
        if (!isScheduledOn(schedule, date)) {
            throw new IllegalArgumentException("The selected schedule does not meet on " + date);
        }
        processScheduleDate(schedule, date);
        return toResponse(scheduleSessionRepository.findByCourseScheduleIdAndSessionDate(scheduleId, date)
                .orElseThrow());
    }

    @Override
    @Transactional
    public ScheduleSessionResponse markTeacherNoClass(UUID scheduleId, LocalDate date, MarkNoClassRequest request, User actor) {
        CourseSchedule schedule = getSchedule(scheduleId);
        validateScheduledDate(schedule, date);
        authorizeTeacherOrAdmin(schedule, actor);

        processScheduleDate(schedule, date);
        ScheduleSession session = getOrCreateSession(schedule, date);
        if (session.getStatus() == ClassSessionStatus.HOLIDAY_NO_CLASS && !session.isManualOverride()) {
            throw new IllegalStateException("This session is already marked as a holiday or school no-class day");
        }
        session.setStatus(ClassSessionStatus.TEACHER_NO_CLASS);
        session.setCancellationReason(request.getReason().trim());
        session.setHolidayConfig(null);
        session.setUpdatedBy(actor);
        session.setManualOverride(false);
        applyAttendance(schedule, date, session, AttendanceStatus.valueOf(teacherNoClassAttendanceStatus),
                AUTO_REMARK_PREFIX + " Teacher No Class: " + request.getReason().trim());
        session.setAttendanceProcessed(true);
        return toResponse(scheduleSessionRepository.save(session));
    }

    @Override
    @Transactional
    public ScheduleSessionResponse overrideSession(UUID scheduleId, LocalDate date, User actor) {
        CourseSchedule schedule = getSchedule(scheduleId);
        validateScheduledDate(schedule, date);
        ScheduleSession session = getOrCreateSession(schedule, date);
        session.setStatus(ClassSessionStatus.SCHEDULED);
        session.setCancellationReason(null);
        session.setHolidayConfig(null);
        session.setManualOverride(true);
        session.setAttendanceProcessed(false);
        session.setUpdatedBy(actor);
        return toResponse(scheduleSessionRepository.save(session));
    }

    @Override
    @Transactional
    public void markAttendanceCompleted(UUID scheduleId, LocalDate date) {
        CourseSchedule schedule = getSchedule(scheduleId);
        validateScheduledDate(schedule, date);
        ScheduleSession session = getOrCreateSession(schedule, date);
        if (session.getStatus() != ClassSessionStatus.HOLIDAY_NO_CLASS
                && session.getStatus() != ClassSessionStatus.TEACHER_NO_CLASS) {
            session.setStatus(ClassSessionStatus.COMPLETED);
            session.setAttendanceProcessed(true);
            scheduleSessionRepository.save(session);
        }
    }

    private void processScheduleDate(CourseSchedule schedule, LocalDate date) {
        ScheduleSession session = getOrCreateSession(schedule, date);
        if (session.isManualOverride()) return;

        Subject subject = findSubject(schedule);
        UUID departmentId = subject.getDepartment() == null ? null : subject.getDepartment().getId();
        List<HolidayConfig> holidays = holidayConfigRepository.findActiveForDateAndDepartment(date, departmentId);
        if (!holidays.isEmpty()) {
            HolidayConfig holiday = holidays.get(0); // Department-specific entries are ordered ahead of global entries.
            session.setStatus(ClassSessionStatus.HOLIDAY_NO_CLASS);
            session.setHolidayConfig(holiday);
            session.setCancellationReason(holiday.getNameEn());
            if (!session.isAttendanceProcessed()) {
                applyHolidayAction(schedule, date, session, holiday);
                session.setAttendanceProcessed(true);
            }
            scheduleSessionRepository.save(session);
            return;
        }

        if (session.getStatus() == ClassSessionStatus.HOLIDAY_NO_CLASS) {
            // The holiday was disabled or removed. Keep any historical auto-records, but allow attendance again.
            session.setStatus(ClassSessionStatus.SCHEDULED);
            session.setHolidayConfig(null);
            session.setCancellationReason(null);
            session.setAttendanceProcessed(false);
        }

        if (session.getStatus() == ClassSessionStatus.TEACHER_NO_CLASS) return;
        if (isSessionOver(schedule, date)) {
            if (autoMarkUnheldSessions && !session.isAttendanceProcessed()) {
                session.setStatus(ClassSessionStatus.TEACHER_NO_CLASS);
                session.setCancellationReason("Automatically marked because the scheduled class window ended without attendance.");
                applyAttendance(schedule, date, session, AttendanceStatus.valueOf(teacherNoClassAttendanceStatus),
                        AUTO_REMARK_PREFIX + " Teacher No Class (automatic; scheduled window ended without attendance)");
                session.setAttendanceProcessed(true);
            } else if (session.getStatus() == ClassSessionStatus.SCHEDULED) {
                session.setStatus(ClassSessionStatus.COMPLETED);
            }
        }
        scheduleSessionRepository.save(session);
    }

    private void applyHolidayAction(CourseSchedule schedule, LocalDate date, ScheduleSession session, HolidayConfig holiday) {
        AttendanceStatus status = switch (holiday.getAutoAttendanceAction()) {
            case SKIP -> null;
            case MARK_EXCUSED -> AttendanceStatus.EXCUSED;
            case MARK_PRESENT -> AttendanceStatus.PRESENT;
        };
        if (status != null) {
            String note = AUTO_REMARK_PREFIX + " Holiday: " + holiday.getNameEn();
            applyAttendance(schedule, date, session, status, note);
        }
    }

    private void applyAttendance(CourseSchedule schedule, LocalDate date, ScheduleSession session,
                                AttendanceStatus status, String autoRemark) {
        Class clazz = schedule.getClazz();
        if (clazz == null) return;
        Subject subject = findSubject(schedule);
        List<Student> students = studentRepository.findAllByClazzId(clazz.getId());
        Map<UUID, Attendance> existingByStudent = new HashMap<>();
        attendanceRepository.findAllByClassIdAndSubjectIdAndSessionDate(clazz.getId(), subject.getId(), date)
                .forEach(attendance -> existingByStudent.put(attendance.getStudent().getId(), attendance));

        List<Attendance> changes = new ArrayList<>();
        for (Student student : students) {
            Attendance attendance = existingByStudent.get(student.getId());
            if (attendance != null && (attendance.getRemarks() == null || !attendance.getRemarks().startsWith(AUTO_REMARK_PREFIX))) {
                continue; // Preserve records entered by a person.
            }
            if (attendance == null) attendance = new Attendance();
            attendance.setCourseSchedule(schedule);
            attendance.setClazz(clazz);
            attendance.setSubject(subject);
            attendance.setStudent(student);
            attendance.setInstructor(schedule.getCourse().getInstructor());
            attendance.setSessionDate(date);
            attendance.setStatus(status);
            attendance.setRemarks(autoRemark);
            changes.add(attendance);
        }
        if (!changes.isEmpty()) attendanceRepository.saveAll(changes);
    }

    private ScheduleSession getOrCreateSession(CourseSchedule schedule, LocalDate date) {
        return scheduleSessionRepository.findByCourseScheduleIdAndSessionDate(schedule.getId(), date)
                .orElseGet(() -> {
                    ScheduleSession session = new ScheduleSession();
                    session.setCourseSchedule(schedule);
                    session.setSessionDate(date);
                    session.setStatus(ClassSessionStatus.SCHEDULED);
                    return scheduleSessionRepository.save(session);
                });
    }

    private CourseSchedule getSchedule(UUID scheduleId) {
        return courseScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Course schedule not found with id: " + scheduleId));
    }

    private Subject findSubject(CourseSchedule schedule) {
        UUID subjectId = schedule.getCourse().getCourseId().getSubjectId();
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));
    }

    private boolean isScheduledOn(CourseSchedule schedule, LocalDate date) {
        return schedule.getDayOfWeek() == date.getDayOfWeek()
                && !date.isBefore(schedule.getCourse().getStartAt())
                && !date.isAfter(schedule.getCourse().getEndAt());
    }

    private void validateScheduledDate(CourseSchedule schedule, LocalDate date) {
        if (!isScheduledOn(schedule, date)) {
            throw new IllegalArgumentException("The selected schedule does not meet on " + date);
        }
    }

    private boolean isSessionOver(CourseSchedule schedule, LocalDate date) {
        LocalDate today = LocalDate.now(CAMBODIA_ZONE);
        if (date.isBefore(today)) return true;
        return date.equals(today) && !LocalTime.now(CAMBODIA_ZONE).isBefore(schedule.getEndTime());
    }

    private void authorizeTeacherOrAdmin(CourseSchedule schedule, User actor) {
        if (actor == null || actor.getRole() == null) throw new IllegalArgumentException("Authenticated user is required");
        if ("ROLE_ADMIN".equals(actor.getRole().getName())) return;
        if (schedule.getCourse().getInstructor() == null
                || !schedule.getCourse().getInstructor().getId().equals(actor.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only the assigned instructor or an administrator can cancel this class");
        }
    }

    private ScheduleSessionResponse toResponse(ScheduleSession session) {
        HolidayConfig holiday = session.getHolidayConfig();
        return ScheduleSessionResponse.builder()
                .scheduleId(session.getCourseSchedule().getId())
                .sessionDate(session.getSessionDate())
                .status(session.getStatus())
                .cancellationReason(session.getCancellationReason())
                .holidayNameEn(holiday == null ? null : holiday.getNameEn())
                .holidayNameKh(holiday == null ? null : holiday.getNameKh())
                .attendanceProcessed(session.isAttendanceProcessed())
                .manualOverride(session.isManualOverride())
                .build();
    }
}
