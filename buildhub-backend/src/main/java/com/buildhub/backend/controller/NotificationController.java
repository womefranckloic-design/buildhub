package com.buildhub.backend.controller;

import com.buildhub.backend.dto.notification.NotificationResponse;
import com.buildhub.backend.security.CustomUserDetails;
import com.buildhub.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public List<NotificationResponse> mesNotifications(@AuthenticationPrincipal CustomUserDetails principal) {
        return notificationService.mesNotifications(principal.getUtilisateur().getId());
    }

    @PatchMapping("/{id}/lue")
    public NotificationResponse marquerCommeLue(@PathVariable UUID id) {
        return notificationService.marquerCommeLue(id);
    }
}
