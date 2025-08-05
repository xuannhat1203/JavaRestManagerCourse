package ra.edu.service.impl;

import org.springframework.stereotype.Service;
import ra.edu.model.entity.LessonProgress;
import ra.edu.service.interfacePack.LessonProgressService;
@Service
public class LessonProgressServiceImpl implements LessonProgressService {
    @Override
    public LessonProgress getProgressOfEnrollment(Long studentId, Long courseId) {
        return null;
    }

    @Override
    public void markLessonAsCompleted(Long studentId, Long lessonId) {

    }
}
