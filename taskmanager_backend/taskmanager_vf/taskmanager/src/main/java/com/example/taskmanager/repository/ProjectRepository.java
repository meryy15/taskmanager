package com.example.taskmanager.repository;

import com.example.taskmanager.model.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByProjectManagerId(Long projectManagerId);

    List<Project> findByNom(String nom);
}
