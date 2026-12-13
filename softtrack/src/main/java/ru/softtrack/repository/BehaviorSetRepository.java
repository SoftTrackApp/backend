package ru.softtrack.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.softtrack.entity.BehaviorSet;

import java.time.Instant;

@Repository
public interface BehaviorSetRepository extends JpaRepository<BehaviorSet, Integer> {
}
