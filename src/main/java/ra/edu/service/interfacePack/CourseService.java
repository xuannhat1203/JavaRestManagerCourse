package ra.edu.service.interfacePack;

import ra.edu.model.dto.request.CourseRequest;
import ra.edu.model.dto.response.CourseDetailResponse;
import ra.edu.model.entity.Course;

import java.util.List;

public interface CourseService {
    List<CourseDetailResponse> findAll(String status);
    List<CourseDetailResponse> findAllByStatus(String status, Long userId);
    CourseDetailResponse findById(Long id);
    Course save(CourseRequest request);
    CourseDetailResponse update(Long id, CourseRequest request);
    void updateStatus(Long id, String status);
    void deleteCourse(Long id);
    List<CourseDetailResponse> findAllCourseByDescription(String description);
    List<CourseDetailResponse> finAllCourseByTeacher(Long teacherId);
    List<CourseDetailResponse> userHaveRegister();
    List<CourseDetailResponse> getTop3CourseByRegisted();
}