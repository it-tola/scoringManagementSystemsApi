package com.kh.rupp_dev.boukryuniversity.service.impl;

import com.kh.rupp_dev.boukryuniversity.constant.AttendanceStatus;
import com.kh.rupp_dev.boukryuniversity.dto.request.SaveAttendanceRequest;
import com.kh.rupp_dev.boukryuniversity.dto.response.ClassScheduleAttendanceResponse;
import com.kh.rupp_dev.boukryuniversity.entity.Class;
import com.kh.rupp_dev.boukryuniversity.entity.Course;
import com.kh.rupp_dev.boukryuniversity.entity.CourseSchedule;
import com.kh.rupp_dev.boukryuniversity.entity.Student;
import com.kh.rupp_dev.boukryuniversity.entity.Subject;
import com.kh.rupp_dev.boukryuniversity.entity.composite.CourseId;
import com.kh.rupp_dev.boukryuniversity.exception.DuplicateResourceException;
import com.kh.rupp_dev.boukryuniversity.repository.AttendanceRepository;
import com.kh.rupp_dev.boukryuniversity.repository.ClassRepository;
import com.kh.rupp_dev.boukryuniversity.repository.CourseScheduleRepository;
import com.kh.rupp_dev.boukryuniversity.repository.StudentRepository;
import com.kh.rupp_dev.boukryuniversity.repository.SubjectRepository;
import com.kh.rupp_dev.boukryuniversity.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceImplTest {

    @Mock
    private CourseScheduleRepository courseScheduleRepository;
    @Mock
    private AttendanceRepository attendanceRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private ClassRepository classRepository;
    @Mock
    private SubjectRepository subjectRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    @Test
    void saveAttendance_preventsDuplicateRecords() {
        UUID classId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 12, 7);

        Class clazz = new Class();
        clazz.setId(classId);
        clazz.setName("Class A");

        Subject subject = new Subject();
        subject.setId(subjectId);
        subject.setName("Web Development");

        when(classRepository.findById(classId)).thenReturn(Optional.of(clazz));
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(subject));
        when(attendanceRepository.existsByStudentIdAndClazzIdAndSubjectIdAndSessionDate(studentId, classId, subjectId, date))
                .thenReturn(true);

        SaveAttendanceRequest.StudentAttendanceRecordRequest item = new SaveAttendanceRequest.StudentAttendanceRecordRequest();
        item.setStudentId(studentId);
        item.setStatus(AttendanceStatus.PRESENT);

        SaveAttendanceRequest request = new SaveAttendanceRequest();
        request.setClassId(classId);
        request.setSubjectId(subjectId);
        request.setSessionDate(date);
        request.setRecords(List.of(item));

        assertThrows(DuplicateResourceException.class, () -> attendanceService.saveAttendance(request));
        verify(attendanceRepository, never()).saveAll(anyList());
    }

    @Test
    void getClassScheduleAttendance_loadsEnrolledStudents() {
        UUID scheduleId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        LocalDate date = LocalDate.of(2026, 12, 7);

        Class clazz = new Class();
        clazz.setId(classId);
        clazz.setName("Class A");

        Subject subject = new Subject();
        subject.setId(subjectId);
        subject.setName("Web Development");

        Course course = new Course();
        course.setCourseId(new CourseId(UUID.randomUUID(), subjectId));
        course.setName("Web Development");

        CourseSchedule schedule = new CourseSchedule();
        schedule.setId(scheduleId);
        schedule.setCourse(course);
        schedule.setClazz(clazz);
        schedule.setStartTime(LocalTime.of(8, 0));
        schedule.setEndTime(LocalTime.of(10, 0));
        schedule.setRoom(101);

        Student student = new Student();
        student.setId(studentId);
        student.setStudentCode("ST0001");
        student.setEnFirstName("Sok");
        student.setEnLastName("Dara");

        when(courseScheduleRepository.findById(scheduleId)).thenReturn(Optional.of(schedule));
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(subject));
        when(studentRepository.findAllByClazzId(classId)).thenReturn(List.of(student));
        when(attendanceRepository.findAllByClassIdAndSubjectIdAndSessionDate(classId, subjectId, date))
                .thenReturn(List.of());

        ClassScheduleAttendanceResponse response = attendanceService.getClassScheduleAttendance(scheduleId, date);

        assertEquals(classId, response.getClassId());
        assertEquals("Class A", response.getClassName());
        assertFalse(response.isAlreadySubmitted());
        assertEquals(1, response.getStudents().size());
        assertEquals("ST0001", response.getStudents().get(0).getStudentCode());
    }
}
