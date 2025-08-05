package ra.edu.service.interfacePack;

import ra.edu.model.dto.response.EnrollmentResponse;
import ra.edu.model.dto.response.LessonProgressResponse;
import ra.edu.model.entity.*;

import java.util.List;

public interface EnrollmentService {

    List<EnrollmentResponse> getMyEnrollments(Long id);
    EnrollmentResponse enrollCourse(Long courseId,Long id);
    EnrollmentResponse getMyEnrollmentDetail(Long courseId,Long id);
    LessonProgressResponse markLessonCompleted(Long lessonId, Long id);
    List<LessonProgressResponse> getLessonProgressByCourse(Long courseId, Long userId);
}
