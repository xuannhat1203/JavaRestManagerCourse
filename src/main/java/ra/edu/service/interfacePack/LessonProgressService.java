package ra.edu.service.interfacePack;

import ra.edu.model.entity.LessonProgress;

public interface LessonProgressService {
    LessonProgress getProgressOfEnrollment(Long studentId, Long courseId);
    void markLessonAsCompleted(Long studentId, Long lessonId);
}
