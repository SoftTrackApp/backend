package ru.softtrack.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.softtrack.dto.response.BehaviorSetResponse;
import ru.softtrack.dto.response.SoftskillResponse;
import ru.softtrack.service.BehaviorService;
import ru.softtrack.service.BehaviorSetService;

import java.util.List;

@RestController
@RequestMapping("/behaviors")
@RequiredArgsConstructor
public class BehaviorController {

    private final BehaviorService behaviorService;

    @GetMapping("/{id}/softskills")
    @PreAuthorize("hasAuthority('manage_competencies')")
    public List<SoftskillResponse> getSoftskills(@PathVariable Integer id) {
        return behaviorService.getSoftskills(id);
    }

    @PutMapping("/{id}/softskills")
    @PreAuthorize("hasAuthority('manage_competencies')")
    public ResponseEntity<Void> replaceSoftskills(@PathVariable Integer id,
                                                  @RequestBody List<Integer> softskillIds) {
        behaviorService.replaceSoftskills(id, softskillIds);
        return ResponseEntity.noContent().build();
    }

}
