package com.example.taskmanager.repository;

import com.example.taskmanager.model.entity.Sprint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SprintRepository extends JpaRepository<Sprint, Long> {
    List<Sprint> findByProjectId(Long projectId); // Trouver les sprints par ID du projet
    List<Sprint> findByProjectProjectManagerId(Long managerId);
}
