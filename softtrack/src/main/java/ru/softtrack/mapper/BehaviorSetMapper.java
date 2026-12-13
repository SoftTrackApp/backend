package ru.softtrack.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.softtrack.dto.response.BehaviorResponse;
import ru.softtrack.dto.response.BehaviorSetResponse;
import ru.softtrack.entity.BehaviorSet;

@Component
@RequiredArgsConstructor
public class BehaviorSetMapper {

    public BehaviorSetResponse toResponse(BehaviorSet set) {
        return new BehaviorSetResponse(
                set.getId(),
                set.getName(),
                set.getBehaviors().stream()
                        .map(b -> new BehaviorResponse(b.getId(), b.getName()))
                        .toList()
        );
    }
}
