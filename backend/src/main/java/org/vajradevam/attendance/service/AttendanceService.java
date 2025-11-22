package org.vajradevam.attendance.service;

import org.vajradevam.attendance.dto.AttendanceRequest;
import org.vajradevam.attendance.dto.AttendanceResponse;
import org.vajradevam.attendance.dto.BulkAttendanceRequest;
import org.vajradevam.attendance.entity.Attendance;
import org.vajradevam.attendance.entity.ClassEntity;
import org.vajradevam.attendance.entity.Student;
import org.vajradevam.attendance.entity.User;
import org.vajradevam.attendance.repository.AttendanceRepository;
import org.vajradevam.attendance.repository.ClassRepository;
import org.vajradevam.attendance.repository.StudentRepository;
import org.vajradevam.attendance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public AttendanceResponse markAttendance(AttendanceRequest request, String teacherUsername) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        User teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        LocalDate date = LocalDate.parse(request.getDate());

        Optional<Attendance> existingAttendance = attendanceRepository
                .findByStudentIdAndDateAndClassEntityId(student.getId(), date, classEntity.getId());

        Attendance attendance;
        if (existingAttendance.isPresent()) {
            attendance = existingAttendance.get();
            attendance.setStatus(Attendance.AttendanceStatus.valueOf(request.getStatus()));
        } else {
            attendance = new Attendance();
            attendance.setStudent(student);
            attendance.setClassEntity(classEntity);
            attendance.setTeacher(teacher);
            attendance.setDate(date);
            attendance.setStatus(Attendance.AttendanceStatus.valueOf(request.getStatus()));
        }

        Attendance savedAttendance = attendanceRepository.save(attendance);
        return AttendanceResponse.fromAttendance(savedAttendance);
    }

    @Transactional
    public List<AttendanceResponse> markBulkAttendance(BulkAttendanceRequest request, String teacherUsername) {
        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        User teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        LocalDate date = LocalDate.parse(request.getDate());

        List<Attendance> attendances = new ArrayList<>();

        for (BulkAttendanceRequest.StudentAttendance studentAtt : request.getAttendances()) {
            Student student = studentRepository.findById(studentAtt.getStudentId())
                    .orElseThrow(() -> new RuntimeException("Student not found: " + studentAtt.getStudentId()));

            Optional<Attendance> existingAttendance = attendanceRepository
                    .findByStudentIdAndDateAndClassEntityId(student.getId(), date, classEntity.getId());

            Attendance attendance;
            if (existingAttendance.isPresent()) {
                attendance = existingAttendance.get();
                attendance.setStatus(Attendance.AttendanceStatus.valueOf(studentAtt.getStatus()));
            } else {
                attendance = new Attendance();
                attendance.setStudent(student);
                attendance.setClassEntity(classEntity);
                attendance.setTeacher(teacher);
                attendance.setDate(date);
                attendance.setStatus(Attendance.AttendanceStatus.valueOf(studentAtt.getStatus()));
            }

            attendances.add(attendance);
        }

        List<Attendance> savedAttendances = attendanceRepository.saveAll(attendances);
        return savedAttendances.stream()
                .map(AttendanceResponse::fromAttendance)
                .collect(Collectors.toList());
    }

    public List<AttendanceResponse> getAttendanceByClass(Long classId, String date) {
        LocalDate localDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        return attendanceRepository.findByClassEntityIdAndDate(classId, localDate)
                .stream()
                .map(AttendanceResponse::fromAttendance)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<AttendanceResponse> markAllPresent(Long classId, String date, String teacherUsername) {
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        User teacher = userRepository.findByUsername(teacherUsername)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        LocalDate localDate = LocalDate.parse(date);

        List<Student> students = studentRepository.findByClassEntityId(classId);
        List<Attendance> attendances = new ArrayList<>();

        for (Student student : students) {
            Optional<Attendance> existingAttendance = attendanceRepository
                    .findByStudentIdAndDateAndClassEntityId(student.getId(), localDate, classEntity.getId());

            Attendance attendance;
            if (existingAttendance.isPresent()) {
                attendance = existingAttendance.get();
                attendance.setStatus(Attendance.AttendanceStatus.PRESENT);
            } else {
                attendance = new Attendance();
                attendance.setStudent(student);
                attendance.setClassEntity(classEntity);
                attendance.setTeacher(teacher);
                attendance.setDate(localDate);
                attendance.setStatus(Attendance.AttendanceStatus.PRESENT);
            }

            attendances.add(attendance);
        }

        List<Attendance> savedAttendances = attendanceRepository.saveAll(attendances);
        return savedAttendances.stream()
                .map(AttendanceResponse::fromAttendance)
                .collect(Collectors.toList());
    }

    @Transactional
    public AttendanceResponse updateAttendance(Long id, String status) {
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance record not found"));

        attendance.setStatus(Attendance.AttendanceStatus.valueOf(status));
        Attendance updatedAttendance = attendanceRepository.save(attendance);
        return AttendanceResponse.fromAttendance(updatedAttendance);
    }
}
