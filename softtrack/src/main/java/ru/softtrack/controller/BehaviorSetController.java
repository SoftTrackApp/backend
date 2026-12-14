package ru.softtrack.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.softtrack.dto.request.BehaviorSetCreateRequest;
import ru.softtrack.dto.request.BehaviorSetUpdateRequest;
import ru.softtrack.dto.response.BehaviorResponse;
import ru.softtrack.dto.response.BehaviorSetResponse;
import ru.softtrack.service.BehaviorSetService;

import java.util.List;

@RestController
@RequestMapping("/behavior-sets")
@RequiredArgsConstructor
public class BehaviorSetController {

    private final BehaviorSetService behaviorSetService;

    @GetMapping
    public ResponseEntity<List<BehaviorSetResponse>> getAllBehaviorSets() {
        List<BehaviorSetResponse> behaviorSets = behaviorSetService.getAllBehaviorSets();
        return ResponseEntity.ok(behaviorSets);
    }

    @GetMapping("/{id}/behaviors")
    public ResponseEntity<List<BehaviorResponse>> getBehaviorsBySetId(@PathVariable Integer id) {
        List<BehaviorResponse> behaviors = behaviorSetService.getBehaviorsBySetId(id);
        return ResponseEntity.ok(behaviors);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('manage_competencies')")
    public ResponseEntity<BehaviorSetResponse> create(@Valid @RequestBody BehaviorSetCreateRequest request,
                                                      Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(behaviorSetService.create(request, authentication.getName()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_competencies')")
    public ResponseEntity<BehaviorSetResponse> update(@PathVariable Integer id,
                                                      @Valid @RequestBody BehaviorSetUpdateRequest request) {
        return ResponseEntity.ok(behaviorSetService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('manage_competencies')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        behaviorSetService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
