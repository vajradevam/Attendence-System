package org.vajradevam.attendance.dto;

import org.vajradevam.attendance.entity.Attendance;

public class AttendanceResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentRollNumber;
    private Long classId;
    private String className;
    private String date;
    private String status;
    private String markedAt;

    public AttendanceResponse(Long id, Long studentId, String studentName, String studentRollNumber,
                             Long classId, String className, String date, String status, String markedAt) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.studentRollNumber = studentRollNumber;
        this.classId = classId;
        this.className = className;
        this.date = date;
        this.status = status;
        this.markedAt = markedAt;
    }

    public static AttendanceResponse fromAttendance(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getStudent().getId(),
                attendance.getStudent().getName(),
                attendance.getStudent().getRollNumber(),
                attendance.getClassEntity().getId(),
                attendance.getClassEntity().getName(),
                attendance.getDate().toString(),
                attendance.getStatus().name(),
                attendance.getMarkedAt().toString()
        );
    }


    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }
    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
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

    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public String getMarkedAt() {
        return markedAt;
    }
    public void setMarkedAt(String markedAt) {
        this.markedAt = markedAt;
    }
}
