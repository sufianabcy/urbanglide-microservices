package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.dto.NotificationResponse;
import com.klef.ms.sdp.entity.Notification;
import com.klef.ms.sdp.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {
    
    @Autowired
    private NotificationRepository repository;

    private NotificationResponse mapToResponse(Notification n) {
        if(n == null) return null;
        return NotificationResponse.builder()
                .id(n.getId())
                .recipientId(n.getRecipientId())
                .message(n.getMessage())
                .type(n.getType())
                .isRead(n.isRead())
                .build();
    }

    @Override
    public NotificationResponse sendNotification(NotificationRequest request) {
        Notification n = Notification.builder()
                .recipientId(request.getRecipientId())
                .message(request.getMessage())
                .type(request.getType())
                .isRead(false)
                .build();
        return mapToResponse(repository.save(n));
    }

    @Override
    public List<NotificationResponse> getNotificationsForUser(Long userId) {
        return repository.findByRecipientId(userId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }
}
