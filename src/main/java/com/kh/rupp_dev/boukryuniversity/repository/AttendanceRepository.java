package com.kh.rupp_dev.boukryuniversity.repository;

import com.kh.rupp_dev.boukryuniversity.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, UUID> {

    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.student s
            WHERE a.clazz.id = :classId
              AND a.subject.id = :subjectId
              AND a.sessionDate = :sessionDate
            """)
    List<Attendance> findAllByClassIdAndSubjectIdAndSessionDate(
            @Param("classId") UUID classId,
            @Param("subjectId") UUID subjectId,
            @Param("sessionDate") LocalDate sessionDate
    );

    List<Attendance> findAllByClazzIdAndSubjectIdAndSessionDate(UUID classId, UUID subjectId, LocalDate sessionDate);

    boolean existsByClazzIdAndSubjectIdAndSessionDate(UUID classId, UUID subjectId, LocalDate sessionDate);

    boolean existsByStudentIdAndClazzIdAndSubjectIdAndSessionDate(
            UUID studentId,
            UUID classId,
            UUID subjectId,
            LocalDate sessionDate
    );

    @Query("""
            SELECT a FROM Attendance a
            JOIN FETCH a.clazz c
            JOIN FETCH a.subject sub
            JOIN FETCH a.student st
            LEFT JOIN FETCH a.instructor ins
            ORDER BY a.sessionDate DESC, a.creationAt DESC
            """)
    List<Attendance> findAllWithDetails();
}
