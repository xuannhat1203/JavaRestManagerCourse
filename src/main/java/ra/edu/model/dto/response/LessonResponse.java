package ra.edu.model.dto.response;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LessonResponse {

    @NotNull(message = "Lesson ID không được để trống")
    private Long lessonId;

    @NotNull(message = "Course ID không được để trống")
    private Long courseId;

    @NotBlank(message = "Tiêu đề bài học không được để trống")
    @Size(max = 255, message = "Tiêu đề bài học không được vượt quá 255 ký tự")
    private String title;

    @NotBlank(message = "URL nội dung không được để trống")
    @Size(max = 1000, message = "URL nội dung không được vượt quá 1000 ký tự")
    private String contentUrl;

    @NotBlank(message = "Nội dung văn bản không được để trống")
    private String textContent;

    @NotNull(message = "Thứ tự bài học không được để trống")
    @Min(value = 1, message = "Thứ tự bài học phải lớn hơn hoặc bằng 1")
    private Integer orderIndex;

    @NotNull(message = "Trạng thái xuất bản không được để trống")
    private Boolean isPublished;

    @NotNull(message = "Ngày tạo không được để trống")
    private LocalDateTime createdAt;

    @NotNull(message = "Ngày cập nhật không được để trống")
    private LocalDateTime updatedAt;
}
