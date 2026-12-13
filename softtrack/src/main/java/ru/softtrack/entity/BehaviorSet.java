package ru.softtrack.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "behavior_sets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BehaviorSet extends BaseDictionary{

    @ManyToMany
    @JoinTable(
            name = "behavior_to_set",
            joinColumns = @JoinColumn(name = "set_id"),
            inverseJoinColumns = @JoinColumn(name = "behavior_id")
    )
    List<Behavior> behaviors = new ArrayList<>();

    @Column(name = "creator_id")
    private String creatorId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
