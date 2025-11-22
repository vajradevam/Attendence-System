package org.vajradevam.attendance.dto;


import java.util.List;
import java.util.Map;

public class OverviewStatistics {
    private Long totalClasses;
    private Long totalStudents;
    private Double overallAttendancePercentage;
    private List<DailyAttendance> dailyTrend;
    private List<ClassStatistics> classWiseStats;
    private List<StudentStatistics> topStudents;

    public OverviewStatistics(Long totalClasses, Long totalStudents, Double overallAttendancePercentage,
                             List<DailyAttendance> dailyTrend, List<ClassStatistics> classWiseStats,
                             List<StudentStatistics> topStudents) {
        this.totalClasses = totalClasses;
        this.totalStudents = totalStudents;
        this.overallAttendancePercentage = overallAttendancePercentage;
        this.dailyTrend = dailyTrend;
        this.classWiseStats = classWiseStats;
        this.topStudents = topStudents;
    }

    public static class DailyAttendance {
        private String date;
        private Long present;
        private Long absent;
        private Double percentage;

        public DailyAttendance(String date, Long present, Long absent, Double percentage) {
            this.date = date;
            this.present = present;
            this.absent = absent;
            this.percentage = percentage;
        }

        public String getDate() {
            return date;
        }
        public void setDate(String date) {
            this.date = date;
        }

        public Long getPresent() {
            return present;
        }
        public void setPresent(Long present) {
            this.present = present;
        }

        public Long getAbsent() {
            return absent;
        }
        public void setAbsent(Long absent) {
            this.absent = absent;
        }

        public Double getPercentage() {
            return percentage;
        }
        public void setPercentage(Double percentage) {
            this.percentage = percentage;
        }
    }


    public Long getTotalClasses() {
        return totalClasses;
    }
    public void setTotalClasses(Long totalClasses) {
        this.totalClasses = totalClasses;
    }

    public Long getTotalStudents() {
        return totalStudents;
    }
    public void setTotalStudents(Long totalStudents) {
        this.totalStudents = totalStudents;
    }

    public Double getOverallAttendancePercentage() {
        return overallAttendancePercentage;
    }
    public void setOverallAttendancePercentage(Double overallAttendancePercentage) {
        this.overallAttendancePercentage = overallAttendancePercentage;
    }

    public List<DailyAttendance> getDailyTrend() {
        return dailyTrend;
    }
    public void setDailyTrend(List<DailyAttendance> dailyTrend) {
        this.dailyTrend = dailyTrend;
    }

    public List<ClassStatistics> getClassWiseStats() {
        return classWiseStats;
    }
    public void setClassWiseStats(List<ClassStatistics> classWiseStats) {
        this.classWiseStats = classWiseStats;
    }

    public List<StudentStatistics> getTopStudents() {
        return topStudents;
    }
    public void setTopStudents(List<StudentStatistics> topStudents) {
        this.topStudents = topStudents;
    }
}
