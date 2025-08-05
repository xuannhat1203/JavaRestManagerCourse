package ra.edu.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentCourseProgressResponse {
    private Long courseId;
    private String courseTitle;
    private double progress;
}

