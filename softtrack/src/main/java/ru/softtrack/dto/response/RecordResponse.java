package ru.softtrack.dto.response;

import java.time.Instant;

public record RecordResponse (
        Integer id,
        String title,
        String creatorId,
        Integer behaviorId,
        String comment,
        Instant createdAt
){}