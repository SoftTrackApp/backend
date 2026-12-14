package ru.softtrack.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.softtrack.dto.response.BehaviorStatResponse;
import ru.softtrack.dto.response.SoftskillStatResponse;
import ru.softtrack.entity.Record;
import ru.softtrack.entity.UserEntity;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Repository
public interface RecordRepository extends JpaRepository<Record, Integer> {

    Page<Record> findByCreatorAndReceiver(UserEntity creator, UserEntity receiver, Pageable pageable);
    Page<Record> findByReceiver(UserEntity receiver, Pageable pageable);

    @Query("SELECT s.id, s.name, COUNT(r) FROM Record r " +
            "JOIN r.behavior b " +
            "JOIN b.softskills s " +
            "WHERE r.receiver.id = :userId " +
            "GROUP BY s.id, s.name ORDER BY COUNT(r) DESC")
    List<SoftskillStatResponse> countBySoftSkillForUser(@Param("userId") String userId);

    @Query("SELECT b.id, b.name, COUNT(r) FROM Record r " +
            "JOIN r.behavior b " +
            "JOIN b.softskills s " +
            "WHERE r.receiver.id = :userId " +
            "AND s.id = :softskillId " +
            "GROUP BY b.id, b.name ORDER BY COUNT(r) DESC")
    List<BehaviorStatResponse> countByBehaviorForSoftskill(
            @Param("userId") String userId,
            @Param("softskillId") Integer softskillId
    );

    // 1. NSM по дням: количество записей за день
    @Query("SELECT CAST(r.createdAt AS date), COUNT(r) " +
            "FROM Record r WHERE r.createdAt BETWEEN :from AND :to " +
            "GROUP BY CAST(r.createdAt AS date) ORDER BY CAST(r.createdAt AS date)")
    List<Object[]> countRecordsByDay(@Param("from") Instant from, @Param("to") Instant to);

    // 2. Всего сессий
    @Query("SELECT COUNT(DISTINCT r.sessionId) FROM Record r WHERE r.createdAt BETWEEN :from AND :to")
    long countSessions(@Param("from") Instant from, @Param("to") Instant to);

    // 3. Всего записей
    @Query("SELECT COUNT(r) FROM Record r WHERE r.createdAt BETWEEN :from AND :to")
    long countTotalRecords(@Param("from") Instant from, @Param("to") Instant to);

    // 4. Активные преподаватели (id) за период
    @Query("SELECT DISTINCT r.creator.id FROM Record r " +
            "WHERE r.createdAt BETWEEN :from AND :to AND r.creator.id IN :teacherIds")
    List<String> findActiveTeacherIds(@Param("from") Instant from, @Param("to") Instant to,
                                      @Param("teacherIds") Set<String> teacherIds);

    // 5. Отмеченные студенты (id) за период
    @Query("SELECT DISTINCT r.receiver.id FROM Record r " +
            "WHERE r.createdAt BETWEEN :from AND :to AND r.receiver.id IN :studentIds")
    List<String> findMarkedStudentIds(@Param("from") Instant from, @Param("to") Instant to,
                                      @Param("studentIds") Set<String> studentIds);

    // 6. Активность по каждому преподавателю (сессии, отметки)
    @Query("SELECT r.creator.id, COUNT(DISTINCT r.sessionId), COUNT(r) " +
            "FROM Record r WHERE r.createdAt BETWEEN :from AND :to " +
            "AND r.creator.id IN :teacherIds GROUP BY r.creator.id")
    List<Object[]> findTeacherActivity(@Param("from") Instant from, @Param("to") Instant to,
                                       @Param("teacherIds") Set<String> teacherIds);
}
