package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.softtrack.dto.response.SoftskillResponse;
import ru.softtrack.entity.Behavior;
import ru.softtrack.entity.Softskill;
import ru.softtrack.exception.EntityNotFoundException;
import ru.softtrack.repository.BehaviorRepository;
import ru.softtrack.repository.SoftskillRepository;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BehaviorService {

    private final BehaviorRepository behaviorRepository;
    private final SoftskillRepository softskillRepository;

    @Transactional(readOnly = true)
    public List<SoftskillResponse> getSoftskills(Integer behaviorId) {
        Behavior behavior = behaviorRepository.findById(behaviorId)
                .orElseThrow(() -> new EntityNotFoundException(Behavior.class));

        return behavior.getSoftskills().stream()
                .map(s -> new SoftskillResponse(s.getId(), s.getName()))
                .toList();
    }

    @Transactional
    public void replaceSoftskills(Integer behaviorId, List<Integer> softskillIds) {
        Behavior behavior = behaviorRepository.findById(behaviorId)
                .orElseThrow(() -> new EntityNotFoundException(Behavior.class));

        Set<Integer> targetIds = softskillIds == null
                ? Set.of()
                : new LinkedHashSet<>(softskillIds);

        List<Softskill> target = softskillRepository.findAllById(targetIds);
        if (target.size() != targetIds.size()) {
            throw new EntityNotFoundException(Softskill.class);
        }

        List<Softskill> current = softskillRepository.findByBehaviorId(behaviorId);
        for (Softskill s : current) {
            if (!targetIds.contains(s.getId())) {
                s.getBehaviors().removeIf(b -> b.getId().equals(behaviorId));
            }
        }

        for (Softskill s : target) {
            boolean already = s.getBehaviors().stream()
                    .anyMatch(b -> b.getId().equals(behaviorId));
            if (!already) {
                s.getBehaviors().add(behavior);
            }
        }
    }
}
