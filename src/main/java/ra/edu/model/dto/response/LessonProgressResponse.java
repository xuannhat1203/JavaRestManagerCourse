package ra.edu.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LessonProgressResponse {
    private Long lessonId;
    private String title;
    private Boolean isCompleted;
    private LocalDateTime completedAt;
}

