package ra.edu.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.request.CourseRequest;
import ra.edu.model.dto.request.LessonRequest;
import ra.edu.model.dto.request.ReviewRequest;
import ra.edu.model.dto.response.APIResponse;
import ra.edu.model.dto.response.CourseDetailResponse;
import ra.edu.model.dto.response.LessonResponse;
import ra.edu.model.dto.response.ReviewResponse;
import ra.edu.model.entity.Course;
import ra.edu.model.entity.Lesson;
import ra.edu.security.principal.UserPrincipal;
import ra.edu.service.interfacePack.CourseService;
import ra.edu.service.interfacePack.LessonService;
import ra.edu.service.interfacePack.ReviewService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    @Autowired
    private CourseService courseService;
    @Autowired
    private LessonService lessonService;
    @Autowired
    private ReviewService reviewService;
    @GetMapping
    public ResponseEntity<APIResponse<List<CourseDetailResponse>>> getAllCourses(
            @RequestParam(value = "status", required = false) String status) {

        List<CourseDetailResponse> courses = courseService.findAll(status);

        return ResponseEntity.ok(
                new APIResponse<>(
                        true,
                        "Lấy danh sách khóa học thành công",
                        courses,
                        HttpStatus.OK,
                        LocalDateTime.now().toString()
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<CourseDetailResponse>> getCourseById(@PathVariable Long id) {
        CourseDetailResponse course = courseService.findById(id);
        return ResponseEntity.ok(
                new APIResponse<>(
                        true,
                        "Lấy khóa học thống tin",
                        course,
                        HttpStatus.OK,
                        LocalDateTime.now().toString()
                )
        );
    }
    @PostMapping
    public ResponseEntity<APIResponse<Course>> createCourse(@RequestBody @Valid CourseRequest request) {
        Course course = courseService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new APIResponse<>(true, "Tạo khóa học thành công", course, HttpStatus.CREATED, LocalDateTime.now().toString())
        );
    }
    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<CourseDetailResponse>> updateCourse(@PathVariable Long id, @RequestBody @Valid CourseRequest request) {
        CourseDetailResponse updatedCourse = courseService.update(id, request);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Cập nhật khóa học thành công", updatedCourse, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<APIResponse<Void>> updateCourseStatus(@PathVariable Long id, @RequestParam String status) {
        courseService.updateStatus(id, status);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Cập nhật trạng thái khóa học thành công", null, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Xóa khóa học thông cong", null, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @GetMapping("/search")
    public ResponseEntity<APIResponse<List<CourseDetailResponse>>> searchCourses(@RequestParam String keyword) {
        List<CourseDetailResponse> courses = courseService.findAllCourseByDescription(keyword);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Tìm kiếm khóa học thông cong", courses, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @GetMapping("teacher/{teacherId}")
    public ResponseEntity<APIResponse<List<CourseDetailResponse>>> findByTeacher(@PathVariable Long teacherId) {
        List<CourseDetailResponse> courses = courseService.finAllCourseByTeacher(teacherId);
        return ResponseEntity.ok(
                new APIResponse<>(true, "Tìm kiếm khóa học thông cong", courses, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @GetMapping("/{courseId}/lessons")
    public ResponseEntity<APIResponse<List<LessonResponse>>> getAllLessons(
            @PathVariable(required = false) Long courseId) {
        List<LessonResponse> lessons = lessonService.getPublishedLessonsByCourse(courseId);
        return ResponseEntity.ok(
                new APIResponse<>(
                        true,
                        "Lấy danh sách khóa học thành công",
                        lessons,
                        HttpStatus.OK,
                        LocalDateTime.now().toString()
                )
        );
    }
    @PostMapping("/{courseId}/lessons")
    public ResponseEntity<APIResponse<LessonResponse>> createLesson(@PathVariable Long courseId, @RequestBody @Valid LessonResponse lesson) {
        LessonResponse newLesson = lessonService.addLessonToCourse(courseId, lesson);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new APIResponse<>(true, "Tạo bài hoc thanh cong", newLesson, HttpStatus.CREATED, LocalDateTime.now().toString())
        );
    }
    @GetMapping("/status")
    public ResponseEntity<APIResponse<List<CourseDetailResponse>>> getUserRegisteredCourses(@RequestParam(required = false) String status) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<CourseDetailResponse> courses = courseService.findAllByStatus(status, userPrincipal.getId());
        return ResponseEntity.ok(
                new APIResponse<>(true, "Lay danh sach khoa hoc da dang ky thanh cong", courses, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @GetMapping("/{courseId}/reviews")
    public ResponseEntity<APIResponse<List<ReviewResponse>>> getReviewsByCourseId(@PathVariable Long courseId) {
        List<ReviewResponse> reviews = reviewService.getReviewsByCourseId(courseId);
        return ResponseEntity.ok(new APIResponse<>(true, "Lay danh sach binh luan thanh cong", reviews, HttpStatus.OK, LocalDateTime.now().toString()));
    }
    @PostMapping("/reviews")
    public ResponseEntity<APIResponse<Void>> createReview(@RequestBody @Valid ReviewRequest review) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        reviewService.submitReview(userPrincipal.getId(), review);
        return ResponseEntity.status(HttpStatus.CREATED).body(new APIResponse<>(true, "Tao binh luan thanh cong", null, HttpStatus.CREATED, LocalDateTime.now().toString()));
    }
}
