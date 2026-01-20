package com.example.taskmanager.service;

import com.example.taskmanager.exceptions.UserNotFoundException;
import com.example.taskmanager.model.entity.Comment;
import com.example.taskmanager.model.entity.Task;
import com.example.taskmanager.exceptions.CommentNotFoundException;
import com.example.taskmanager.exceptions.TaskNotFoundException;
import com.example.taskmanager.repository.CommentRepository;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dao.UserDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private NotificationService notificationService; // Inject NotificationService

    @Transactional
    public Comment addComment(Long taskId, Comment commentDetails) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Tâche non trouvée avec ID: " + taskId));

        Comment comment = new Comment();
        comment.setContenu(commentDetails.getContenu());
        comment.setTask(task);

        Comment savedComment = commentRepository.save(comment);

        // Send notification to the task owner when a comment is added
        String message = "Un nouveau commentaire a été ajouté à la tâche : " + task.getTitre();
        notificationService.sendNotification(message, task.getAssigneea());

        return savedComment;
    }

    @Transactional
    public Comment updateComment(Long commentId, Comment commentDetails) {
        Comment existingComment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException("Commentaire non trouvé avec ID: " + commentId));

        if (commentDetails.getContenu() != null && !commentDetails.getContenu().isEmpty()) {
            existingComment.setContenu(commentDetails.getContenu());
        }

        Comment updatedComment = commentRepository.save(existingComment);

        // Send notification to the task owner when a comment is updated
        String message = "Un commentaire sur votre tâche a été mis à jour : " + existingComment.getTask().getTitre();
        notificationService.sendNotification(message, existingComment.getTask().getAssigneea());

        return updatedComment;
    }

    @Transactional
    public void deleteComment(Long commentId) {
        if (!commentRepository.existsById(commentId)) {
            throw new CommentNotFoundException("Commentaire non trouvé avec ID: " + commentId);
        }
        commentRepository.deleteById(commentId);
    }

    @Transactional(readOnly = true)
    public List<Comment> getCommentsByTask(Long taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new TaskNotFoundException("Tâche non trouvée avec ID: " + taskId);
        }
        return commentRepository.findAllByTaskId(taskId);
    }
}
