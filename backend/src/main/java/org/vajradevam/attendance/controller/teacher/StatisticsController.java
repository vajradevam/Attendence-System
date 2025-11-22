package org.vajradevam.attendance.controller.teacher;

import org.vajradevam.attendance.dto.ClassStatistics;
import org.vajradevam.attendance.dto.OverviewStatistics;
import org.vajradevam.attendance.dto.StudentStatistics;
import org.vajradevam.attendance.entity.User;
import org.vajradevam.attendance.repository.UserRepository;
import org.vajradevam.attendance.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/teacher/stats")
@CrossOrigin(origins = "*")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/class/{classId}")
    public ResponseEntity<?> getClassStatistics(@PathVariable Long classId,
                                                @RequestParam(required = false) String date) {
        try {
            LocalDate localDate = date != null ? LocalDate.parse(date) : LocalDate.now();
            ClassStatistics stats = statisticsService.getClassStatistics(classId, localDate);
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getStudentStatistics(@PathVariable Long studentId) {
        try {
            StudentStatistics stats = statisticsService.getStudentStatistics(studentId);
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/overview")
    public ResponseEntity<?> getOverviewStatistics(Authentication authentication,
                                                   @RequestParam(required = false) Integer days) {
        try {
            User teacher = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            OverviewStatistics stats = statisticsService.getOverviewStatistics(teacher.getId(), days);
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
