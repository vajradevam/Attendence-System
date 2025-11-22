package org.vajradevam.attendance.dto;


public class ClassStatistics {
    private Long classId;
    private String className;
    private Long totalStudents;
    private Long presentCount;
    private Long absentCount;
    private Double attendancePercentage;
    private String date;

    public ClassStatistics(Long classId, String className, Long totalStudents, Long presentCount,
                          Long absentCount, Double attendancePercentage, String date) {
        this.classId = classId;
        this.className = className;
        this.totalStudents = totalStudents;
        this.presentCount = presentCount;
        this.absentCount = absentCount;
        this.attendancePercentage = attendancePercentage;
        this.date = date;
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

    public Long getTotalStudents() {
        return totalStudents;
    }
    public void setTotalStudents(Long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public Long getPresentCount() {
        return presentCount;
    }
    public void setPresentCount(Long presentCount) {
        this.presentCount = presentCount;
    }

    public Long getAbsentCount() {
        return absentCount;
    }
    public void setAbsentCount(Long absentCount) {
        this.absentCount = absentCount;
    }

    public Double getAttendancePercentage() {
        return attendancePercentage;
    }
    public void setAttendancePercentage(Double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }
}
