package ra.edu.model.dto.request;

import jakarta.validation.constraints.*;

import lombok.Data;

@Data
public class LessonRequest {

    @NotNull(message = "ID khóa học không được để trống")
    private Long courseId;

    @NotNull(message = "ID giảng viên không được để trống")
    private Long teacherId;

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    private String title;

    @NotBlank(message = "Đường dẫn nội dung không được để trống")
    @Size(max = 1000, message = "Đường dẫn nội dung không được vượt quá 1000 ký tự")
    private String contentUrl;

    @Size(max = 5000, message = "Nội dung văn bản không được vượt quá 5000 ký tự")
    private String textContent;

    @NotNull(message = "Thứ tự bài học không được để trống")
    @Min(value = 1, message = "Thứ tự bài học phải >= 1")
    private Integer orderIndex;

    @NotNull(message = "Trạng thái xuất bản không được để trống")
    private Boolean isPublished;
}
