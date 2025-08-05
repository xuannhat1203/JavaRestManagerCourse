package ra.edu.service.interfacePack;

import ra.edu.model.dto.request.ReviewRequest;
import ra.edu.model.dto.request.UpdateReviewRequest;
import ra.edu.model.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {
    List<ReviewResponse> getReviewsByCourseId(Long courseId);
    public void submitReview(Long userId, ReviewRequest request);
    void updateReview(Long studentId, UpdateReviewRequest request);
    public void deleteReview(Long studentId, Long courseId);
}
