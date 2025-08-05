package ra.edu.model.dto.request;

import lombok.Data;

@Data
public class ReviewRequest {
    private Long courseId;
    private Integer rating;
    private String comment;
}

