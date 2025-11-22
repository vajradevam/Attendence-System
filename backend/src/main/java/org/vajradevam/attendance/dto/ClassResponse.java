package org.vajradevam.attendance.dto;

import org.vajradevam.attendance.entity.ClassEntity;

import java.util.List;
import java.util.stream.Collectors;

public class ClassResponse {
    private Long id;
    private String name;
    private String semester;
    private String section;
    private Integer studentCount;
    private List<StudentResponse> students;

    public ClassResponse(Long id, String name, String semester, String section, Integer studentCount, List<StudentResponse> students) {
        this.id = id;
        this.name = name;
        this.semester = semester;
        this.section = section;
        this.studentCount = studentCount;
        this.students = students;
    }

    public static ClassResponse fromClass(ClassEntity classEntity) {
        return new ClassResponse(
                classEntity.getId(),
                classEntity.getName(),
                classEntity.getSemester(),
                classEntity.getSection(),
                classEntity.getStudents() != null ? classEntity.getStudents().size() : 0,
                null
        );
    }

    public static ClassResponse fromClassWithStudents(ClassEntity classEntity) {
        List<StudentResponse> students = classEntity.getStudents() != null ?
                classEntity.getStudents().stream()
                        .map(StudentResponse::fromStudent)
                        .collect(Collectors.toList()) : null;

        return new ClassResponse(
                classEntity.getId(),
                classEntity.getName(),
                classEntity.getSemester(),
                classEntity.getSection(),
                classEntity.getStudents() != null ? classEntity.getStudents().size() : 0,
                students
        );
    }


    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getSemester() {
        return semester;
    }
    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getSection() {
        return section;
    }
    public void setSection(String section) {
        this.section = section;
    }

    public Integer getStudentCount() {
        return studentCount;
    }
    public void setStudentCount(Integer studentCount) {
        this.studentCount = studentCount;
    }

    public List<StudentResponse> getStudents() {
        return students;
    }
    public void setStudents(List<StudentResponse> students) {
        this.students = students;
    }
}
