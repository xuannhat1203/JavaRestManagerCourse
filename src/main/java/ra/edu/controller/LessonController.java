package ra.edu.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ra.edu.model.dto.response.APIResponse;
import ra.edu.model.dto.response.LessonResponse;
import ra.edu.model.entity.Lesson;
import ra.edu.security.principal.UserPrincipal;
import ra.edu.service.interfacePack.LessonService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {
    @Autowired
    private LessonService lessonService;
    @GetMapping
    public ResponseEntity<APIResponse<List<LessonResponse>>> getAllLessons(
            @RequestParam(required = false) Long courseId) {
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
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<LessonResponse>> getLessonDetail(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) auth.getPrincipal();
        LessonResponse lesson = lessonService.getPublishedLessonDetail(id, userPrincipal.getId());
        return ResponseEntity.ok(
                new APIResponse<>(
                        true,
                        "Lấy chi tiết khóa học",
                        lesson,
                        HttpStatus.OK,
                        LocalDateTime.now().toString()
                )
        );
    }
    @PutMapping("/{lessonId}/publish")
    public ResponseEntity<APIResponse<Void>> updateLessonStatus(
            @PathVariable Long lessonId,
            @RequestParam boolean status) {
        lessonService.updateLessonPublishStatus(lessonId, status);
        return ResponseEntity.ok(
                new APIResponse<>(
                        true,
                        "Cập nhật trạng thái bài học thành công",
                        null,
                        HttpStatus.OK,
                        LocalDateTime.now().toString()
                )
        );
    }

    @DeleteMapping("{lessonId}")
    public ResponseEntity<APIResponse<Void>> deleteLesson(@PathVariable Long lessonId) {
        lessonService.deleteLesson(lessonId);
        return ResponseEntity.ok(
                new APIResponse<>(
                        true,
                        "Xóa khóa học thành công",
                        null,
                        HttpStatus.OK,
                        LocalDateTime.now().toString()
                )
        );
    }
    @PutMapping("/{lessonId}")
    public ResponseEntity<APIResponse<LessonResponse>> updateLesson(
            @PathVariable Long lessonId,
            @RequestBody LessonResponse lesson) {
        LessonResponse updatedLesson = lessonService.updateLesson(lessonId, lesson);
        return ResponseEntity.ok(
                new APIResponse<>(
                        true,
                        "Cập nhật bài học thành công",
                        updatedLesson,
                        HttpStatus.OK,
                        LocalDateTime.now().toString()
                )
        );
    }

}
