package com.kh.rupp_dev.boukryuniversity.service.impl;

import com.kh.rupp_dev.boukryuniversity.dto.response.WeeklyClassScheduleResponse;
import com.kh.rupp_dev.boukryuniversity.entity.Class;
import com.kh.rupp_dev.boukryuniversity.entity.Course;
import com.kh.rupp_dev.boukryuniversity.entity.CourseSchedule;
import com.kh.rupp_dev.boukryuniversity.entity.Semester;
import com.kh.rupp_dev.boukryuniversity.entity.Subject;
import com.kh.rupp_dev.boukryuniversity.entity.User;
import com.kh.rupp_dev.boukryuniversity.entity.composite.CourseId;
import com.kh.rupp_dev.boukryuniversity.repository.AttendanceRepository;
import com.kh.rupp_dev.boukryuniversity.repository.ClassRepository;
import com.kh.rupp_dev.boukryuniversity.repository.CourseScheduleRepository;
import com.kh.rupp_dev.boukryuniversity.repository.SemesterRepository;
import com.kh.rupp_dev.boukryuniversity.repository.SubjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClassScheduleServiceImplTest {

    @Mock
    private CourseScheduleRepository courseScheduleRepository;
    @Mock
    private SubjectRepository subjectRepository;
    @Mock
    private SemesterRepository semesterRepository;
    @Mock
    private ClassRepository classRepository;
    @Mock
    private AttendanceRepository attendanceRepository;

    @InjectMocks
    private ClassScheduleServiceImpl classScheduleService;

    @Test
    void getWeeklySchedule_excludesWeekendsAndFiltersByDateRange() {
        UUID semesterId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID scheduleId = UUID.randomUUID();

        User instructor = new User();
        instructor.setId(UUID.randomUUID());
        instructor.setFullName("Oom Vannak");

        Course course = new Course();
        course.setCourseId(new CourseId(semesterId, subjectId));
        course.setName("Web Development");
        course.setStartAt(LocalDate.of(2026, 12, 1));
        course.setEndAt(LocalDate.of(2026, 12, 31));
        course.setInstructor(instructor);

        Class clazz = new Class();
        clazz.setId(classId);
        clazz.setName("Class A");

        CourseSchedule mondaySchedule = new CourseSchedule();
        mondaySchedule.setId(scheduleId);
        mondaySchedule.setCourse(course);
        mondaySchedule.setClazz(clazz);
        mondaySchedule.setDayOfWeek(DayOfWeek.MONDAY);
        mondaySchedule.setStartTime(LocalTime.of(8, 0));
        mondaySchedule.setEndTime(LocalTime.of(10, 0));
        mondaySchedule.setRoom(101);

        CourseSchedule saturdaySchedule = new CourseSchedule();
        saturdaySchedule.setId(UUID.randomUUID());
        saturdaySchedule.setCourse(course);
        saturdaySchedule.setClazz(clazz);
        saturdaySchedule.setDayOfWeek(DayOfWeek.SATURDAY);
        saturdaySchedule.setStartTime(LocalTime.of(8, 0));
        saturdaySchedule.setEndTime(LocalTime.of(10, 0));
        saturdaySchedule.setRoom(102);

        Subject subject = new Subject();
        subject.setId(subjectId);
        subject.setName("Web Development");

        Semester semester = new Semester();
        semester.setId(semesterId);
        semester.setName("Semester 1");

        when(courseScheduleRepository.findAllWithCourseDetails()).thenReturn(List.of(mondaySchedule, saturdaySchedule));
        when(subjectRepository.findById(subjectId)).thenReturn(Optional.of(subject));
        when(semesterRepository.findById(semesterId)).thenReturn(Optional.of(semester));
        when(attendanceRepository.existsByClazzIdAndSubjectIdAndSessionDate(classId, subjectId, LocalDate.of(2026, 12, 7)))
                .thenReturn(false);

        List<WeeklyClassScheduleResponse> result = classScheduleService.getWeeklySchedule(
                LocalDate.of(2026, 12, 7),
                LocalDate.of(2026, 12, 13)
        );

        assertEquals(1, result.size());
        WeeklyClassScheduleResponse item = result.get(0);
        assertEquals(scheduleId, item.getScheduleId());
        assertEquals("Class A", item.getClassName());
        assertEquals("Web Development", item.getSubjectName());
        assertEquals("Oom Vannak", item.getInstructorName());
        assertEquals(120, item.getDurationMinutes());
        assertEquals("Room 101", item.getRoom());
    }
}
