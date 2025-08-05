package ra.edu.service.interfacePack;

import ra.edu.model.dto.response.NotificationsResponse;

import java.util.List;

public interface NotificationsService {
    List<NotificationsResponse> getAllNotificationByUserId(Long userId);
    void changeNotificationStatus(Long notificationId, Long userId);
    void createNotification(NotificationsResponse notificationResponse);
    NotificationsResponse updateNotification(Long id, NotificationsResponse notificationResponse);
    void deleteNotification(Long id);
}
