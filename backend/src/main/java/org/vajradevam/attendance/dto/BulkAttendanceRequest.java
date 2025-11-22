package org.vajradevam.attendance.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class BulkAttendanceRequest {

    @NotNull(message = "Class ID is required")
    private Long classId;

    @NotNull(message = "Date is required")
    private String date;

    @NotEmpty(message = "Attendance records are required")
    private List<StudentAttendance> attendances;

    public static class StudentAttendance {
        @NotNull(message = "Student ID is required")
        private Long studentId;

        @NotNull(message = "Status is required")
        private String status;

        public Long getStudentId() {
            return studentId;
        }
        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getStatus() {
            return status;
        }
        public void setStatus(String status) {
            this.status = status;
        }
    }


    public Long getClassId() {
        return classId;
    }
    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }

    public List<StudentAttendance> getAttendances() {
        return attendances;
    }
    public void setAttendances(List<StudentAttendance> attendances) {
        this.attendances = attendances;
    }
}
