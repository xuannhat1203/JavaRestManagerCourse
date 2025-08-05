package ra.edu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.response.APIResponse;
import ra.edu.model.dto.response.NotificationsResponse;
import ra.edu.security.principal.UserPrincipal;
import ra.edu.service.interfacePack.NotificationsService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationsService notificationsService;

    @GetMapping()
    public ResponseEntity<APIResponse<List<NotificationsResponse>>> getNotificationsByUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new APIResponse<>(false, "Chưa đăng nhập", null, HttpStatus.UNAUTHORIZED, LocalDateTime.now().toString()));
        }
        UserPrincipal userPrincipal = (UserPrincipal) auth.getPrincipal();
        Long userId = userPrincipal.getId();
        return ResponseEntity.status(HttpStatus.CREATED).body(new APIResponse<>(true, "Get notifications successfully!", notificationsService.getAllNotificationByUserId(userId), HttpStatus.CREATED, LocalDateTime.now().toString()));
    }
    @PutMapping("/{id}/read")
    public ResponseEntity<APIResponse<Void>> readNotification(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new APIResponse<>(false, "Chưa đăng nhập", null, HttpStatus.UNAUTHORIZED, LocalDateTime.now().toString()));
        }
        UserPrincipal userPrincipal = (UserPrincipal) auth.getPrincipal();
        notificationsService.changeNotificationStatus(id, userPrincipal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new APIResponse<>(true, "Read notification successfully!", null, HttpStatus.CREATED, LocalDateTime.now().toString()));
    }
    @PostMapping
    public ResponseEntity<APIResponse<Void>> createNotification(@RequestBody NotificationsResponse notificationsResponse) {
        notificationsService.createNotification(notificationsResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(new APIResponse<>(true, "Create notification successfully!", null, HttpStatus.CREATED, LocalDateTime.now().toString()));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteNotification(@PathVariable Long id) {
        notificationsService.deleteNotification(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(new APIResponse<>(true, "Delete notification successfully!", null, HttpStatus.CREATED, LocalDateTime.now().toString()));
    }
}
