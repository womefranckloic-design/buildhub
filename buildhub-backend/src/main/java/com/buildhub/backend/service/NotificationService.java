package com.buildhub.backend.service;

import com.buildhub.backend.dto.notification.NotificationResponse;
import com.buildhub.backend.entity.Notification;
import com.buildhub.backend.entity.Utilisateur;
import com.buildhub.backend.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public void notifier(Utilisateur destinataire, String contenu) {
        Notification notification = Notification.builder()
                .destinataire(destinataire)
                .contenu(contenu)
                .build();
        notificationRepository.save(notification);
        emailService.envoyer(destinataire.getEmail(), "BuildHub — Nouvelle notification", contenu);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> mesNotifications(UUID utilisateurId) {
        return notificationRepository.findByDestinataireIdOrderByDateEnvoiDesc(utilisateurId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public NotificationResponse marquerCommeLue(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new com.buildhub.backend.exception.ResourceNotFoundException("Notification introuvable : " + id));
        notification.setLu(true);
        return toResponse(notificationRepository.save(notification));
    }

    private NotificationResponse toResponse(Notification n) {
        return new NotificationResponse(n.getId(), n.getContenu(), n.getDateEnvoi(), n.isLu());
    }
}
