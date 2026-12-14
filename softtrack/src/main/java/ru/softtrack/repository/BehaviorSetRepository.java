package ru.softtrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.softtrack.entity.BehaviorSet;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Repository
public interface BehaviorSetRepository extends JpaRepository<BehaviorSet, Integer> {

    @Query("SELECT b.creatorId, COUNT(b) FROM BehaviorSet b " +
            "WHERE b.createdAt BETWEEN :from AND :to AND b.creatorId IN :teacherIds " +
            "GROUP BY b.creatorId")
    List<Object[]> countSetsByTeacher(@Param("from") Instant from, @Param("to") Instant to,
                                      @Param("teacherIds") Set<String> teacherIds);
}
