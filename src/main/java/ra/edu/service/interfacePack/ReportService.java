package ra.edu.service.interfacePack;

import ra.edu.model.dto.response.CourseOverviewResponse;
import ra.edu.model.dto.response.StudentCourseProgressResponse;

import java.util.List;

public interface ReportService {
    List<StudentCourseProgressResponse> getStudentProgress(Long userId);
    void deleteReport(Long id);
    List<CourseOverviewResponse> getOverviewByTeacher(Long teacherId);
}
