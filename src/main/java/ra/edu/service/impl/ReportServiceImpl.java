package ra.edu.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.edu.model.dto.response.CourseDetailResponse;
import ra.edu.model.dto.response.CourseOverviewResponse;
import ra.edu.model.dto.response.StudentCourseProgressResponse;
import ra.edu.model.entity.*;
import ra.edu.repository.*;
import ra.edu.service.interfacePack.CourseService;
import ra.edu.service.interfacePack.EnrollmentService;
import ra.edu.service.interfacePack.ReportService;
import ra.edu.service.interfacePack.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private LessonRepository lessonRepository;
    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private NotificationRepository notificationRepository;
    @Override
    public List<StudentCourseProgressResponse> getStudentProgress(Long userId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(userId);
        List<StudentCourseProgressResponse> responses = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            Course course = enrollment.getCourse();
            Long enrollmentId = enrollment.getId();
            List<Lesson> lessons = lessonRepository.findByCourseId(course.getId());
            int totalLessons = lessons.size();
            List<LessonProgress> progressList = lessonProgressRepository.findByEnrollmentId(enrollmentId);
            long completedCount = progressList.stream()
                    .filter(LessonProgress::getIsCompleted)
                    .count();

            double progressPercentage = totalLessons == 0 ? 0.0 : (double) completedCount / totalLessons * 100;

            responses.add(StudentCourseProgressResponse.builder()
                    .courseId(course.getId())
                    .courseTitle(course.getTitle())
                    .progress(progressPercentage)
                    .build());
        }

        return responses;
    }

    @Override
    public void deleteReport(Long id) {
        try {
            Notification notification = notificationRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông báo với ID: " + id));
            notificationRepository.delete(notification);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Không tìm thấy thông báo với ID: " + id);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi không xác định: " + e.getMessage());
        }
    }
    @Override
    public List<CourseOverviewResponse> getOverviewByTeacher(Long teacherId) {
        List<Course> courses = courseRepository.findByTeacherId(teacherId);

        return courses.stream().map(course -> {
            int totalEnrollment = enrollmentRepository.countByCourseId(course.getId());
            Double averageProgress = enrollmentRepository.avgProgressByCourseId(course.getId());
            int totalLesson = Math.toIntExact(lessonRepository.countByCourseId(course.getId()));
            int publishedLesson = lessonRepository.countByCourseIdAndIsPublished(course.getId(), true);

            return CourseOverviewResponse.builder()
                    .courseId(course.getId())
                    .courseTitle(course.getTitle())
                    .status(course.getStatus().toString())
                    .totalEnrollment(totalEnrollment)
                    .averageProgress(averageProgress != null ? averageProgress : 0.0)
                    .totalLessonCount(totalLesson)
                    .publishedLessonCount(publishedLesson)
                    .build();
        }).collect(Collectors.toList());
    }

}
