package org.vajradevam.attendance.service;

import org.vajradevam.attendance.dto.StudentRequest;
import org.vajradevam.attendance.dto.StudentResponse;
import org.vajradevam.attendance.entity.ClassEntity;
import org.vajradevam.attendance.entity.Student;
import org.vajradevam.attendance.repository.ClassRepository;
import org.vajradevam.attendance.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRepository classRepository;

    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new RuntimeException("Roll number already exists");
        }

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        Student student = new Student();
        student.setName(request.getName());
        student.setRollNumber(request.getRollNumber());
        student.setClassEntity(classEntity);
        student.setEmail(request.getEmail());

        Student savedStudent = studentRepository.save(student);
        return StudentResponse.fromStudent(savedStudent);
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll()
                .stream()
                .map(StudentResponse::fromStudent)
                .collect(Collectors.toList());
    }

    public List<StudentResponse> getStudentsByClass(Long classId) {
        return studentRepository.findByClassEntityId(classId)
                .stream()
                .map(StudentResponse::fromStudent)
                .collect(Collectors.toList());
    }

    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return StudentResponse.fromStudent(student);
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (!student.getRollNumber().equals(request.getRollNumber()) &&
                studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new RuntimeException("Roll number already exists");
        }

        ClassEntity classEntity = classRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Class not found"));

        student.setName(request.getName());
        student.setRollNumber(request.getRollNumber());
        student.setClassEntity(classEntity);
        student.setEmail(request.getEmail());

        Student updatedStudent = studentRepository.save(student);
        return StudentResponse.fromStudent(updatedStudent);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        studentRepository.delete(student);
    }
}
