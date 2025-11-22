package org.vajradevam.attendance.dto;

import org.vajradevam.attendance.entity.Student;

public class StudentResponse {
    private Long id;
    private String name;
    private String rollNumber;
    private Long classId;
    private String className;
    private String email;

    public StudentResponse(Long id, String name, String rollNumber, Long classId, String className, String email) {
        this.id = id;
        this.name = name;
        this.rollNumber = rollNumber;
        this.classId = classId;
        this.className = className;
        this.email = email;
    }

    public static StudentResponse fromStudent(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getRollNumber(),
                student.getClassEntity().getId(),
                student.getClassEntity().getName(),
                student.getEmail()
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

    public String getRollNumber() {
        return rollNumber;
    }
    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public Long getClassId() {
        return classId;
    }
    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }
    public void setClassName(String className) {
        this.className = className;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
}
