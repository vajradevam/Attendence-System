package org.vajradevam.attendance.repository;

import org.vajradevam.attendance.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByClassEntityIdAndDate(Long classId, LocalDate date);

    List<Attendance> findByStudentIdAndDateBetween(Long studentId, LocalDate startDate, LocalDate endDate);

    Optional<Attendance> findByStudentIdAndDateAndClassEntityId(Long studentId, LocalDate date, Long classId);

    List<Attendance> findByClassEntityId(Long classId);

    @Query("SELECT a FROM Attendance a WHERE a.classEntity.id = :classId AND a.date BETWEEN :startDate AND :endDate")
    List<Attendance> findByClassAndDateRange(@Param("classId") Long classId,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.classEntity.id = :classId AND a.status = 'PRESENT' AND a.date BETWEEN :startDate AND :endDate")
    Long countPresentByClassAndDateRange(@Param("classId") Long classId,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.status = 'PRESENT'")
    Long countPresentByStudent(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId")
    Long countTotalByStudent(@Param("studentId") Long studentId);
}
