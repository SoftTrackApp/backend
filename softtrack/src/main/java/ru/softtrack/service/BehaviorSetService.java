package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.softtrack.dto.request.BehaviorSetCreateRequest;
import ru.softtrack.dto.request.BehaviorSetUpdateRequest;
import ru.softtrack.dto.response.BehaviorResponse;
import ru.softtrack.dto.response.BehaviorSetResponse;
import ru.softtrack.entity.Behavior;
import ru.softtrack.entity.BehaviorSet;
import ru.softtrack.exception.EntityNotFoundException;
import ru.softtrack.mapper.BehaviorSetMapper;
import ru.softtrack.repository.BehaviorRepository;
import ru.softtrack.repository.BehaviorSetRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BehaviorSetService {

    private final BehaviorSetRepository behaviorSetRepository;
    private final BehaviorRepository behaviorRepository;
    private final BehaviorSetMapper behaviorSetMapper;

    @Transactional(readOnly = true)
    public List<BehaviorSetResponse> getAllBehaviorSets() {
        return behaviorSetRepository.findAll().stream()
                .map(set -> new BehaviorSetResponse(
                        set.getId(),
                        set.getName(),
                        set.getBehaviors().stream()
                                .map(b -> new BehaviorResponse(b.getId(), b.getName()))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    public List<BehaviorResponse> getBehaviorsBySetId(Integer setId) {
        BehaviorSet behaviorSet = behaviorSetRepository.findById(setId)
                .orElseThrow(() -> new EntityNotFoundException(BehaviorSet.class));

        return behaviorSet.getBehaviors().stream()
                .map(behavior -> new BehaviorResponse(behavior.getId(), behavior.getName()))
                .collect(Collectors.toList());
    }

    @Transactional
    public BehaviorSetResponse create(BehaviorSetCreateRequest request, String creatorId) {
        BehaviorSet set = new BehaviorSet();
        set.setName(request.name());
        set.setBehaviors(resolveBehaviors(request.behaviorIds()));
        set.setCreatorId(creatorId); 
        return behaviorSetMapper.toResponse(behaviorSetRepository.save(set));
    }

    @Transactional
    public BehaviorSetResponse update(Integer id, BehaviorSetUpdateRequest request) {
        BehaviorSet set = behaviorSetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BehaviorSet.class));
        set.setName(request.name());
        set.setBehaviors(resolveBehaviors(request.behaviorIds()));
        return behaviorSetMapper.toResponse(behaviorSetRepository.save(set));
    }

    @Transactional
    public void delete(Integer id) {
        BehaviorSet set = behaviorSetRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BehaviorSet.class));
        behaviorSetRepository.delete(set);
    }

    private List<Behavior> resolveBehaviors(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return new ArrayList<>();
        List<Behavior> found = behaviorRepository.findAllById(ids);
        if (found.size() != ids.size()) {
            throw new EntityNotFoundException(Behavior.class);
        }
        return new ArrayList<>(found);
    }
}
