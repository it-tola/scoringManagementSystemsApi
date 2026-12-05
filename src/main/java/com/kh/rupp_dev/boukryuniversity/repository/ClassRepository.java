package com.kh.rupp_dev.boukryuniversity.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.kh.rupp_dev.boukryuniversity.entity.Class;
import com.kh.rupp_dev.boukryuniversity.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ClassRepository extends JpaRepository<Class, UUID> {

	boolean existsByNameAndAcademicYearAndGeneration(String name, String academicYear, Integer generation);

	boolean existsByNameAndAcademicYearAndGenerationAndIdNot(String name, String academicYear, Integer generation, UUID id);

	Optional<Department> findByDepartment(Department department);

	List<Class> findAllByDepartmentId(UUID departmentId);

	Page<Class> findAllByDepartmentId(UUID departmentId, Pageable pageable);

	@Query("select count(student) from Student student where student.clazz.id = :classId")
	long countStudentsByClassId(@Param("classId") UUID classId);
}
