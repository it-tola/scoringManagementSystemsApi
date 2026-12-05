package com.kh.rupp_dev.boukryuniversity.service.impl;

import com.kh.rupp_dev.boukryuniversity.dto.response.WeeklyClassScheduleResponse;
import com.kh.rupp_dev.boukryuniversity.constant.ClassSessionStatus;
import com.kh.rupp_dev.boukryuniversity.entity.Class;
import com.kh.rupp_dev.boukryuniversity.entity.Course;
import com.kh.rupp_dev.boukryuniversity.entity.CourseSchedule;
import com.kh.rupp_dev.boukryuniversity.entity.Semester;
import com.kh.rupp_dev.boukryuniversity.entity.Subject;
import com.kh.rupp_dev.boukryuniversity.repository.AttendanceRepository;
import com.kh.rupp_dev.boukryuniversity.repository.ClassRepository;
import com.kh.rupp_dev.boukryuniversity.repository.CourseScheduleRepository;
import com.kh.rupp_dev.boukryuniversity.repository.SemesterRepository;
import com.kh.rupp_dev.boukryuniversity.repository.SubjectRepository;
import com.kh.rupp_dev.boukryuniversity.service.ClassScheduleService;
import com.kh.rupp_dev.boukryuniversity.service.SessionProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClassScheduleServiceImpl implements ClassScheduleService {

    private final CourseScheduleRepository courseScheduleRepository;
    private final SubjectRepository subjectRepository;
    private final SemesterRepository semesterRepository;
    private final AttendanceRepository attendanceRepository;
    private final ClassRepository classRepository;
    private final SessionProcessingService sessionProcessingService;

    @Override
    @Transactional(readOnly = true)
    public List<WeeklyClassScheduleResponse> getWeeklySchedule(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("startDate and endDate are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("endDate must not be before startDate");
        }

        List<CourseSchedule> schedules = courseScheduleRepository.findAllWithCourseDetails();
        List<WeeklyClassScheduleResponse> results = new ArrayList<>();

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            DayOfWeek day = date.getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                continue;
            }

            for (CourseSchedule schedule : schedules) {
                Course course = schedule.getCourse();
                if (schedule.getDayOfWeek() != day) {
                    continue;
                }
                if (date.isBefore(course.getStartAt()) || date.isAfter(course.getEndAt())) {
                    continue;
                }

                UUID subjectId = course.getCourseId().getSubjectId();
                UUID semesterId = course.getCourseId().getSemesterId();
                Subject subject = subjectRepository.findById(subjectId).orElse(null);
                Semester semester = semesterRepository.findById(semesterId).orElse(null);
                Class targetClass = resolveClass(schedule, subject);

                boolean submitted = targetClass != null &&
                        attendanceRepository.existsByClazzIdAndSubjectIdAndSessionDate(
                                targetClass.getId(), subjectId, date
                        );

                long durationMinutes = Duration.between(schedule.getStartTime(), schedule.getEndTime()).toMinutes();
                String status = resolveStatus(date, schedule.getStartTime(), schedule.getEndTime(), submitted);

                results.add(WeeklyClassScheduleResponse.builder()
                        .scheduleId(schedule.getId())
                        .courseName(course.getName())
                        .subjectId(subjectId)
                        .subjectName(subject != null ? subject.getName() : course.getName())
                        .semesterId(semesterId)
                        .semesterName(semester != null ? semester.getName() : "")
                        .classId(targetClass != null ? targetClass.getId() : null)
                        .className(targetClass != null ? targetClass.getName() : "Unassigned Class")
                        .instructorId(course.getInstructor() != null ? course.getInstructor().getId() : null)
                        .instructorName(course.getInstructor() != null ? course.getInstructor().getFullName() : "Instructor not assigned")
                        .dayOfWeek(day.name())
                        .sessionDate(date)
                        .startTime(schedule.getStartTime().toString())
                        .endTime(schedule.getEndTime().toString())
                        .durationMinutes(Math.max(durationMinutes, 0))
                        .room("Room " + schedule.getRoom())
                        .attendanceStatus(status)
                        .departmentId(subject != null && subject.getDepartment() != null ? subject.getDepartment().getId() : null)
                        .studentCount(targetClass != null ? Math.toIntExact(classRepository.countStudentsByClassId(targetClass.getId())) : 0)
                        .subjectCode(subject != null ? subject.getCode() : "")
                        .build());
            }
        }

        results.sort(Comparator.comparing(WeeklyClassScheduleResponse::getSessionDate)
                .thenComparing(WeeklyClassScheduleResponse::getStartTime));
        return results;
    }

    @Override
    @Transactional
    public List<WeeklyClassScheduleResponse> getAvailableClasses(LocalDate date, UUID departmentId, UUID subjectId, UUID classId) {
        if (date == null) {
            throw new IllegalArgumentException("date is required");
        }
        sessionProcessingService.processDate(date);
        return getWeeklySchedule(date, date).stream()
                .filter(item -> departmentId == null || departmentId.equals(item.getDepartmentId()))
                .filter(item -> subjectId == null || subjectId.equals(item.getSubjectId()))
                .filter(item -> classId == null || classId.equals(item.getClassId()))
                .map(item -> {
                    var session = sessionProcessingService.getSession(item.getScheduleId(), date);
                    item.setSessionStatus(session.getStatus());
                    item.setCancellationReason(session.getCancellationReason());
                    item.setHolidayNameEn(session.getHolidayNameEn());
                    item.setHolidayNameKh(session.getHolidayNameKh());
                    item.setAttendanceProcessed(session.isAttendanceProcessed());
                    item.setManualOverride(session.isManualOverride());

                    boolean attendanceTaken = item.getClassId() != null
                            && attendanceRepository.existsByClazzIdAndSubjectIdAndSessionDate(
                                    item.getClassId(), item.getSubjectId(), date);
                    if (session.getStatus() == ClassSessionStatus.HOLIDAY_NO_CLASS) {
                        item.setAttendanceStatus("Holiday - No Class");
                    } else if (session.getStatus() == ClassSessionStatus.TEACHER_NO_CLASS) {
                        item.setAttendanceStatus("Teacher No Class / Auto-Marked");
                    } else if (attendanceTaken) {
                        item.setAttendanceStatus("Completed");
                    } else if (session.getStatus() == ClassSessionStatus.COMPLETED) {
                        item.setAttendanceStatus("Not Taken");
                    } else if (date.equals(LocalDate.now())
                            && !LocalTime.now().isBefore(LocalTime.parse(item.getStartTime()))
                            && LocalTime.now().isBefore(LocalTime.parse(item.getEndTime()))) {
                        item.setAttendanceStatus("Ongoing");
                    } else {
                        item.setAttendanceStatus("Not Taken");
                    }
                    return item;
                })
                .toList();
    }

    private Class resolveClass(CourseSchedule schedule, Subject subject) {
        return schedule.getClazz();
    }

    private String resolveStatus(LocalDate sessionDate, LocalTime startTime, LocalTime endTime, boolean submitted) {
        if (submitted) {
            return "Submitted";
        }
        LocalDate today = LocalDate.now();
        if (sessionDate.isAfter(today)) {
            return "Not Started";
        }
        if (sessionDate.isBefore(today)) {
            return "Completed";
        }
        LocalTime now = LocalTime.now();
        if (now.isBefore(startTime)) {
            return "Not Started";
        }
        if (!now.isAfter(endTime)) {
            return "In Progress";
        }
        return "Completed";
    }
}
