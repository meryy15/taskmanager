package com.example.taskmanager.controller;

import com.example.taskmanager.model.dto.ProjectDto;
import com.example.taskmanager.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @PostMapping
    public ResponseEntity<ProjectDto> createProject(@RequestBody ProjectDto projectDto) {
        ProjectDto createdProject = projectService.createProject(projectDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }


    @GetMapping("/{id}")
    public ResponseEntity<ProjectDto> getProjectById(@PathVariable Long id) {
        ProjectDto projectDto = projectService.getProjectById(id);
        return ResponseEntity.ok(projectDto);
    }


    @GetMapping
    public ResponseEntity<List<ProjectDto>> getAllProjects() {
        List<ProjectDto> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }


    @PutMapping("/{id}")
    public ResponseEntity<ProjectDto> updateProject(@PathVariable Long id, @RequestBody ProjectDto projectDto) {
        ProjectDto updatedProject = projectService.updateProject(id, projectDto);
        return ResponseEntity.ok(updatedProject);
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/{projectId}/assign-manager/{projectManagerId}")
    public ResponseEntity<ProjectDto> assignProjectManager(
            @PathVariable Long projectId,
            @PathVariable Long projectManagerId) {
        projectService.assignProjectManager(projectId, projectManagerId);
        ProjectDto updatedProject = projectService.getProjectById(projectId);
        return ResponseEntity.ok(updatedProject);
    }

    @GetMapping("/projectManagerId/{projectManagerId}")
    public List<ProjectDto> findByProjectManagerId(@PathVariable Long projectManagerId) {
        return projectService.findByProjectManagerId(projectManagerId);
    }
}
