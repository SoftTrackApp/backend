package ru.softtrack.dto.response;

import java.util.List;

public record MetricsDashboardResponse(
        double nsm,
        List<NsmPoint> nsmByDay,
        List<CourseStats> courseStats,
        double activeTeachersPercent,
        long activeTeachersCount,
        long totalTeachersCount,
        double sessionsPerTeacher,
        long totalSessions,
        double recordsPerSession,
        long totalRecords,
        List<TeacherStats> teacherStats
) {
    public record NsmPoint(String date, double value) {}

    public record CourseStats(
            String courseCn,
            long markedStudents,
            long totalStudents,
            double markedPercent
    ) {}

    public record TeacherStats(
            String teacherId,
            String fName,
            String lName,
            long sessions,
            double sessionsPerWeek,
            long records,
            double recordsPerWeek,
            long behaviorSets
    ) {}
}