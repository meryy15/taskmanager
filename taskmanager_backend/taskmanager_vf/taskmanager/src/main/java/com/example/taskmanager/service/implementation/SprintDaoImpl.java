package com.example.taskmanager.service.implementation;

import com.example.taskmanager.dao.SprintDao;
import com.example.taskmanager.model.entity.Sprint;
import com.example.taskmanager.repository.SprintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SprintDaoImpl implements SprintDao {

    @Autowired
    private SprintRepository sprintRepository;

    @Override
    public Sprint createSprint(Sprint sprint) {
        return sprintRepository.save(sprint);
    }

    @Override
    public Sprint updateSprint(Sprint sprint) {
        return sprintRepository.save(sprint);
    }

    @Override
    public void deleteSprint(Long id) {
        sprintRepository.deleteById(id);
    }

    @Override
    public Sprint getSprintById(Long id) {
        return sprintRepository.findById(id).orElse(null);
    }

    @Override
    public List<Sprint> getAllSprints() {
        return sprintRepository.findAll();
    }

    @Override
    public List<Sprint> getSprintsByProject(Long projectId) {
        return sprintRepository.findByProjectId(projectId);
    }

    @Override
    public Sprint save(Sprint sprint) {
        return sprintRepository.save(sprint);
    }


}
