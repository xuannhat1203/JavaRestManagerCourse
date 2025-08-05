package ra.edu.service.impl;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ra.edu.model.dto.request.CourseRequest;
import ra.edu.model.dto.response.CourseDetailResponse;
import ra.edu.model.dto.response.LessonResponse;
import ra.edu.model.entity.*;
import ra.edu.model.entity.enumFolder.RoleName;
import ra.edu.model.entity.enumFolder.Status;
import ra.edu.repository.*;
import ra.edu.service.interfacePack.CourseService;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
public class CourseServiceImp implements CourseService {
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private LessonRepository lessonRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Override
    public List<CourseDetailResponse> findAll(String status) {
        List<Course> courseList = courseRepository.findAll();

        try {
            if (status != null && !status.isBlank()) {
                Status statusEnum = Status.valueOf(status.toUpperCase());
                courseList = courseList.stream()
                        .filter(course -> course.getStatus() == statusEnum)
                        .toList();
            }

            return courseList.stream()
                    .map(course -> {
                        CourseDetailResponse dto = new CourseDetailResponse();
                        dto.setCourseId(course.getId());
                        dto.setTitle(course.getTitle());
                        dto.setDescription(course.getDescription());
                        dto.setTeacherName(course.getTeacher().getFullName());
                        dto.setPrice(course.getPrice());
                        dto.setDurationHours(course.getDurationHours());
                        dto.setStatus(course.getStatus());
                        dto.setCreatedAt(course.getCreatedAt());
                        dto.setUpdatedAt(course.getUpdatedAt());
                        dto.setLessons(null);
                        return dto;
                    })
                    .toList();

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ. Các giá trị hợp lệ: DRAFT, PUBLISHED, ARCHIVED.");
        } catch (Exception e) {
            throw new RuntimeException("Lỗi không xác định: " + e.getMessage());
        }
    }

    @Override
    public List<CourseDetailResponse> findAllByStatus(String status, Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        List<Course> courseList;
        if (user.getRole() == RoleName.ADMIN) {
            courseList = courseRepository.findAll();
        } else {
            if (status != null && !status.isBlank()) {
                try {
                    Status statusEnum = Status.valueOf(status.toUpperCase());
                    courseList = courseRepository.findAll().stream()
                            .filter(course -> course.getStatus() == statusEnum)
                            .toList();
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Trạng thái không hợp lệ. Các giá trị hợp lệ: DRAFT, PUBLISHED, ARCHIVED.");
                }
            } else {
                courseList = courseRepository.findAll().stream()
                        .filter(course -> course.getStatus() == Status.PUBLISHED)
                        .toList();
            }
        }

        return courseList.stream()
                .map(course -> {
                    CourseDetailResponse dto = new CourseDetailResponse();
                    dto.setCourseId(course.getId());
                    dto.setTitle(course.getTitle());
                    dto.setDescription(course.getDescription());
                    dto.setTeacherName(course.getTeacher().getFullName());
                    dto.setPrice(course.getPrice());
                    dto.setDurationHours(course.getDurationHours());
                    dto.setStatus(course.getStatus());
                    dto.setCreatedAt(course.getCreatedAt());
                    dto.setUpdatedAt(course.getUpdatedAt());
                    dto.setLessons(null);
                    return dto;
                })
                .toList();
    }



