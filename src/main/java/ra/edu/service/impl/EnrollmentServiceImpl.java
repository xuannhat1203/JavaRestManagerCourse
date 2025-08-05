package ra.edu.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ra.edu.advice_controller.BadRequestException;
import ra.edu.advice_controller.ResourceNotFoundException;
import ra.edu.model.dto.response.*;
import ra.edu.model.entity.*;
import ra.edu.model.entity.enumFolder.StatusEnrollment;
import ra.edu.repository.*;
import ra.edu.service.interfacePack.EnrollmentService;
import ra.edu.service.interfacePack.UserService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final LessonRepository lessonRepository;
    private final UserService userService;
    private final NotificationRepository notificationRepository;
    @Override
    public List<EnrollmentResponse> getMyEnrollments(Long id) {
        User student = userService.getCurrentUser(id);
        return enrollmentRepository.findByStudentId(student.getId())
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public List<LessonProgressResponse> getLessonProgressByCourse(Long courseId, Long userId) {
        User student = userService.getCurrentUser(userId);
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Bạn chưa đăng ký khóa học này"));

        List<LessonProgress> progresses = lessonProgressRepository.findByEnrollmentId(enrollment.getId());

        return progresses.stream().map(lp -> new LessonProgressResponse(
                lp.getLesson().getLessonId(),
                lp.getLesson().getTitle(),
                lp.getIsCompleted(),
                lp.getCompletedAt()
        )).toList();
    }

    @Override
    @Transactional
    public EnrollmentResponse enrollCourse(Long courseId, Long id) {
        User student = userService.getCurrentUser(id);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khóa học"));

        boolean alreadyEnrolled = enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId);
        if (alreadyEnrolled) {
            throw new BadRequestException("Bạn đã đăng ký khóa học này rồi");
        }

        Enrollment newEnrollment = Enrollment.builder()
                .course(course)
                .student(student)
                .progressPercentage(BigDecimal.ZERO)
                .status(StatusEnrollment.ENROLLED)
                .build();
        enrollmentRepository.save(newEnrollment);

        List<Lesson> lessons = lessonRepository.findByCourseId(courseId);

        List<LessonProgress> lessonProgressList = lessons.stream()
                .map(lesson -> LessonProgress.builder()
                        .enrollment(newEnrollment)
                        .lesson(lesson)
                        .isCompleted(false)
                        .build())
                .collect(Collectors.toList());

        lessonProgressRepository.saveAll(lessonProgressList);
        NotificationsResponse en = new NotificationsResponse();
        en.setMessage("Đăng ký khóa học thành công");
        en.setType("NEW_COURSE_ENROLLMENT");
        en.setTargetUrl(null);
        en.setIsRead(false);
        en.setUserId(student.getId());
        en.setUserId(id);
        createNotification(student, en.getMessage(), en.getType(), en.getTargetUrl());
        return mapToDto(newEnrollment);
    }
    public void createNotification(User user, String message, String type, String targetUrl) {
        Notification notification = Notification.builder()
                .user(user)
                .message(message)
                .type(type)
                .targetUrl(targetUrl)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    @Override
    public EnrollmentResponse getMyEnrollmentDetail(Long courseId, Long id) {
        User student = userService.getCurrentUser(id);
        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin đăng ký khóa học"));
        return mapToDto(enrollment);
    }

    @Override
    public LessonProgressResponse markLessonCompleted(Long lessonId, Long id) {
        User student = userService.getCurrentUser(id);
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài học"));

        Enrollment enrollment = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), lesson.getCourse().getId())
                .orElseThrow(() -> new BadRequestException("Bạn chưa đăng ký khóa học chứa bài học này"));

        LessonProgress progress = lessonProgressRepository.findByEnrollmentIdAndLessonId(enrollment.getId(), lessonId)
                .orElseGet(() -> LessonProgress.builder()
                        .enrollment(enrollment)
                        .lesson(lesson)
                        .build());

        progress.setIsCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        progress.setLastAccessedAt(LocalDateTime.now());
        lessonProgressRepository.save(progress);

        updateProgress(enrollment);
        NotificationsResponse en = new NotificationsResponse();
        en.setMessage("Đánh dấu bài học '" + lesson.getTitle() + "' đã hoàn thành");
        en.setType("LESSON_COMPLETED");
        en.setTargetUrl(null);
        en.setIsRead(false);
        en.setUserId(student.getId());
        createNotification(student, en.getMessage(), en.getType(), en.getTargetUrl());
        return LessonProgressResponse.builder()
                .lessonId(lesson.getLessonId())
                .title(lesson.getTitle())
                .isCompleted(progress.getIsCompleted())
                .completedAt(progress.getCompletedAt())
                .build();
    }

    private void updateProgress(Enrollment enrollment) {
        long total = lessonProgressRepository.findAll().stream()
                .filter(lp -> lp.getEnrollment().getId().equals(enrollment.getId()))
                .count();
        long completed = lessonProgressRepository.findAll().stream()
                .filter(lp -> lp.getEnrollment().getId().equals(enrollment.getId()) && lp.getIsCompleted())
                .count();

        if (total == 0) return;

        BigDecimal progress = BigDecimal.valueOf(completed)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        enrollment.setProgressPercentage(progress);

        if (progress.compareTo(BigDecimal.valueOf(100)) == 0) {
            enrollment.setStatus(StatusEnrollment.COMPLETED);
            enrollment.setCompletionDate(LocalDateTime.now());
        }

        enrollmentRepository.save(enrollment);
    }

    private EnrollmentResponse mapToDto(Enrollment enrollment) {
        Course course = enrollment.getCourse();
        User teacher = course.getTeacher();

        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .progressPercentage(enrollment.getProgressPercentage())
                .completionDate(enrollment.getCompletionDate())
                .course(
                        CourseResponse.builder()
                                .id(course.getId())
                                .title(course.getTitle())
                                .teacher(
                                        UserResponse.builder()
                                                .id(teacher.getId())
                                                .fullName(teacher.getFullName())
                                                .build()
                                )
                                .build()
                )
                .build();
    }
}
