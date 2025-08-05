package ra.edu.service.interfacePack;

import jakarta.validation.Valid;
import ra.edu.model.dto.response.LessonResponse;
import ra.edu.model.entity.*;

import java.util.List;

public interface LessonService {
    List<LessonResponse> getPublishedLessonsByCourse(Long courseId);

    LessonResponse getPublishedLessonDetail(Long lessonId,Long userId);

    LessonResponse addLessonToCourse(Long courseId, @Valid LessonResponse lesson);

    LessonResponse updateLesson(Long lessonId, LessonResponse lesson);

    void updateLessonPublishStatus(Long lessonId, boolean isPublished);

    void deleteLesson(Long lessonId);
}
