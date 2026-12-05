package com.kh.rupp_dev.boukryuniversity.service.impl;

import com.kh.rupp_dev.boukryuniversity.dto.request.SaveAttendanceRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.ClassScheduleAttendanceResponse;
import com.kh.rupp_dev.boukryuniversity.dto.response.StudentAttendanceViewResponse;
import com.kh.rupp_dev.boukryuniversity.constant.ClassSessionStatus;
import com.kh.rupp_dev.boukryuniversity.entity.Attendance;
import com.kh.rupp_dev.boukryuniversity.entity.Class;
import com.kh.rupp_dev.boukryuniversity.entity.Course;
import com.kh.rupp_dev.boukryuniversity.entity.CourseSchedule;
import com.kh.rupp_dev.boukryuniversity.entity.Student;
import com.kh.rupp_dev.boukryuniversity.entity.Subject;
import com.kh.rupp_dev.boukryuniversity.entity.User;
import com.kh.rupp_dev.boukryuniversity.exception.ResourceNotFoundException;
import com.kh.rupp_dev.boukryuniversity.repository.AttendanceRepository;
import com.kh.rupp_dev.boukryuniversity.repository.ClassRepository;
import com.kh.rupp_dev.boukryuniversity.repository.CourseScheduleRepository;
import com.kh.rupp_dev.boukryuniversity.repository.StudentRepository;
import com.kh.rupp_dev.boukryuniversity.repository.SubjectRepository;
import com.kh.rupp_dev.boukryuniversity.repository.UserRepository;
import com.kh.rupp_dev.boukryuniversity.service.AttendanceService;
import com.kh.rupp_dev.boukryuniversity.service.SessionProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private final CourseScheduleRepository courseScheduleRepository;
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;
    private final SessionProcessingService sessionProcessingService;

    @Override
    @Transactional
    public ClassScheduleAttendanceResponse getClassScheduleAttendance(UUID scheduleId, LocalDate sessionDate) {
        if (sessionDate == null) {
            throw new IllegalArgumentException("Session date is required");
        }
        CourseSchedule schedule = courseScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Course schedule not found with id: " + scheduleId));

        Course course = schedule.getCourse();
        UUID subjectId = course.getCourseId().getSubjectId();
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + subjectId));

        Class targetClass = resolveClass(schedule, subject);
        if (targetClass == null) {
            throw new ResourceNotFoundException("No class linked to schedule id: " + scheduleId);
        }

        List<Student> enrolledStudents = studentRepository.findAllByClazzId(targetClass.getId());
        var session = sessionProcessingService.getSession(scheduleId, sessionDate);
        List<Attendance> existingRecords = attendanceRepository.findAllByClassIdAndSubjectIdAndSessionDate(
                targetClass.getId(), subjectId, sessionDate
        );

        Map<UUID, String> statusByStudentId = existingRecords.stream()
                .collect(Collectors.toMap(
                        a -> a.getStudent().getId(),
                        a -> a.getStatus().name(),
                        (first, second) -> first
                ));
        Map<UUID, String> remarksByStudentId = existingRecords.stream()
                .collect(Collectors.toMap(a -> a.getStudent().getId(), Attendance::getRemarks, (first, second) -> first));

        List<ClassScheduleAttendanceResponse.StudentAttendanceItem> items = enrolledStudents.stream()
                .map(student -> ClassScheduleAttendanceResponse.StudentAttendanceItem.builder()
                        .studentId(student.getId())
                        .studentCode(student.getStudentCode())
                        .khFirstName(student.getKhFirstName())
                        .khLastName(student.getKhLastName())
                        .enFirstName(student.getEnFirstName())
                        .enLastName(student.getEnLastName())
                        .gender(student.getGender())
                        .status(statusByStudentId.get(student.getId()))
                        .remarks(remarksByStudentId.get(student.getId()))
                        .build())
                .toList();

        return ClassScheduleAttendanceResponse.builder()
                .scheduleId(schedule.getId())
                .sessionDate(sessionDate)
                .classId(targetClass.getId())
                .className(targetClass.getName())
                .subjectId(subject.getId())
                .subjectName(subject.getName())
                .courseName(course.getName())
                .instructorId(course.getInstructor() != null ? course.getInstructor().getId() : null)
                .instructorName(course.getInstructor() != null ? course.getInstructor().getFullName() : "Instructor not assigned")
                .startTime(schedule.getStartTime().toString())
                .endTime(schedule.getEndTime().toString())
                .room("Room " + schedule.getRoom())
                .alreadySubmitted(!existingRecords.isEmpty())
                .sessionStatus(session.getStatus())
                .cancellationReason(session.getCancellationReason())
                .holidayNameEn(session.getHolidayNameEn())
                .holidayNameKh(session.getHolidayNameKh())
                .readOnly((session.getStatus() == ClassSessionStatus.HOLIDAY_NO_CLASS
                        || session.getStatus() == ClassSessionStatus.TEACHER_NO_CLASS) && !session.isManualOverride())
                .students(items)
                .build();
    }

    @Override
    @Transactional
    public ClassScheduleAttendanceResponse saveAttendance(SaveAttendanceRequest request) {
        if (request.getSessionDate() == null || request.getRecords() == null || request.getRecords().isEmpty()) {
            throw new IllegalArgumentException("Session date and attendance records are required");
        }
        Class targetClass = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new ResourceNotFoundException("Class not found with id: " + request.getClassId()));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id: " + request.getSubjectId()));

        CourseSchedule schedule = request.getScheduleId() != null
                ? courseScheduleRepository.findById(request.getScheduleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course schedule not found with id: " + request.getScheduleId()))
                : null;
        var currentSession = schedule == null ? null
                : sessionProcessingService.getSession(schedule.getId(), request.getSessionDate());
        if (currentSession != null && (currentSession.getStatus() == ClassSessionStatus.HOLIDAY_NO_CLASS
                || currentSession.getStatus() == ClassSessionStatus.TEACHER_NO_CLASS)
                && !currentSession.isManualOverride()) {
            throw new IllegalStateException("Attendance is disabled for this no-class session");
        }
        if (schedule != null) {
            UUID scheduledSubjectId = schedule.getCourse().getCourseId().getSubjectId();
            if (!subject.getId().equals(scheduledSubjectId)) {
                throw new IllegalArgumentException("Selected subject does not match the course schedule");
            }
            if (schedule.getClazz() == null || !targetClass.getId().equals(schedule.getClazz().getId())) {
                throw new IllegalArgumentException("Selected class does not match the course schedule");
            }
            if (schedule.getDayOfWeek() != request.getSessionDate().getDayOfWeek()
                    || request.getSessionDate().isBefore(schedule.getCourse().getStartAt())
                    || request.getSessionDate().isAfter(schedule.getCourse().getEndAt())) {
                throw new IllegalArgumentException("Session date is outside the selected course schedule");
            }
        }
        User instructor = request.getInstructorId() != null
                ? userRepository.findById(request.getInstructorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Instructor not found with id: " + request.getInstructorId()))
                : null;

        Set<UUID> requestStudentIds = new HashSet<>();
        request.getRecords().forEach(record -> {
            if (!requestStudentIds.add(record.getStudentId())) {
                throw new IllegalArgumentException("Attendance request contains duplicate student: " + record.getStudentId());
            }
        });

        Map<UUID, Attendance> existingByStudent = attendanceRepository.findAllByClassIdAndSubjectIdAndSessionDate(
                targetClass.getId(), subject.getId(), request.getSessionDate()
        ).stream().collect(Collectors.toMap(a -> a.getStudent().getId(), a -> a, (first, second) -> first));

        List<Attendance> toSave = request.getRecords().stream().map(record -> {

            Student student = studentRepository.findById(record.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + record.getStudentId()));
            if (student.getClazz() == null || !targetClass.getId().equals(student.getClazz().getId())) {
                throw new IllegalArgumentException("Student " + record.getStudentId() + " is not enrolled in the selected class");
            }

            Attendance attendance = existingByStudent.getOrDefault(record.getStudentId(), new Attendance());
            attendance.setCourseSchedule(schedule);
            attendance.setClazz(targetClass);
            attendance.setSubject(subject);
            attendance.setStudent(student);
            attendance.setInstructor(instructor);
            attendance.setSessionDate(request.getSessionDate());
            attendance.setStatus(record.getStatus());
            attendance.setRemarks(record.getRemarks());
            return attendance;
        }).toList();

        attendanceRepository.saveAll(toSave);

        if (schedule != null) {
            if (request.getSessionDate().isBefore(LocalDate.now())
                    || !java.time.LocalTime.now().isBefore(schedule.getEndTime())) {
                // Saving after the scheduled window closes completes the session; in-window attendance remains editable.
                sessionProcessingService.markAttendanceCompleted(schedule.getId(), request.getSessionDate());
            }
            return getClassScheduleAttendance(schedule.getId(), request.getSessionDate());
        }

        return ClassScheduleAttendanceResponse.builder()
                .sessionDate(request.getSessionDate())
                .classId(targetClass.getId())
                .className(targetClass.getName())
                .subjectId(subject.getId())
                .subjectName(subject.getName())
                .alreadySubmitted(true)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentAttendanceViewResponse> getAllStudentAttendance() {
        return attendanceRepository.findAllWithDetails().stream()
                .map(a -> StudentAttendanceViewResponse.builder()
                        .classId(a.getClazz().getId())
                        .subjectId(a.getSubject().getId())
                        .className(a.getClazz().getName())
                        .subjectName(a.getSubject().getName())
                        .student(a.getStudent().getId())
                        .khFirstName(a.getStudent().getKhFirstName())
                        .khLastName(a.getStudent().getKhLastName())
                        .enFirstName(a.getStudent().getEnFirstName())
                        .enLastName(a.getStudent().getEnLastName())
                        .instructorId(a.getInstructor() != null ? a.getInstructor().getId() : null)
                        .fullName(a.getInstructor() != null ? a.getInstructor().getFullName() : "N/A")
                        .status(a.getStatus().name())
                        .idDeleted(false)
                        .createAt(a.getSessionDate())
                        .build())
                .toList();
    }

    private Class resolveClass(CourseSchedule schedule, Subject subject) {
        return schedule.getClazz();
    }
}
