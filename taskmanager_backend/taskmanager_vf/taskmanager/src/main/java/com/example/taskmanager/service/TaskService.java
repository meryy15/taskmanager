package com.example.taskmanager.service;

import com.example.taskmanager.dao.SprintDao;
import com.example.taskmanager.dao.TaskDao;
import com.example.taskmanager.model.dto.TaskDto;
import com.example.taskmanager.model.entity.Sprint;
import com.example.taskmanager.model.entity.Task;
import com.example.taskmanager.repository.SprintRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dao.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private TaskDao taskDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private SprintDao sprintDao;
    @Autowired
    private TaskRepository taskRepository;

//    @PreAuthorize("hasAnyRole('ADMIN','PROJECT_MANAGER')")
    @Transactional
    public TaskDto createTask(TaskDto taskDto) {
        Task task = convertToEntity(taskDto);
        Task createdTask = taskDao.save(task);
        return convertToDto(createdTask);
    }

    @Transactional
    public TaskDto updateTask(Long id, TaskDto taskDto) {
        Task existingTask = taskDao.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with ID: " + id));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String role = authentication.getAuthorities().iterator().next().getAuthority();

       if("USER".equals(role)){
           existingTask.setEtat(taskDto.getEtat());
       }
     else {
           existingTask.setTitre(taskDto.getTitre());
           existingTask.setDescription(taskDto.getDescription());
           existingTask.setDatelimite(taskDto.getDatelimite());
           existingTask.setPriorite(taskDto.getPriorite());
           existingTask.setEtat(taskDto.getEtat());
       }
        if (taskDto.getAssigneeaId() != null) {
            User assigneea = userDao.findById(taskDto.getAssigneeaId())
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + taskDto.getAssigneeaId()));
            existingTask.setAssigneea(assigneea);
        }

        if (taskDto.getSprintId() != null) {
            Sprint sprint = sprintDao.getSprintById(taskDto.getSprintId())
                    ;
            existingTask.setSprint(sprint);
        }

        Task updatedTask = taskDao.save(existingTask);
        return convertToDto(updatedTask);
    }

    public TaskDto getTaskById(Long id) {
        Task task = taskDao.getTaskById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with ID: " + id));
        return convertToDto(task);
    }
//    @PreAuthorize("hasAnyRole('ADMIN','PROJECT_MANAGER')")
    public void deleteTask(Long id) {
        if (!taskDao.getTaskById(id).isPresent()) {
            throw new RuntimeException("Task not found with ID: " + id);
        }
        taskDao.deleteTask(id);
    }

    public List<TaskDto> getAllTasks() {
        return taskDao.getAllTasks().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private TaskDto convertToDto(Task task) {
        TaskDto dto = new TaskDto();
        dto.setId(task.getId());
        dto.setTitre(task.getTitre());
        dto.setDescription(task.getDescription());
        dto.setDatelimite(task.getDatelimite());
        dto.setPriorite(task.getPriorite());
        dto.setEtat(task.getEtat());
        dto.setAssigneeaId(task.getAssigneea() != null ? task.getAssigneea().getId() : null);
        dto.setSprintId(task.getSprint() != null ? task.getSprint().getId() : null);
        return dto;
    }

    private Task convertToEntity(TaskDto taskDto) {
        Task task = new Task();
        task.setId(taskDto.getId());
        task.setTitre(taskDto.getTitre());
        task.setDescription(taskDto.getDescription());
        task.setDatelimite(taskDto.getDatelimite());
        task.setPriorite(taskDto.getPriorite());
        task.setEtat(taskDto.getEtat());

        if (taskDto.getAssigneeaId() != null) {
            User assigneea = userDao.findById(taskDto.getAssigneeaId())
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + taskDto.getAssigneeaId()));
            task.setAssigneea(assigneea);
        }

        if (taskDto.getSprintId() != null) {
            Sprint sprint = sprintDao.getSprintById(taskDto.getSprintId())
                ;
            task.setSprint(sprint);
        }

        return task;
    }


}
