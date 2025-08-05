package ra.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ra.edu.model.entity.LessonProgress;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    List<LessonProgress> findByLessonCourseId(Long courseId);
    @Query("SELECT lp FROM LessonProgress lp WHERE lp.lesson.lessonId = :lessonId AND lp.enrollment.student.id = :userId")
    LessonProgress findByLessonIdAndUserId(Long lessonId, Long userId);
    @Query("SELECT lp FROM LessonProgress lp WHERE lp.enrollment.id = :enrollmentId AND lp.lesson.lessonId = :lessonId")
    Optional<LessonProgress> findByEnrollmentIdAndLessonId(Long enrollmentId, Long lessonId);
    List<LessonProgress> findByEnrollmentId(Long enrollmentId);
    long countByEnrollmentIdAndIsCompletedTrue(Long enrollmentId);
    void deleteByEnrollmentId(Long enrollmentId);
    @Query("SELECT lp FROM LessonProgress lp WHERE lp.lesson.lessonId = :lessonId")
    List<LessonProgress> findByLessonId(Long lessonId);
    @Query("SELECT lp FROM LessonProgress lp WHERE lp.enrollment.student.id = :userId AND lp.lesson.lessonId = :lessonId")
    LessonProgress findByUserIdAndLessonId(Long userId, Long lessonId);
}
