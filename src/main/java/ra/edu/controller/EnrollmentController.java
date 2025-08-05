package ra.edu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.response.*;
import ra.edu.model.entity.Enrollment;
import ra.edu.model.entity.LessonProgress;
import ra.edu.repository.CourseRepository;
import ra.edu.security.principal.UserPrincipal;
import ra.edu.service.impl.CourseServiceImp;
import ra.edu.service.interfacePack.EnrollmentService;
import ra.edu.service.interfacePack.UserService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {
    @Autowired
    private EnrollmentService enrollmentService;
    @Autowired
    private CourseServiceImp courseService;
    // 1. Đăng ký khóa học
    @PostMapping
    public ResponseEntity<APIResponse<EnrollmentResponse>> registerUserToCourse(@RequestParam Long courseId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new APIResponse<>(false, "Chưa đăng nhập", null, HttpStatus.UNAUTHORIZED, LocalDateTime.now().toString()));
        }

        Long userId = ((UserPrincipal) auth.getPrincipal()).getId();
        EnrollmentResponse enrollment = enrollmentService.enrollCourse(courseId, userId);

        return ResponseEntity.ok(
                new APIResponse<>(true, "Đăng ký khóa học thành công", enrollment, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }

    // 2. Lấy tiến độ học tập theo khóa học
    @GetMapping("/{courseId}")
    public ResponseEntity<APIResponse<List<LessonProgressResponse>>> getLessonProgressByCourse(
            @PathVariable("courseId") Long courseId
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new APIResponse<>(false, "Chưa đăng nhập", null, HttpStatus.UNAUTHORIZED, LocalDateTime.now().toString()));
        }

        Long userId = ((UserPrincipal) auth.getPrincipal()).getId();
        List<LessonProgressResponse> progresses = enrollmentService.getLessonProgressByCourse(courseId, userId);

        return ResponseEntity.ok(
                new APIResponse<>(true, "Lấy tiến độ học tập thành công", progresses, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }


    // 3. Đánh dấu hoàn thành một bài học
    @PutMapping("/{lessonId}/complete_lesson")
    public ResponseEntity<APIResponse<LessonProgressResponse>> changeLessonProgressToComplete(
            @PathVariable("lessonId") Long lessonId
    ) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new APIResponse<>(false, "Chưa đăng nhập", null, HttpStatus.UNAUTHORIZED, LocalDateTime.now().toString()));
        }

        Long userId = ((UserPrincipal) auth.getPrincipal()).getId();
        LessonProgressResponse updatedProgress = enrollmentService.markLessonCompleted(lessonId, userId);

        return ResponseEntity.ok(
                new APIResponse<>(true, "Cập nhật tiến độ bài học thành công", updatedProgress, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
    @GetMapping
    public ResponseEntity<APIResponse<List<CourseDetailResponse>>> getAllEnrollments() {

        List<CourseDetailResponse> courses = courseService.userHaveRegister();
        return ResponseEntity.ok(
                new APIResponse<>(true, "Lấy danh sách khóa học đã đăng ký thành công", courses, HttpStatus.OK, LocalDateTime.now().toString())
        );
    }
}
