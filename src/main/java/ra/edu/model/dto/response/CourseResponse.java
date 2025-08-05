package ra.edu.model.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class CourseResponse {
    private Long id;
    private String title;
    private UserResponse teacher;
}
