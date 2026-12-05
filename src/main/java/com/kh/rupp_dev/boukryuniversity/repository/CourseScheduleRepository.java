package com.kh.rupp_dev.boukryuniversity.repository;

import com.kh.rupp_dev.boukryuniversity.entity.CourseSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseScheduleRepository extends JpaRepository<CourseSchedule, UUID> {

    @Query("""
            SELECT DISTINCT cs FROM CourseSchedule cs
            JOIN FETCH cs.course c
            LEFT JOIN FETCH c.instructor
            LEFT JOIN FETCH cs.clazz
            """)
    List<CourseSchedule> findAllWithCourseDetails();
}
