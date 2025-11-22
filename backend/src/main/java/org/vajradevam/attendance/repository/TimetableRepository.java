package org.vajradevam.attendance.repository;

import org.vajradevam.attendance.entity.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findByTeacherId(Long teacherId);
    List<Timetable> findByClassEntityId(Long classId);
    List<Timetable> findByTeacherIdAndDayOfWeek(Long teacherId, String dayOfWeek);
}
