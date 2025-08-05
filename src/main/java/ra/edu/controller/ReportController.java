package ra.edu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.response.APIResponse;
import ra.edu.model.dto.response.CourseDetailResponse;
import ra.edu.model.dto.response.CourseOverviewResponse;
import ra.edu.model.dto.response.StudentCourseProgressResponse;
import ra.edu.service.interfacePack.CourseService;
import ra.edu.service.interfacePack.ReportService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    @Autowired
    private CourseService courseService;
    @Autowired
    private ReportService reportService;
    @GetMapping("/top_courses")
    public ResponseEntity<APIResponse<List<CourseDetailResponse>>> getTopCoursesByRegistered() {
        List<CourseDetailResponse> topCourses = courseService.getTop3CourseByRegisted();
        APIResponse<List<CourseDetailResponse>> response = new APIResponse<>(
                true,
                "Top 3 courses by registered users retrieved successfully",
                topCourses,
                HttpStatus.OK,
                LocalDateTime.now().toString()
        );
        return ResponseEntity.ok(response);
    }
    @GetMapping("/student_progress/{userId}")
    public ResponseEntity<APIResponse<List<StudentCourseProgressResponse>>> getStudentProgress(@PathVariable Long userId) {
        List<StudentCourseProgressResponse> studentProgress = reportService.getStudentProgress(userId);
        APIResponse<List<StudentCourseProgressResponse>> response = new APIResponse<>(
                true,
                "Student progress retrieved successfully",
                studentProgress,
                HttpStatus.OK,
                LocalDateTime.now().toString()
        );
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteReport(@PathVariable Long id) {
        reportService.deleteReport(id);
        return ResponseEntity.ok(new APIResponse<>(true, "Delete report successfully!", null, HttpStatus.OK, LocalDateTime.now().toString()));
    }
    @GetMapping("/teacher_courses_overview/{teacherId}")
    public ResponseEntity<APIResponse<List<CourseOverviewResponse>>> getOverviewByTeacher(@PathVariable Long teacherId) {
        List<CourseOverviewResponse> overview = reportService.getOverviewByTeacher(teacherId);
        APIResponse<List<CourseOverviewResponse>> response = new APIResponse<>(
                true,
                "Teacher course overview retrieved successfully",
                overview,
                HttpStatus.OK,
                LocalDateTime.now().toString()
        );
        return ResponseEntity.ok(response);
    }
}
