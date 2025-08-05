package ra.edu.model.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CourseRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Tiêu đề không được vượt quá 255 ký tự")
    private String title;

    @Size(max = 2000, message = "Mô tả không được vượt quá 2000 ký tự")
    private String description;

    @NotNull(message = "ID giảng viên là bắt buộc")
    private Long teacherId;

    @NotNull(message = "Giá khóa học là bắt buộc")
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá không được âm")
    @Digits(integer = 10, fraction = 2, message = "Giá không hợp lệ (tối đa 10 số nguyên và 2 số thập phân)")
    private BigDecimal price;

    @Min(value = 1, message = "Thời lượng tối thiểu là 1 giờ")
    @Max(value = 1000, message = "Thời lượng không được vượt quá 1000 giờ")
    private Integer durationHours;
}
