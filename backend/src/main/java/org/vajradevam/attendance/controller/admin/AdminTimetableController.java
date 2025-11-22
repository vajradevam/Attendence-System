package org.vajradevam.attendance.controller.admin;

import org.vajradevam.attendance.dto.TimetableRequest;
import org.vajradevam.attendance.dto.TimetableResponse;
import org.vajradevam.attendance.service.TimetableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/timetable")
@CrossOrigin(origins = "*")
public class AdminTimetableController {

    @Autowired
    private TimetableService timetableService;

    @PostMapping
    public ResponseEntity<?> createTimetableEntry(@Valid @RequestBody TimetableRequest request) {
        try {
            TimetableResponse timetable = timetableService.createTimetableEntry(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(timetable);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<TimetableResponse>> getAllTimetableEntries() {
        List<TimetableResponse> timetables = timetableService.getAllTimetableEntries();
        return ResponseEntity.ok(timetables);
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<TimetableResponse>> getTimetableByTeacher(@PathVariable Long teacherId) {
        List<TimetableResponse> timetables = timetableService.getTimetableByTeacher(teacherId);
        return ResponseEntity.ok(timetables);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTimetableById(@PathVariable Long id) {
        try {
            TimetableResponse timetable = timetableService.getTimetableById(id);
            return ResponseEntity.ok(timetable);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTimetableEntry(@PathVariable Long id, @Valid @RequestBody TimetableRequest request) {
        try {
            TimetableResponse timetable = timetableService.updateTimetableEntry(id, request);
            return ResponseEntity.ok(timetable);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTimetableEntry(@PathVariable Long id) {
        try {
            timetableService.deleteTimetableEntry(id);
            return ResponseEntity.ok("Timetable entry deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
