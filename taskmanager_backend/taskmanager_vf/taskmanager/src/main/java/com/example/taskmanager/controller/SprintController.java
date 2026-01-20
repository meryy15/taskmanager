package com.example.taskmanager.controller;

import com.example.taskmanager.model.dto.SprintDto;
import com.example.taskmanager.service.SprintService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sprints")
public class SprintController {

    @Autowired
    private SprintService sprintService;

    @PostMapping
    public SprintDto createSprint(@RequestBody SprintDto sprintDto) {
        return sprintService.createSprint(sprintDto);
    }

    @PutMapping("/{id}")
    public SprintDto updateSprint(@PathVariable Long id, @RequestBody SprintDto sprintDto) {
        return sprintService.updateSprint(id, sprintDto);
    }

    @DeleteMapping("/{id}")
    public void deleteSprint(@PathVariable Long id) {
        sprintService.deleteSprint(id);
    }

    @GetMapping("/{id}")
    public SprintDto getSprintById(@PathVariable Long id) {
        return sprintService.getSprintById(id);
    }

    @GetMapping
    public List<SprintDto> getAllSprints() {
        return sprintService.getAllSprints();
    }

    @GetMapping("/project/{projectId}")
    public List<SprintDto> getSprintsByProject(@PathVariable Long projectId) {
        return sprintService.getSprintsByProject(projectId);
    }

    @GetMapping("/projectId/{projectId}")
    public List<SprintDto> getSprintsByProjectId(@PathVariable Long projectId) {
        return sprintService.getSprintsByProjectId(projectId);
    }
}
