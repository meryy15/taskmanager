package com.example.taskmanager.repository;

import com.example.taskmanager.model.entity.Task;
import com.example.taskmanager.security.bean.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

}
