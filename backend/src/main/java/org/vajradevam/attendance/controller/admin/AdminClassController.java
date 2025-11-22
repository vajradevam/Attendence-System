package org.vajradevam.attendance.controller.admin;

import org.vajradevam.attendance.dto.ClassRequest;
import org.vajradevam.attendance.dto.ClassResponse;
import org.vajradevam.attendance.service.ClassService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/classes")
@CrossOrigin(origins = "*")
public class AdminClassController {

    @Autowired
    private ClassService classService;

    @PostMapping
    public ResponseEntity<?> createClass(@Valid @RequestBody ClassRequest request) {
        try {
            ClassResponse classResponse = classService.createClass(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(classResponse);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<ClassResponse>> getAllClasses() {
        List<ClassResponse> classes = classService.getAllClasses();
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClassById(@PathVariable Long id) {
        try {
            ClassResponse classResponse = classService.getClassById(id);
            return ResponseEntity.ok(classResponse);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateClass(@PathVariable Long id, @Valid @RequestBody ClassRequest request) {
        try {
            ClassResponse classResponse = classService.updateClass(id, request);
            return ResponseEntity.ok(classResponse);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteClass(@PathVariable Long id) {
        try {
            classService.deleteClass(id);
            return ResponseEntity.ok("Class deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
