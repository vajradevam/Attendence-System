package org.vajradevam.attendance.service;

import org.vajradevam.attendance.dto.ClassStatistics;
import org.vajradevam.attendance.dto.OverviewStatistics;
import org.vajradevam.attendance.dto.StudentStatistics;
import org.vajradevam.attendance.entity.Attendance;
import org.vajradevam.attendance.entity.Student;
import org.vajradevam.attendance.repository.AttendanceRepository;
import org.vajradevam.attendance.repository.ClassRepository;
import org.vajradevam.attendance.repository.StudentRepository;
import org.vajradevam.attendance.repository.TimetableRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private TimetableRepository timetableRepository;

    public ClassStatistics getClassStatistics(Long classId, LocalDate date) {
        List<Student> students = studentRepository.findByClassEntityId(classId);
        List<Attendance> attendances = attendanceRepository.findByClassEntityIdAndDate(classId, date);

        long presentCount = attendances.stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT)
                .count();

        long totalStudents = students.size();
        long absentCount = totalStudents - presentCount;
        double percentage = totalStudents > 0 ? (presentCount * 100.0) / totalStudents : 0.0;

        return new ClassStatistics(
                classId,
                students.isEmpty() ? "" : students.get(0).getClassEntity().getName(),
                totalStudents,
                presentCount,
                absentCount,
                percentage,
                date.toString()
        );
    }

    public StudentStatistics getStudentStatistics(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Long totalDays = attendanceRepository.countTotalByStudent(studentId);
        Long presentDays = attendanceRepository.countPresentByStudent(studentId);
        Long absentDays = totalDays - presentDays;
        Double percentage = totalDays > 0 ? (presentDays * 100.0) / totalDays : 0.0;

        return new StudentStatistics(
                studentId,
                student.getName(),
                student.getRollNumber(),
                totalDays,
                presentDays,
                absentDays,
                percentage
        );
    }

    public OverviewStatistics getOverviewStatistics(Long teacherId, Integer days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days != null ? days : 30);

        List<Long> classIds = timetableRepository.findByTeacherId(teacherId)
                .stream()
                .map(t -> t.getClassEntity().getId())
                .distinct()
                .collect(Collectors.toList());

        List<ClassStatistics> classWiseStats = classIds.stream()
                .map(classId -> {
                    Long present = attendanceRepository.countPresentByClassAndDateRange(classId, startDate, endDate);
                    List<Student> students = studentRepository.findByClassEntityId(classId);
                    Long totalStudents = (long) students.size();
                    Long totalRecords = totalStudents * days;
                    Long absent = totalRecords - present;
                    Double percentage = totalRecords > 0 ? (present * 100.0) / totalRecords : 0.0;

                    return new ClassStatistics(
                            classId,
                            students.isEmpty() ? "" : students.get(0).getClassEntity().getName(),
                            totalStudents,
                            present,
                            absent,
                            percentage,
                            null
                    );
                })
                .collect(Collectors.toList());

        List<StudentStatistics> topStudents = classIds.stream()
                .flatMap(classId -> studentRepository.findByClassEntityId(classId).stream())
                .map(student -> getStudentStatistics(student.getId()))
                .sorted((s1, s2) -> Double.compare(s2.getAttendancePercentage(), s1.getAttendancePercentage()))
                .limit(10)
                .collect(Collectors.toList());

        List<OverviewStatistics.DailyAttendance> dailyTrend = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDate currentDate = date;
            long totalPresent = classIds.stream()
                    .mapToLong(classId -> {
                        List<Attendance> attendances = attendanceRepository.findByClassEntityIdAndDate(classId, currentDate);
                        return attendances.stream()
                                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT)
                                .count();
                    })
                    .sum();

            long totalStudents = classIds.stream()
                    .mapToLong(classId -> studentRepository.findByClassEntityId(classId).size())
                    .sum();

            long totalAbsent = totalStudents - totalPresent;
            double percentage = totalStudents > 0 ? (totalPresent * 100.0) / totalStudents : 0.0;

            dailyTrend.add(new OverviewStatistics.DailyAttendance(
                    currentDate.toString(),
                    totalPresent,
                    totalAbsent,
                    percentage
            ));
        }

        Long totalClasses = (long) classIds.size();
        Long totalStudentsCount = classIds.stream()
                .mapToLong(classId -> studentRepository.findByClassEntityId(classId).size())
                .sum();

        Double overallPercentage = classWiseStats.stream()
                .mapToDouble(ClassStatistics::getAttendancePercentage)
                .average()
                .orElse(0.0);

        return new OverviewStatistics(
                totalClasses,
                totalStudentsCount,
                overallPercentage,
                dailyTrend,
                classWiseStats,
                topStudents
        );
    }
}
