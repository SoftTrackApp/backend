package ru.softtrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.softtrack.entity.Softskill;

import java.util.List;

@Repository
public interface SoftskillRepository extends JpaRepository<Softskill, Integer> {

    @Query("SELECT s FROM Softskill s JOIN s.behaviors b WHERE b.id = :behaviorId")
    List<Softskill> findByBehaviorId(@Param("behaviorId") Integer behaviorId);
}
