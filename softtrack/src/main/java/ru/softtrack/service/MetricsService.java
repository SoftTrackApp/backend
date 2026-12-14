package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.softtrack.dto.response.MetricsDashboardResponse;
import ru.softtrack.entity.UserEntity;
import ru.softtrack.repository.BehaviorSetRepository;
import ru.softtrack.repository.RecordRepository;
import ru.softtrack.repository.UserRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MetricsService {

    private final RecordRepository recordRepository;
    private final BehaviorSetRepository behaviorSetRepository;
    private final CohortService cohortService;
    private final UserRepository userRepository;

    public MetricsDashboardResponse getDashboard(Instant from, Instant to) {
        Set<String> teacherIds = cohortService.getTargetTeacherUids();
        Map<String, Set<String>> studentsByCourse = cohortService.getStudentsByCourses();

        Set<String> allStudents = studentsByCourse.values().stream()
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

        long totalSessions = recordRepository.countSessions(from, to);
        long totalRecords = recordRepository.countTotalRecords(from, to);

        List<String> activeTeacherIds = recordRepository.findActiveTeacherIds(from, to, teacherIds);
        long activeTeachersCount = activeTeacherIds.size();

        List<String> markedStudentIds = recordRepository.findMarkedStudentIds(from, to, allStudents);

        // Статистика по каждому курсу
        List<MetricsDashboardResponse.CourseStats> courseStats = studentsByCourse.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    String courseCn = e.getKey();
                    Set<String> courseStudents = e.getValue();
                    long marked = markedStudentIds.stream().filter(courseStudents::contains).count();
                    double percent = courseStudents.isEmpty() ? 0.0 : marked * 100.0 / courseStudents.size();
                    return new MetricsDashboardResponse.CourseStats(
                            courseCn, marked, courseStudents.size(), percent
                    );
                })
                .toList();

        // NSM по дням
        Map<String, Long> recordsByDay = new LinkedHashMap<>();
        for (Object[] row : recordRepository.countRecordsByDay(from, to)) {
            recordsByDay.put(row[0].toString(), ((Number) row[1]).longValue());
        }
        List<MetricsDashboardResponse.NsmPoint> nsmPoints = recordsByDay.entrySet().stream()
                .map(e -> new MetricsDashboardResponse.NsmPoint(
                        e.getKey(),
                        allStudents.isEmpty() ? 0.0 : e.getValue() * 1.0 / allStudents.size()))
                .toList();

        double sessionsPerTeacher = activeTeachersCount == 0 ? 0.0 : (double) totalSessions / activeTeachersCount;
        double depth = totalSessions == 0 ? 0.0 : (double) totalRecords / totalSessions;
        double nsm = allStudents.isEmpty() ? 0.0
                : (activeTeachersCount * sessionsPerTeacher * depth) / allStudents.size();

        // Статистика по преподавателям
        Map<String, long[]> activity = recordRepository.findTeacherActivity(from, to, teacherIds).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> new long[]{((Number) row[1]).longValue(), ((Number) row[2]).longValue()}
                ));

        Map<String, Long> setsMap = behaviorSetRepository.countSetsByTeacher(from, to, teacherIds).stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Number) row[1]).longValue()
                ));

        long days = Math.max(1, ChronoUnit.DAYS.between(from, to));
        double weeks = Math.max(1.0, days / 7.0);

        List<MetricsDashboardResponse.TeacherStats> teacherStats = teacherIds.stream()
                .map(id -> {
                    long[] act = activity.getOrDefault(id, new long[]{0, 0});
                    UserEntity u = userRepository.findById(id).orElse(null);
                    return new MetricsDashboardResponse.TeacherStats(
                            id,
                            u != null ? u.getFName() : "",
                            u != null ? u.getLName() : "",
                            act[0],
                            act[0] / weeks,
                            act[1],
                            act[1] / weeks,
                            setsMap.getOrDefault(id, 0L)
                    );
                })
                .sorted(Comparator.comparing(MetricsDashboardResponse.TeacherStats::lName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();

        return new MetricsDashboardResponse(
                nsm,
                nsmPoints,
                courseStats,
                teacherIds.isEmpty() ? 0.0 : activeTeachersCount * 100.0 / teacherIds.size(),
                activeTeachersCount,
                teacherIds.size(),
                sessionsPerTeacher,
                totalSessions,
                depth,
                totalRecords,
                teacherStats
        );
    }
}