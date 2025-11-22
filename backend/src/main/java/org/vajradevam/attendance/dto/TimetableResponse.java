package org.vajradevam.attendance.dto;

import org.vajradevam.attendance.entity.Timetable;

public class TimetableResponse {
    private Long id;
    private Long teacherId;
    private String teacherName;
    private Long classId;
    private String className;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private String subject;

    public TimetableResponse(Long id, Long teacherId, String teacherName, Long classId, String className,
                            String dayOfWeek, String startTime, String endTime, String subject) {
        this.id = id;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.classId = classId;
        this.className = className;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.subject = subject;
    }

    public static TimetableResponse fromTimetable(Timetable timetable) {
        return new TimetableResponse(
                timetable.getId(),
                timetable.getTeacher().getId(),
                timetable.getTeacher().getFullName(),
                timetable.getClassEntity().getId(),
                timetable.getClassEntity().getName(),
                timetable.getDayOfWeek(),
                timetable.getStartTime().toString(),
                timetable.getEndTime().toString(),
                timetable.getSubject()
        );
    }


    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public Long getTeacherId() {
        return teacherId;
    }
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }
    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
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

    public String getDayOfWeek() {
        return dayOfWeek;
    }
    public void setDayOfWeek(String dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public String getStartTime() {
        return startTime;
    }
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getSubject() {
        return subject;
    }
    public void setSubject(String subject) {
        this.subject = subject;
    }
}
