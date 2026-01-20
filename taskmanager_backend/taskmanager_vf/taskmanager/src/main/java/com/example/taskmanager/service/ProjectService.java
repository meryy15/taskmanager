package com.example.taskmanager.service;

import com.example.taskmanager.dao.ProjectDao;
import com.example.taskmanager.exceptions.ProjectNotFoundException;
import com.example.taskmanager.exceptions.UserNotFoundException;
import com.example.taskmanager.model.dto.ProjectDto;

import com.example.taskmanager.model.entity.Project;
import com.example.taskmanager.repository.ProjectRepository;
import com.example.taskmanager.security.dao.UserDao;
import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dto.UserDto;
import com.example.taskmanager.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    @Autowired
    private ProjectDao projectDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private NotificationService notificationService;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ProjectDto createProject(ProjectDto projectDto) {
        Project project = convertToEntity(projectDto);
        verifyProjectManager(project);
        assignUsers(project);
        Project createdProject = projectDao.save(project);

        if (project.getProjectManager() != null) {
            String message = "Vous avez été assigné au projet : " + project.getNom();
            notificationService.sendNotification(message, project.getProjectManager());
        }

        for (User utilisateur : project.getUtilisateurs()) {
            String message = "Vous avez été assigné au projet : " + project.getNom();
            notificationService.sendNotification(message, utilisateur);
        }

        return convertToDTO(createdProject);
    }

    @PreAuthorize("hasRole('ADMIN')")
    private void assignUsers(Project project) {
        Set<User> utilisateurs = project.getUtilisateurs();
        Set<User> userSet = new HashSet<>();
        if (!utilisateurs.isEmpty()){
            for (User utilisateur : utilisateurs) {
                Optional<User> foundedUser = userDao.findById(utilisateur.getId());
                foundedUser.ifPresent(userSet::add);
            }
            project.setUtilisateurs(userSet);
        }
    }


    @Transactional(readOnly = true)
    public ProjectDto getProjectById(Long id) {
        return projectDao.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ProjectNotFoundException("Projet non trouvé avec ID: " + id));
    }

//    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public List<ProjectDto> getAllProjects() {
        return projectDao.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

