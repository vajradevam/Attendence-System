package org.vajradevam.attendance.controller.teacher;

import org.vajradevam.attendance.dto.AttendanceRequest;
import org.vajradevam.attendance.dto.AttendanceResponse;
import org.vajradevam.attendance.dto.BulkAttendanceRequest;
import org.vajradevam.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/attendance")
@CrossOrigin(origins = "*")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<?> markAttendance(@Valid @RequestBody AttendanceRequest request,
                                            Authentication authentication) {
        try {
            AttendanceResponse attendance = attendanceService.markAttendance(request, authentication.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(attendance);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/bulk")
    public ResponseEntity<?> markBulkAttendance(@Valid @RequestBody BulkAttendanceRequest request,
                                                Authentication authentication) {
        try {
            List<AttendanceResponse> attendances = attendanceService.markBulkAttendance(request, authentication.getName());
            return ResponseEntity.ok(attendances);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/mark-all-present")
    public ResponseEntity<?> markAllPresent(@RequestBody Map<String, Object> request,
                                           Authentication authentication) {
        try {
            Long classId = Long.valueOf(request.get("classId").toString());
            String date = request.get("date") != null ? request.get("date").toString() : LocalDate.now().toString();

            List<AttendanceResponse> attendances = attendanceService.markAllPresent(classId, date, authentication.getName());
            return ResponseEntity.ok(attendances);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<?> getAttendanceByClass(@PathVariable Long classId,
                                                   @RequestParam(required = false) String date) {
        try {
            List<AttendanceResponse> attendances = attendanceService.getAttendanceByClass(classId, date);
            return ResponseEntity.ok(attendances);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAttendance(@PathVariable Long id,
                                              @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            AttendanceResponse attendance = attendanceService.updateAttendance(id, status);
            return ResponseEntity.ok(attendance);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
