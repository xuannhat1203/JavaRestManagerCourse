package ra.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ra.edu.model.dto.response.LessonResponse;
import ra.edu.model.entity.Lesson;

import java.util.List;
import java.util.Optional;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    @Query("SELECT l FROM Lesson l WHERE l.course.id = :id")
    List<Lesson> findLessonsByCourseId(Long id);

    List<Lesson> findByCourseId(Long courseId);

    long countByCourseId(Long courseId);
    int countByCourseIdAndIsPublished(Long courseId, boolean isPublished);

}
