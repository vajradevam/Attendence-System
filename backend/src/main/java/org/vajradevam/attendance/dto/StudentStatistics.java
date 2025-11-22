package org.vajradevam.attendance.dto;


public class StudentStatistics {
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private Long totalDays;
    private Long presentDays;
    private Long absentDays;
    private Double attendancePercentage;

    public StudentStatistics(Long studentId, String studentName, String rollNumber, Long totalDays,
                            Long presentDays, Long absentDays, Double attendancePercentage) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.totalDays = totalDays;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
        this.attendancePercentage = attendancePercentage;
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

    public String getRollNumber() {
        return rollNumber;
    }
    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public Long getTotalDays() {
        return totalDays;
    }
    public void setTotalDays(Long totalDays) {
        this.totalDays = totalDays;
    }

    public Long getPresentDays() {
        return presentDays;
    }
    public void setPresentDays(Long presentDays) {
        this.presentDays = presentDays;
    }

    public Long getAbsentDays() {
        return absentDays;
    }
    public void setAbsentDays(Long absentDays) {
        this.absentDays = absentDays;
    }

    public Double getAttendancePercentage() {
        return attendancePercentage;
    }
    public void setAttendancePercentage(Double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}
