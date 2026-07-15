package com.buildhub.backend.service;

import com.buildhub.backend.config.MailProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Envoi d'emails pour les evenements importants (nouvelle revision a valider,
 * anomalie signalee...). En developpement, pointez buildhub.mail (spring.mail)
 * vers MailHog (voir docker-compose.yml) pour visualiser les emails envoyes
 * sans avoir besoin d'un vrai serveur SMTP : http://localhost:8025.
 *
 * L'envoi ne doit jamais faire echouer l'action metier qui le declenche :
 * toute erreur SMTP est journalisee puis avalee.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;

    public void envoyer(String destinataire, String sujet, String corps) {
        if (!mailProperties.active()) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailProperties.from());
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(corps);
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Echec d'envoi d'email a {} : {}", destinataire, e.getMessage());
        }
    }
}
