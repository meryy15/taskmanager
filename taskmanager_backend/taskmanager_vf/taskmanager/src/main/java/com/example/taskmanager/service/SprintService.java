package com.example.taskmanager.service;

import com.example.taskmanager.dao.ProjectDao;
import com.example.taskmanager.dao.SprintDao;
import com.example.taskmanager.exceptions.SprintNotFoundException;
import com.example.taskmanager.model.dto.ProjectDto;
import com.example.taskmanager.model.dto.SprintDto;
import com.example.taskmanager.model.entity.Project;
import com.example.taskmanager.model.entity.Sprint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
public class SprintService {

    @Autowired
    private SprintDao sprintDao;

    @Autowired
    private ProjectDao projectDao;

    @Autowired
    private ProjectService projectService;


//    @PreAuthorize("hasAnyRole('ADMIN','PROJECT_MANAGER')")
    @Transactional
    public SprintDto createSprint(SprintDto sprintDto) {
        Sprint sprint = convertToEntity(sprintDto);
        Sprint createdSprint = sprintDao.createSprint(sprint);
        return convertToDto(createdSprint);
    }
//    @PreAuthorize("hasAnyRole('ADMIN','PROJECT_MANAGER')")
    @Transactional
    public SprintDto updateSprint(Long sprintId, SprintDto sprintDto) {
        Sprint existingSprint = sprintDao.getSprintById(sprintId);
        if (existingSprint == null) {
            throw new SprintNotFoundException("Sprint not found with ID: " + sprintId);
        }

        existingSprint.setNom(sprintDto.getNom());
        existingSprint.setDateDebut(sprintDto.getDateDebut());
        existingSprint.setDateFin(sprintDto.getDateFin());

        if (sprintDto.getProjectId() != null) {
            Project project = projectDao.getProjectById(sprintDto.getProjectId())
                    .orElseThrow(() -> new RuntimeException("Project not found with ID: " + sprintDto.getProjectId()));
            existingSprint.setProject(project);
        }

        Sprint updatedSprint = sprintDao.updateSprint(existingSprint);
        return convertToDto(updatedSprint);
    }

//    @PreAuthorize("hasAnyRole('ADMIN','PROJECT_MANAGER')")
    @Transactional
    public void deleteSprint(Long sprintId) {
        Sprint existingSprint = sprintDao.getSprintById(sprintId);
        if (existingSprint == null) {
            throw new SprintNotFoundException("Sprint not found with ID: " + sprintId);
        }
        sprintDao.deleteSprint(sprintId);
    }

    @Transactional(readOnly = true)
    public SprintDto getSprintById(Long sprintId) {
        Sprint sprint = sprintDao.getSprintById(sprintId);
        if (sprint == null) {
            throw new SprintNotFoundException("Sprint not found with ID: " + sprintId);
        }
        return convertToDto(sprint);
    }

//    @PreAuthorize("hasAnyRole('ADMIN','PROJECT_MANAGER')")
    @Transactional(readOnly = true)
    public List<SprintDto> getSprintsByProject(Long projectId) {
        return sprintDao.getSprintsByProject(projectId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

//    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<SprintDto> getAllSprints() {
        return sprintDao.getAllSprints().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private SprintDto convertToDto(Sprint sprint) {
        SprintDto dto = new SprintDto();
        dto.setId(sprint.getId());
        dto.setNom(sprint.getNom());
        dto.setDateDebut(sprint.getDateDebut());
        dto.setDateFin(sprint.getDateFin());
        dto.setProjectId(sprint.getProject() != null ? sprint.getProject().getId() : null);
        return dto;
    }

    private Sprint convertToEntity(SprintDto sprintDto) {
        Sprint sprint = new Sprint();
        sprint.setId(sprintDto.getId());
        sprint.setNom(sprintDto.getNom());
        sprint.setDateDebut(sprintDto.getDateDebut());
        sprint.setDateFin(sprintDto.getDateFin());

        // Récupérer le projet par ID et le lier au sprint
        if (sprintDto.getProjectId() != null) {
            Project project = projectDao.getProjectById(sprintDto.getProjectId())
                    .orElseThrow(() -> new RuntimeException("Project not found with ID: " + sprintDto.getProjectId()));
            sprint.setProject(project);
        }

        return sprint;
    }

    public List<SprintDto> getSprintsByProjectId(Long projectId) {
        Optional<Project> project = projectDao.findById(projectId);
        List<Sprint> sprintList = new ArrayList<>();
        project.ifPresent(project1 -> {
         sprintList.addAll(project1.getSprints());
        });
        List<SprintDto> sprintDtoList = new ArrayList<>();
        if (!sprintList.isEmpty()){
            for (Sprint sprint : sprintList) {
                SprintDto sprintDto = convertToDto(sprint);
                sprintDtoList.add(sprintDto);
            }
        }
        return sprintDtoList;
    }

}
