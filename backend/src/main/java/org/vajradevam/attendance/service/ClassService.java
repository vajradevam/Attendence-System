package org.vajradevam.attendance.service;

import org.vajradevam.attendance.dto.ClassRequest;
import org.vajradevam.attendance.dto.ClassResponse;
import org.vajradevam.attendance.entity.ClassEntity;
import org.vajradevam.attendance.repository.ClassRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClassService {

    @Autowired
    private ClassRepository classRepository;

    @Transactional
    public ClassResponse createClass(ClassRequest request) {
        ClassEntity classEntity = new ClassEntity();
        classEntity.setName(request.getName());
        classEntity.setSemester(request.getSemester());
        classEntity.setSection(request.getSection());

        ClassEntity savedClass = classRepository.save(classEntity);
        return ClassResponse.fromClass(savedClass);
    }

    public List<ClassResponse> getAllClasses() {
        return classRepository.findAll()
                .stream()
                .map(ClassResponse::fromClass)
                .collect(Collectors.toList());
    }

    public ClassResponse getClassById(Long id) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        return ClassResponse.fromClassWithStudents(classEntity);
    }

    @Transactional
    public ClassResponse updateClass(Long id, ClassRequest request) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));

        classEntity.setName(request.getName());
        classEntity.setSemester(request.getSemester());
        classEntity.setSection(request.getSection());

        ClassEntity updatedClass = classRepository.save(classEntity);
        return ClassResponse.fromClass(updatedClass);
    }

    @Transactional
    public void deleteClass(Long id) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Class not found"));
        classRepository.delete(classEntity);
    }
}