    @Override
    public CourseDetailResponse findById(Long id) {
        Course course = courseRepository.findAll().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa học với ID: " + id));
        List<LessonResponse> lessons = lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getCourse().getId().equals(id))
                .map(lesson -> {
                    LessonResponse lessonResponse = new LessonResponse();
                    lessonResponse.setTitle(lesson.getTitle());
                    lessonResponse.setContentUrl(lesson.getContentUrl());
                    lessonResponse.setTextContent(lesson.getTextContent());
                    lessonResponse.setOrderIndex(lesson.getOrderIndex());
                    return lessonResponse;
                })
                .toList();
        CourseDetailResponse courseFind = new CourseDetailResponse();
        courseFind.setCourseId(course.getId());
        courseFind.setTitle(course.getTitle());
        courseFind.setDescription(course.getDescription());
        courseFind.setTeacherName(course.getTeacher().getFullName());
        courseFind.setPrice(course.getPrice());
        courseFind.setDurationHours(course.getDurationHours());
        courseFind.setStatus(course.getStatus());
        courseFind.setCreatedAt(course.getCreatedAt());
        courseFind.setUpdatedAt(course.getUpdatedAt());
        courseFind.setLessons(lessons);
        return courseFind;
    }

    @Override
    public Course save(CourseRequest request) {
        User teacher = userRepository.findByIdAndRole(request.getTeacherId(), RoleName.TEACHER)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên hợp lệ"));
        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setTeacher(teacher);
        course.setPrice(request.getPrice());
        course.setDurationHours(request.getDurationHours());
        course.setStatus(Status.DRAFT);

        return courseRepository.save(course);
    }

    @Override
    public CourseDetailResponse update(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa học"));

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDurationHours(request.getDurationHours());

        if (!course.getTeacher().getId().equals(request.getTeacherId())) {
            User teacher = userRepository.findByIdAndRole(request.getTeacherId(), RoleName.TEACHER)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy giảng viên hợp lệ"));
            course.setTeacher(teacher);
        }

        Course saved = courseRepository.save(course);
        return mapToCourseResponse(saved);
    }


    @Override
    public void updateStatus(Long id, String status) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa học"));

        try {
            Status newStatus = Status.valueOf(status.toUpperCase());
            course.setStatus(newStatus);
            courseRepository.save(course);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ: DRAFT, PUBLISHED, ARCHIVED");
        }
    }

    @Override
    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khóa học với ID: " + id));

        if (!lessonRepository.findLessonsByCourseId(id).isEmpty()) {
            throw new IllegalArgumentException("Không thể xóa khóa học có chứa bài học.");
        }

        if (!enrollmentRepository.findByCourseId(id).isEmpty()) {
            throw new IllegalArgumentException("Không thể xóa khóa học có người đã đăng ký.");
        }

        if (!lessonProgressRepository.findByLessonCourseId(id).isEmpty()) {
            throw new IllegalArgumentException("Không thể xóa khóa học có tiến độ học.");
        }

        if (!reviewRepository.findByCourseId(id).isEmpty()) {
            throw new IllegalArgumentException("Không thể xóa khóa học đã được đánh giá. Hãy ẩn khóa học thay vì xóa.");
        }
        courseRepository.delete(course);
    }
    public String removeDiacritics(String input) {
        if (input == null) return "";
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", "");
    }
    @Override
    public List<CourseDetailResponse> findAllCourseByDescription(String keyword) {
        if (keyword.isBlank()) {
            return courseRepository.findAll().stream()
                    .map(this::mapToCourseResponse)
                    .toList();
        }

        String normalizedKeyword = removeDiacritics(keyword.toLowerCase());

        return courseRepository.findAll().stream()
                .filter(course -> {
                    String description = course.getDescription();
                    if (description == null) return false;

                    String normalizedDescription = removeDiacritics(description.toLowerCase());
                    return normalizedDescription.contains(normalizedKeyword);
                })
                .map(this::mapToCourseResponse)
                .toList();
    }



    @Override
    public List<CourseDetailResponse> finAllCourseByTeacher(Long teacherId) {
        return courseRepository.findAll().stream()
                .filter(course -> course.getTeacher().getId().equals(teacherId)).map(this::mapToCourseResponse)
                .collect(toList());
    }

    @Override
    public List<CourseDetailResponse> userHaveRegister() {
        List<Course> courses;
        List<Enrollment> enrollments = enrollmentRepository.findAll();
        courses = enrollments.stream()
                .map(Enrollment::getCourse)
                .toList();
        return courses.stream()
                .map(this::mapToCourseResponse)
                .collect(toList());
    }

    @Override
    public List<CourseDetailResponse> getTop3CourseByRegisted() {
        Map<Long, Long> courseIdCountMap = enrollmentRepository.findAll().stream()
                .collect(Collectors.groupingBy(e -> e.getCourse().getId(), Collectors.counting()));

        List<Long> top3CourseIds = courseIdCountMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();
        List<Course> top3Courses = courseRepository.findAllById(top3CourseIds);

        return top3Courses.stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }


    public CourseDetailResponse mapToCourseResponse(Course course) {
        CourseDetailResponse dto = new CourseDetailResponse();
        dto.setCourseId(course.getId());
        dto.setTitle(course.getTitle());
        dto.setDescription(course.getDescription());
        dto.setPrice(course.getPrice());
        dto.setDurationHours(course.getDurationHours());
        dto.setStatus(course.getStatus());
        dto.setCreatedAt(course.getCreatedAt());
        dto.setTeacherName(course.getTeacher().getFullName());
        return dto;
    }
}