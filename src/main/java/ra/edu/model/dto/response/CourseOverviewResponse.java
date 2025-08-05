package ra.edu.model.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CourseOverviewResponse {
    private Long courseId;
    private String courseTitle;
    private String status;
    private Integer totalEnrollment;
    private Double averageProgress;
    private Integer totalLessonCount;
    private Integer publishedLessonCount;
}
