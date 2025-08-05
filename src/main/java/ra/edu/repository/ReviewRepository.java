package ra.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ra.edu.model.entity.Review;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByCourseId(Long courseId);
    Optional<Review> findByCourseIdAndStudentId(Long courseId, Long studentId);
    void deleteByCourseIdAndStudentId(Long courseId, Long studentId);
}
