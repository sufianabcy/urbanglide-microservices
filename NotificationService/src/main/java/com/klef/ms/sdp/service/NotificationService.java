package com.klef.ms.sdp.service;
import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.dto.NotificationResponse;
import java.util.List;

public interface NotificationService {
    NotificationResponse sendNotification(NotificationRequest request);
    List<NotificationResponse> getNotificationsForUser(Long userId);
}
