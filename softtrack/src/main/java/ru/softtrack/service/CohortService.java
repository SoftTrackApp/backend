package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.softtrack.dto.response.UserShortResponse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;

@Service
@RequiredArgsConstructor
public class CohortService {

    private final GroupService groupService;

    @Value("${ldap.group.teachers-cn:Teachers}")
    private String teachersGroupCn;
    @Value("${ldap.metrics.target-courses:k1,k2}")
    private String[] targetCourses;

    public Set<String> getTargetTeacherUids() {
        List<UserShortResponse> teachers = groupService.getIntersection(List.of(teachersGroupCn));
        return teachers.stream()
                .map(UserShortResponse::id)
                .collect(Collectors.toSet());
    }

    public Map<String, Set<String>> getStudentsByCourses() {
        Map<String, Set<String>> result = new HashMap<>();
        for (String course : targetCourses) {
            String cn = course.trim();
            if (cn.isEmpty()) continue;
            List<UserShortResponse> students = groupService.getIntersection(List.of(cn));
            result.put(cn, students.stream().map(UserShortResponse::id).collect(Collectors.toSet()));
        }
        return result;
    }
}