package com.example.taskmanager.model.dto;

import com.example.taskmanager.security.dto.UserDto;

import java.util.List;

public class ProjectDto {
    private Long id;
    private String nom;
    private String description;
    private UserDto projectManager;
    private List<UserDto> users;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public UserDto getProjectManager() { return projectManager; }
    public void setProjectManager(UserDto projectManager) { this.projectManager = projectManager; }

    public List<UserDto> getUsers() {
        return users;
    }

    public void setUsers(List<UserDto> users) {
        this.users = users;
    }
}

