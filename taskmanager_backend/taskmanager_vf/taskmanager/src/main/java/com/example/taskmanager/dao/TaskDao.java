package com.example.taskmanager.dao;

import com.example.taskmanager.model.entity.Task;

import java.util.List;
import java.util.Optional;

public interface TaskDao {

    Task createTask(Task task);

    Task updateTask(Task task);

    Optional<Task> getTaskById(Long id);

    void deleteTask(Long id);

    List<Task> getAllTasks();

    Task save(Task task);
}