//    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ProjectDto updateProject(Long id, ProjectDto projectDTO) {
        try {
            Project existingProject = projectDao.findById(id)
                    .orElseThrow(() -> new ProjectNotFoundException("Projet non trouvé avec ID: " + id));

            if (projectDTO.getNom() != null && !projectDTO.getNom().equals(existingProject.getNom())) {
                existingProject.setNom(projectDTO.getNom());
            }

            if (projectDTO.getDescription() != null && !projectDTO.getDescription().equals(existingProject.getDescription())) {
                existingProject.setDescription(projectDTO.getDescription());
            }

            if (projectDTO.getProjectManager() != null && !projectDTO.getProjectManager().equals(existingProject.getProjectManager())) {
                User newProjectManager = userDao.findById(projectDTO.getProjectManager().getId())
                        .orElseThrow(() -> new UserNotFoundException("Chef de projet non trouvé avec ID: " + projectDTO.getProjectManager().getId()));

                existingProject.setProjectManager(newProjectManager);
                String message = "Vous êtes désormais le chef de projet pour : " + existingProject.getNom();
                notificationService.sendNotification(message, newProjectManager);
            }

            if (projectDTO.getUsers() != null) {
                Set<User> updatedUsers = new HashSet<>();
                for (UserDto utilisateurDTO : projectDTO.getUsers()) {
                    User existingUser = userDao.findById(utilisateurDTO.getId())
                            .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec ID: " + utilisateurDTO.getId()));
                    updatedUsers.add(existingUser);
                }
                existingProject.setUtilisateurs(updatedUsers);

                for (User user : updatedUsers) {
                    String message = "Vous avez été assigné au projet : " + existingProject.getNom();
                    notificationService.sendNotification(message, user);
                }
            }

            return convertToDTO(projectDao.save(existingProject));
        } catch (Exception e) {
            System.err.println("Erreur lors de la mise à jour du projet : " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
//    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteProject(Long id) {
        if (!projectDao.existsById(id)) {
            throw new ProjectNotFoundException("Projet non trouvé avec ID: " + id);
        }
        projectDao.deleteById(id);
    }
//    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void assignProjectManager(Long projectId, Long projectManagerId) {
        Project project = projectDao.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Projet non trouvé avec ID: " + projectId));
        User projectManager = userDao.findById(projectManagerId)
                .orElseThrow(() -> new UserNotFoundException("Chef de projet non trouvé avec ID: " + projectManagerId));

        project.setProjectManager(projectManager);
        projectDao.save(project);

        String message = "Vous avez été assigné comme chef de projet pour : " + project.getNom();
        notificationService.sendNotification(message, projectManager);
    }

    private void verifyProjectManager(Project project){
        User projectManager = project.getProjectManager();
        if (projectManager == null || !userDao.existsById(projectManager.getId())) {
            throw new UserNotFoundException("Chef de projet non trouvé");
        }
    }

    public Project convertToEntity(ProjectDto projectDTO) {
        Project project = new Project();
        project.setId(projectDTO.getId());
        project.setNom(projectDTO.getNom());
        project.setDescription(projectDTO.getDescription());


        if (projectDTO.getProjectManager() != null) {
            User projectManager = new User();
            projectManager.setId(projectDTO.getProjectManager().getId());
            projectManager.setFirstName(projectDTO.getProjectManager().getFirstName());
            projectManager.setLastName(projectDTO.getProjectManager().getLastName());
            projectManager.setEmail(projectDTO.getProjectManager().getEmail());
            project.setProjectManager(projectManager);
        }


        if (projectDTO.getUsers() != null) {
            Set<User> users = projectDTO.getUsers().stream()
                    .map(dto -> {
                        User user = new User();
                        user.setId(dto.getId());
                        user.setFirstName(dto.getFirstName());
                        user.setLastName(dto.getLastName());
                        user.setEmail(dto.getEmail());
                        return user;
                    }).collect(Collectors.toSet());
            project.setUtilisateurs(users);
        }
        return project;
    }

    public ProjectDto convertToDTO(Project project) {
        ProjectDto dto = new ProjectDto();
        dto.setId(project.getId());
        dto.setNom(project.getNom());
        dto.setDescription(project.getDescription());


        if (project.getProjectManager() != null) {
            UserDto projectManagerDTO = new UserDto();
            projectManagerDTO.setId(project.getProjectManager().getId());
            projectManagerDTO.setFirstName(project.getProjectManager().getFirstName());
            projectManagerDTO.setLastName(project.getProjectManager().getLastName());
            projectManagerDTO.setEmail(project.getProjectManager().getEmail());
            dto.setProjectManager(projectManagerDTO);
        }


        if (project.getUtilisateurs() != null) {
            Set<UserDto> usersDTO = project.getUtilisateurs().stream()
                    .map(user -> {
                        UserDto userDto = new UserDto();
                        userDto.setId(user.getId());
                        userDto.setFirstName(user.getFirstName());
                        userDto.setLastName(user.getLastName());
                        userDto.setEmail(user.getEmail());
                        return userDto;
                    }).collect(Collectors.toSet());
            dto.setUsers(new ArrayList<>(usersDTO));
        }
        return dto;
    }

    public List<ProjectDto> findByProjectManagerId(Long projectManagerId){
        List<Project> byProjectManagerId = projectRepository.findByProjectManagerId(projectManagerId);
       List<ProjectDto> projectDtoList = new ArrayList<>();
        if (!byProjectManagerId.isEmpty()){
            projectDtoList = byProjectManagerId.stream()
                    .map(this::convertToDTO)
                    .toList();
        }
        return projectDtoList;
    }

}
