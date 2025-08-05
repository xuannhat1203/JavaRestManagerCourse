package ra.edu.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import ra.edu.model.dto.response.LessonResponse;
import ra.edu.model.entity.*;
import ra.edu.model.entity.enumFolder.RoleName;
import ra.edu.repository.*;
import ra.edu.service.interfacePack.LessonService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LessonServiceImpl implements LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    private LessonResponse mapToLessonResponse(Lesson lesson) {
        LessonResponse dto = new LessonResponse();
        dto.setLessonId(lesson.getLessonId());
        dto.setCourseId(lesson.getCourse().getId());
        dto.setTitle(lesson.getTitle());
        dto.setContentUrl(lesson.getContentUrl());
        dto.setTextContent(lesson.getTextContent());
        dto.setOrderIndex(lesson.getOrderIndex());
        dto.setIsPublished(lesson.getIsPublished());
        dto.setCreatedAt(lesson.getCreatedAt());
        dto.setUpdatedAt(lesson.getUpdatedAt());
        return dto;
    }


    @Override
    public List<LessonResponse> getPublishedLessonsByCourse(Long courseId) {
        try {
            return lessonRepository.findAll().stream()
                    .filter(lesson -> lesson.getCourse().getId().equals(courseId) && lesson.getIsPublished()).map(this::mapToLessonResponse)
                    .collect(Collectors.toList());
        }catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Khóa học không tồn tại");
        }catch (Exception e) {
            throw new RuntimeException("Lỗi khi lấy danh sách bài học: " + e.getMessage());
        }
    }

    @Override
    public LessonResponse getPublishedLessonDetail(Long lessonId, Long userId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Bài học không tồn tại"));

        if (!lesson.getIsPublished()) {
            throw new IllegalArgumentException("Bài học chưa được công khai");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        // Nếu là ADMIN hoặc TEACHER thì cho truy cập luôn
        if (user.getRole() == RoleName.ADMIN || user.getRole() == RoleName.TEACHER) {
            return mapToLessonResponse(lesson);
        }

        // Kiểm tra xem sinh viên đã đăng ký khóa học này chưa
        Enrollment enrollment = enrollmentRepository
                .findByStudentIdAndCourseId(userId, lesson.getCourse().getId())
                .orElseThrow(() -> new IllegalArgumentException("Sinh viên chưa đăng ký khóa học chứa bài học này"));

        // Kiểm tra LessonProgress
        LessonProgress lessonProgress = lessonProgressRepository.findByLessonIdAndUserId(lessonId, userId);
        if (lessonProgress == null) {
            LessonProgress newLessonProgress = new LessonProgress();
            newLessonProgress.setEnrollment(enrollment);
            newLessonProgress.setLesson(lesson);
            newLessonProgress.setLastAccessedAt(LocalDateTime.now());
            newLessonProgress.setIsCompleted(false);
            newLessonProgress.setCompletedAt(null); // đúng logic
            lessonProgressRepository.save(newLessonProgress);
        } else {
            lessonProgress.setLastAccessedAt(LocalDateTime.now());
            lessonProgressRepository.save(lessonProgress);
        }

        return mapToLessonResponse(lesson);
    }


    @Override
    public LessonResponse addLessonToCourse(Long courseId, LessonResponse lesson) {
        try {
            Course course = courseRepository.findById(courseId).orElseThrow(() -> new IllegalArgumentException("Khóa học không tồn tại"));
            Lesson newLesson = new Lesson();
            newLesson.setTitle(lesson.getTitle());
            newLesson.setCourse(course);
            newLesson.setContentUrl(lesson.getContentUrl());
            newLesson.setTextContent(lesson.getTextContent());
            newLesson.setOrderIndex(lesson.getOrderIndex());
            newLesson.setIsPublished(lesson.getIsPublished());
            newLesson.setCreatedAt(LocalDateTime.now());
            newLesson.setUpdatedAt(LocalDateTime.now());
            Lesson savedLesson = lessonRepository.save(newLesson);
            return mapToLessonResponse(savedLesson);

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi thêm bài học: " + e.getMessage());
        }
    }
    @Override
    public LessonResponse updateLesson(Long lessonId, LessonResponse lesson) {
        try {
            Lesson existingLesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new IllegalArgumentException("Bài học không tồn tại"));
            existingLesson.setTitle(lesson.getTitle());
            existingLesson.setCourse(courseRepository.findById(lesson.getCourseId()).orElseThrow(() -> new IllegalArgumentException("Khóa học không tồn tại")));
            existingLesson.setContentUrl(lesson.getContentUrl());
            existingLesson.setTextContent(lesson.getTextContent());
            existingLesson.setOrderIndex(lesson.getOrderIndex());
            existingLesson.setUpdatedAt(LocalDateTime.now());
            Lesson updatedLesson = lessonRepository.save(existingLesson);
            return mapToLessonResponse(updatedLesson);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi cập nhật bài học: " + e.getMessage());
        }
    }

    @Override
    public void updateLessonPublishStatus(Long lessonId, boolean isPublished) {
        try {
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new IllegalArgumentException("Bài học không tồn tại"));
            lesson.setIsPublished(isPublished);
            lesson.setUpdatedAt(LocalDateTime.now());
            lessonRepository.save(lesson);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi cập nhật trạng thái bài học: " + e.getMessage());
        }
    }

    @Override
    public void deleteLesson(Long lessonId) {
        try {
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new IllegalArgumentException("Bài học không tồn tại với ID: " + lessonId));

            lessonRepository.delete(lesson);

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(e.getMessage());

        } catch (DataIntegrityViolationException e) {
            throw new RuntimeException("Không thể xóa bài học vì đang được liên kết với dữ liệu khác (ví dụ: tiến độ học của học viên)");

        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi xóa bài học: " + e.getMessage());
        }
    }

}