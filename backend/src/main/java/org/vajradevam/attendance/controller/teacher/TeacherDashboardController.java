package org.vajradevam.attendance.controller.teacher;

import org.vajradevam.attendance.dto.ClassResponse;
import org.vajradevam.attendance.dto.StudentResponse;
import org.vajradevam.attendance.dto.TimetableResponse;
import org.vajradevam.attendance.entity.ClassEntity;
import org.vajradevam.attendance.entity.User;
import org.vajradevam.attendance.repository.ClassRepository;
import org.vajradevam.attendance.repository.StudentRepository;
import org.vajradevam.attendance.repository.TimetableRepository;
import org.vajradevam.attendance.repository.UserRepository;
import org.vajradevam.attendance.service.TimetableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/teacher")
@CrossOrigin(origins = "*")
public class TeacherDashboardController {

    @Autowired
    private TimetableService timetableService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TimetableRepository timetableRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/timetable")
    public ResponseEntity<?> getMyTimetable(Authentication authentication) {
        try {
            User teacher = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            List<TimetableResponse> timetable = timetableService.getTimetableByTeacher(teacher.getId());
            return ResponseEntity.ok(timetable);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/timetable/today")
    public ResponseEntity<?> getTodayTimetable(Authentication authentication) {
        try {
            User teacher = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            String dayOfWeek = LocalDate.now().getDayOfWeek()
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH).toUpperCase();

            List<TimetableResponse> todayClasses = timetableRepository
                    .findByTeacherIdAndDayOfWeek(teacher.getId(), dayOfWeek)
                    .stream()
                    .map(TimetableResponse::fromTimetable)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(todayClasses);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/classes")
    public ResponseEntity<?> getMyClasses(Authentication authentication) {
        try {
            User teacher = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            List<Long> classIds = timetableRepository.findByTeacherId(teacher.getId())
                    .stream()
                    .map(t -> t.getClassEntity().getId())
                    .distinct()
                    .collect(Collectors.toList());

            List<ClassResponse> classes = classIds.stream()
                    .map(id -> classRepository.findById(id))
                    .filter(opt -> opt.isPresent())
                    .map(opt -> ClassResponse.fromClass(opt.get()))
                    .collect(Collectors.toList());

            return ResponseEntity.ok(classes);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/classes/{classId}/students")
    public ResponseEntity<?> getStudentsByClass(@PathVariable Long classId, Authentication authentication) {
        try {
            User teacher = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            boolean hasAccess = timetableRepository.findByTeacherId(teacher.getId())
                    .stream()
                    .anyMatch(t -> t.getClassEntity().getId().equals(classId));

            if (!hasAccess) {
                return ResponseEntity.status(403).body("You don't have access to this class");
            }

            List<StudentResponse> students = studentRepository.findByClassEntityId(classId)
                    .stream()
                    .map(StudentResponse::fromStudent)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(students);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
