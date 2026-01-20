package com.example.taskmanager.dao;

import com.example.taskmanager.model.entity.Sprint;
import java.util.List;

public interface SprintDao {
    Sprint createSprint(Sprint sprint);
    Sprint updateSprint(Sprint sprint);
    void deleteSprint(Long id);
    Sprint getSprintById(Long id);
    List<Sprint> getAllSprints();
    List<Sprint> getSprintsByProject(Long projectId);
    Sprint save(Sprint sprint);

}
