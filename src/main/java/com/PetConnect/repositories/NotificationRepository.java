package com.PetConnect.repositories;

import com.PetConnect.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);

    List<Notification> findByRecipientIdAndLidaFalseOrderByCreatedAtDesc(Long recipientId);

    long countByRecipientIdAndLidaFalse(Long recipientId);
}
