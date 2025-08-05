package ra.edu.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.edu.model.dto.response.NotificationsResponse;
import ra.edu.model.entity.Notification;
import ra.edu.model.entity.User;
import ra.edu.model.entity.enumFolder.RoleName;
import ra.edu.repository.NotificationRepository;
import ra.edu.repository.UserRepository;
import ra.edu.service.interfacePack.NotificationsService;

import java.util.List;
@Service
public class NotificationsServiceImpl implements NotificationsService {
    @Autowired
    private NotificationRepository notificationRepository, notificationsService;
    @Autowired
    private UserRepository userRepository;
    @Override
    public List<NotificationsResponse> getAllNotificationByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với id: " + userId));

        List<Notification> notifications;

        if (user.getRole() == RoleName.ADMIN) {
            notifications = notificationRepository.findAll();
        } else {
            notifications = notificationRepository.findAll().stream()
                    .filter(notification -> notification.getUser().getId().equals(userId))
                    .toList();;
        }

        return notifications.stream()
                .map(notification -> NotificationsResponse.builder()
                        .id(notification.getId())
                        .message(notification.getMessage())
                        .type(notification.getType())
                        .targetUrl(notification.getTargetUrl())
                        .isRead(notification.getIsRead())
                        .userId(notification.getUser().getId())
                        .createdAt(notification.getCreatedAt())
                        .build())
                .toList();
    }

    @Override
    public void changeNotificationStatus(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông báo với id: " + notificationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User không tồn tại với id: " + userId));
        if (user.getRole() == RoleName.ADMIN) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
            return;
        }
        if (!notification.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("User không có quyền thay đổi trạng thái thông báo này");
        }
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
    @Override
    public void createNotification(NotificationsResponse notificationResponse) {
        try {
            User user = userRepository.findById(notificationResponse.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("User không tồn tại"));
            Notification notification = Notification.builder()
                    .user(user)
                    .message(notificationResponse.getMessage())
                    .type(notificationResponse.getType())
                    .targetUrl(notificationResponse.getTargetUrl())
                    .isRead(notificationResponse.getIsRead() != null ? notificationResponse.getIsRead() : false)
                    .build();

            Notification saved = notificationRepository.save(notification);
            NotificationsResponse.builder()
                    .id(saved.getId())
                    .message(saved.getMessage())
                    .type(saved.getType())
                    .targetUrl(saved.getTargetUrl())
                    .isRead(saved.getIsRead())
                    .userId(saved.getUser().getId())
                    .createdAt(saved.getCreatedAt())
                    .build();

        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Dữ liệu không tồn tại: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi tạo thông báo", e);
        }
    }
    @Override
    public NotificationsResponse updateNotification(Long id, NotificationsResponse notificationResponse) {
        Notification existing = notificationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông báo với id: " + id));

        // Nếu có cập nhật user (không khuyến khích), bạn có thể cho phép cập nhật userId ở đây
        if (notificationResponse.getUserId() != null &&
                !notificationResponse.getUserId().equals(existing.getUser().getId())) {
            User user = userRepository.findById(notificationResponse.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("User không tồn tại"));
            existing.setUser(user);
        }

        // Cập nhật thông tin khác
        existing.setMessage(notificationResponse.getMessage());
        existing.setType(notificationResponse.getType());
        existing.setTargetUrl(notificationResponse.getTargetUrl());
        existing.setIsRead(notificationResponse.getIsRead());

        Notification saved = notificationRepository.save(existing);

        return NotificationsResponse.builder()
                .id(saved.getId())
                .message(saved.getMessage())
                .type(saved.getType())
                .targetUrl(saved.getTargetUrl())
                .isRead(saved.getIsRead())
                .userId(saved.getUser().getId())
                .createdAt(saved.getCreatedAt())
                .build();
    }
    @Override
    public void deleteNotification(Long id) {
        if (!notificationRepository.existsById(id)) {
            throw new IllegalArgumentException("Thông báo không tồn tại với id: " + id);
        }
        notificationRepository.deleteById(id);
    }

}
