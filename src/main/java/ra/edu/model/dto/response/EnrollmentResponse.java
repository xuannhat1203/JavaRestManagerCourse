package ra.edu.model.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@Getter
@Setter
public class EnrollmentResponse {
    private Long id;
    private Long studentId;
    private CourseResponse course;
    private BigDecimal progressPercentage;
    private LocalDateTime completionDate;
}
