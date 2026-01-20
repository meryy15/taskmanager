package com.example.taskmanager.model.dto;

import com.example.taskmanager.enumeration.Etat;
import com.example.taskmanager.enumeration.Priorité;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TaskDto {

    private Long id;
    private String titre;
    private String description;
    private LocalDateTime datelimite;
    private Priorité priorite;
    private Etat etat;
    private Long assigneeaId;
    private Long sprintId;
}
