package ra.edu.model.dto.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationsResponse {

    @NotNull(message = "ID không được để trống")
    private Long id;

    @NotBlank(message = "Nội dung thông báo không được để trống")
    private String message;

    @NotBlank(message = "Loại thông báo không được để trống")
    private String type;

    @NotBlank(message = "Đường dẫn không được để trống")
    private String targetUrl;

    @NotNull(message = "Trạng thái đã đọc không được để trống")
    private Boolean isRead;

    @NotNull(message = "Người nhận thông báo không được để trống")
    private Long userId;

    @NotNull(message = "Thời gian tạo không được để trống")
    private LocalDateTime createdAt;
}
