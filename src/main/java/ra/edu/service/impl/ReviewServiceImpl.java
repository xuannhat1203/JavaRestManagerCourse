package ra.edu.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.edu.model.dto.request.ReviewRequest;
import ra.edu.model.dto.request.UpdateReviewRequest;
import ra.edu.model.dto.response.ReviewResponse;
import ra.edu.model.entity.Course;
import ra.edu.model.entity.Enrollment;
import ra.edu.model.entity.Review;
import ra.edu.model.entity.User;
import ra.edu.repository.CourseRepository;
import ra.edu.repository.EnrollmentRepository;
import ra.edu.repository.ReviewRepository;
import ra.edu.repository.UserRepository;
import ra.edu.service.interfacePack.ReviewService;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Override
    public List<ReviewResponse> getReviewsByCourseId(Long courseId) {
        List<Review> reviews = reviewRepository.findByCourseId(courseId);

        return reviews.stream().map(review -> ReviewResponse.builder()
                .id(review.getId())
                .studentId(review.getStudent().getId())
                .studentName(review.getStudent().getFullName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build()
        ).collect(Collectors.toList());
    }
    @Override
    public void submitReview(Long userId, ReviewRequest request) {
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Khóa học không tồn tại"));

        User student = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(userId, request.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException("Bạn chưa đăng ký khóa học này"));

        if (enrollment.getProgressPercentage().compareTo(BigDecimal.valueOf(100.0)) < 0) {
            throw new IllegalArgumentException("Bạn phải hoàn thành khóa học mới được đánh giá");
        }

        if (reviewRepository.findByCourseIdAndStudentId(request.getCourseId(), userId).isPresent()) {
            throw new IllegalArgumentException("Bạn đã đánh giá khóa học này rồi");
        }

        Review review = Review.builder()
                .course(course)
                .student(student)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        reviewRepository.save(review);
    }
    @Override
    public void updateReview(Long studentId, UpdateReviewRequest request) {
        Review review = reviewRepository.findByCourseIdAndStudentId(request.getCourseId(), studentId)
                .orElseThrow(() -> new IllegalArgumentException("Bạn chưa đánh giá khóa học này"));

        review.setRating(request.getRating());
        review.setComment(request.getComment());
        reviewRepository.save(review);
    }
    @Override
    public void deleteReview(Long studentId, Long courseId) {
        Review review = reviewRepository.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đánh giá của bạn cho khóa học này"));

        reviewRepository.delete(review);
    }


}
