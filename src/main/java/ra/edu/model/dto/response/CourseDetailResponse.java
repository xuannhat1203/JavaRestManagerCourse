package ra.edu.model.dto.response;
import lombok.Data;
import ra.edu.model.entity.enumFolder.Status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CourseDetailResponse {
    private Long courseId;
    private String title;
    private String description;
    private String teacherName;
    private BigDecimal price;
    private Integer durationHours;
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<LessonResponse> lessons;
}
