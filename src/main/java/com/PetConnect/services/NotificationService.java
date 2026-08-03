package com.PetConnect.services;

import com.PetConnect.entities.Notification;
import com.PetConnect.entities.User;
import com.PetConnect.repositories.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public void createNotification(User recipient, String type, String message) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }
}
