package com.example.taskmanager.service;

import com.example.taskmanager.model.entity.Notification;
import com.example.taskmanager.repository.NotificationRepository;
import com.example.taskmanager.security.bean.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private JavaMailSender emailSender;

    @Transactional
    public void sendNotification(String contenu, User destinataire) {
        // Création et sauvegarde de la notification dans la base de données
        Notification notification = new Notification();
        notification.setContenu(contenu);
        notification.setDestinataire(destinataire);
        notificationRepository.save(notification);

        // Envoi de l'email de notification
        sendEmailNotification(notification);
    }

    private void sendEmailNotification(Notification notification) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(notification.getDestinataire().getEmail());
        message.setSubject("Nouvelle Notification");
        message.setText(notification.getContenu());
        emailSender.send(message);
    }

    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByDestinataireId(userId);
    }

    @Transactional(readOnly = true)
    public Notification getNotificationById(Long notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
    }

    @Transactional
    public Notification updateNotification(Long notificationId, Notification notificationDetails) {
        Notification existingNotification = getNotificationById(notificationId);
        existingNotification.setContenu(notificationDetails.getContenu());
        existingNotification.setDestinataire(notificationDetails.getDestinataire());
        return notificationRepository.save(existingNotification);
    }

    @Transactional
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
}
