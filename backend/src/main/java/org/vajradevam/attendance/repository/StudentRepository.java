package org.vajradevam.attendance.repository;

import org.vajradevam.attendance.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByRollNumber(String rollNumber);
    List<Student> findByClassEntityId(Long classId);
    Boolean existsByRollNumber(String rollNumber);
}
