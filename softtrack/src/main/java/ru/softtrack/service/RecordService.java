package ru.softtrack.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.softtrack.dto.response.RecordResponse;
import ru.softtrack.entity.Behavior;
import ru.softtrack.entity.UserEntity;
import ru.softtrack.exception.AccessDeniedException;
import ru.softtrack.exception.EntityNotFoundException;
import ru.softtrack.exception.ValidationException;
import ru.softtrack.mapper.RecordMapper;
import ru.softtrack.repository.BehaviorRepository;
import ru.softtrack.repository.RecordRepository;
import ru.softtrack.entity.Record;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class RecordService {

    private final RecordRepository recordRepository;
    private final BehaviorRepository behaviorRepository;
    private final RecordMapper recordMapper;
    private final UserService userService;

    @Transactional
    public Record createRecord(String title,
                               String currentUser,
                               String receiverId,
                               Integer behaviorId,
                               String comment,
                               String sessionId) {
        UserEntity creator = userService.findUserById(currentUser);
        UserEntity receiver = userService.findOrCreateUser(receiverId);

        if (creator.getId().equals(receiver.getId())) {
            throw new ValidationException("You cannot create a record for yourself");
        }
        Behavior behavior = behaviorRepository.findById(behaviorId)
                .orElseThrow(() -> new EntityNotFoundException(Behavior.class));
        Record record = new Record();
        record.setTitle(title);
        record.setCreator(creator);
        record.setReceiver(receiver);
        record.setBehavior(behavior);
        record.setComment(comment);
        record.setCreatedAt(Instant.now());
        String finalSessionId = sessionId;
        if (finalSessionId == null || finalSessionId.isBlank()) {
            finalSessionId = UUID.randomUUID().toString();
        }
        record.setSessionId(finalSessionId);

        return recordRepository.save(record);
    }

    public Page<RecordResponse> getRecordsByCreatorAndReceiver(UserEntity creator, UserEntity receiver, Pageable pageable) {
        Page<Record> recordsPage = recordRepository.findByCreatorAndReceiver(creator,receiver,pageable);
        return recordsPage.map(recordMapper::toResponse);
    }

    public Page<RecordResponse> getRecordsByReceiver(UserEntity receiver, Pageable pageable) {
        Page<Record> recordsPage = recordRepository.findByReceiver(receiver,pageable);
        return recordsPage.map(recordMapper::toResponse);
    }

    public void deleteRecord(Integer id, UserEntity currentUser) {
        Record record = recordRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(Record.class));;

        if (!record.getCreator().getId().equals(currentUser.getId())) {
            log.warn("Unauthorized delete attempt: user={}", currentUser.getId());
            throw new AccessDeniedException();
        }
        recordRepository.delete(record);
    }
}