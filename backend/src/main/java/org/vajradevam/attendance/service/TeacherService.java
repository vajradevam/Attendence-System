package org.vajradevam.attendance.service;

import org.vajradevam.attendance.dto.TeacherRequest;
import org.vajradevam.attendance.dto.UserResponse;
import org.vajradevam.attendance.entity.User;
import org.vajradevam.attendance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeacherService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse createTeacher(TeacherRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User teacher = new User();
        teacher.setUsername(request.getUsername());
        teacher.setPassword(passwordEncoder.encode(request.getPassword()));
        teacher.setFullName(request.getFullName());
        teacher.setEmail(request.getEmail());
        teacher.setRole(User.Role.TEACHER);

        User savedTeacher = userRepository.save(teacher);
        return UserResponse.fromUser(savedTeacher);
    }

    public List<UserResponse> getAllTeachers() {
        return userRepository.findByRole(User.Role.TEACHER)
                .stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
    }

    public UserResponse getTeacherById(Long id) {
        User teacher = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (teacher.getRole() != User.Role.TEACHER) {
            throw new RuntimeException("User is not a teacher");
        }

        return UserResponse.fromUser(teacher);
    }

    @Transactional
    public UserResponse updateTeacher(Long id, TeacherRequest request) {
        User teacher = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (teacher.getRole() != User.Role.TEACHER) {
            throw new RuntimeException("User is not a teacher");
        }

        if (!teacher.getUsername().equals(request.getUsername()) &&
                userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (request.getEmail() != null &&
                !request.getEmail().equals(teacher.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        teacher.setUsername(request.getUsername());
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            teacher.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        teacher.setFullName(request.getFullName());
        teacher.setEmail(request.getEmail());

        User updatedTeacher = userRepository.save(teacher);
        return UserResponse.fromUser(updatedTeacher);
    }

    @Transactional
    public void deleteTeacher(Long id) {
        User teacher = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        if (teacher.getRole() != User.Role.TEACHER) {
            throw new RuntimeException("User is not a teacher");
        }

        userRepository.delete(teacher);
    }
}
