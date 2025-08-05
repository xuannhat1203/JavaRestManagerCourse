use project_java_rest;
USE project_java_rest;

INSERT INTO users (user_id, username, email, full_name, role, password_hash, created_at, is_active, updated_at)
VALUES (1, 'craig65', 'craig65@example.net', 'Craig Williams', 'STUDENT', 'hashed_password', '2022-05-24 03:11:23',
        true, '2022-05-24 03:11:23'),
       (2, 'thomasbrown', 'thomasbrown@example.com', 'Thomas Brown', 'ADMIN', 'hashed_password', '2017-11-09 07:33:13',
        true, '2017-11-09 07:33:13'),
       (3, 'julia.green', 'julia.green@example.org', 'Julia Green', 'STUDENT', 'hashed_password', '2020-03-13 13:21:54',
        true, '2020-03-13 13:21:54'),
       (4, 'michelle92', 'michelle92@example.com', 'Michelle Rodriguez', 'STUDENT', 'hashed_password',
        '2020-01-02 01:35:41', true, '2020-01-02 01:35:41'),
       (5, 'kennedy.james', 'kennedy.james@example.net', 'James Kennedy', 'STUDENT', 'hashed_password',
        '2024-03-30 17:23:42', true, '2024-03-30 17:23:42'),
       (6, 'brucelee', 'brucelee@example.com', 'Bruce Lee', 'STUDENT', 'hashed_password', '2020-08-01 19:41:12', true,
        '2020-08-01 19:41:12'),
       (7, 'cassandra.hill', 'cassandra.hill@example.org', 'Cassandra Hill', 'STUDENT', 'hashed_password',
        '2018-10-18 12:00:03', true, '2018-10-18 12:00:03'),
       (8, 'andrew.miller', 'andrew.miller@example.org', 'Andrew Miller', 'STUDENT', 'hashed_password',
        '2021-06-20 06:43:55', true, '2021-06-20 06:43:55'),
       (9, 'ashleythomas', 'ashleythomas@example.com', 'Ashley Thomas', 'TEACHER', 'hashed_password',
        '2019-04-10 15:22:11', true, '2019-04-10 15:22:11'),
       (10, 'danielyoung', 'danielyoung@example.net', 'Daniel Young', 'TEACHER', 'hashed_password',
        '2023-09-11 09:58:36', true, '2023-09-11 09:58:36');
INSERT INTO courses (course_id, title, description, teacher_id, price, duration_hours, status, created_at, updated_at)
VALUES (1, 'Spring Boot Cơ bản', 'Khóa học nhập môn Spring Boot dành cho người mới bắt đầu.', 9, 299000.00, 20,
        'PUBLISHED', '2023-02-01 08:00:00', '2023-02-01 08:00:00'),
       (2, 'Java Nâng cao', 'Học cách sử dụng Java cho các dự án lớn và kỹ thuật cao.', 10, 399000.00, 25, 'PUBLISHED',
        '2023-03-10 10:15:00', '2023-03-10 10:15:00'),
       (3, 'SQL & Cơ sở dữ liệu', 'Thành thạo truy vấn SQL và thiết kế database chuyên nghiệp.', 9, 249000.00, 15,
        'PUBLISHED', '2023-04-05 09:30:00', '2023-04-05 09:30:00'),
       (4, 'RESTful API với Spring', 'Thiết kế và xây dựng REST API chuyên nghiệp với Spring Boot.', 9, 350000.00, 18,
        'PUBLISHED', '2023-05-20 11:00:00', '2023-05-20 11:00:00'),
       (5, 'Lập trình Web với Thymeleaf', 'Xây dựng giao diện web động sử dụng Spring và Thymeleaf.', 10, 199000.00, 12,
        'DRAFT', '2023-06-01 14:45:00', '2023-06-01 14:45:00'),
       (6, 'Bảo mật Web với Spring Security', 'Tăng cường bảo mật ứng dụng web với Spring Security.', 10, 450000.00, 20,
        'DRAFT', '2023-06-15 16:30:00', '2023-06-15 16:30:00'),
       (7, 'Docker cho Developer', 'Sử dụng Docker để deploy và quản lý ứng dụng.', 9, 299000.00, 10, 'PUBLISHED',
        '2023-07-01 13:00:00', '2023-07-01 13:00:00'),
       (8, 'Kubernetes Cơ bản', 'Giới thiệu về quản lý container với Kubernetes.', 10, 399000.00, 18, 'DRAFT',
        '2023-07-20 09:10:00', '2023-07-20 09:10:00'),
       (9, 'Thiết kế hệ thống', 'Kiến thức cơ bản về design system cho backend engineer.', 10, 499000.00, 22,
        'ARCHIVED', '2023-08-01 17:25:00', '2023-08-01 17:25:00'),
       (10, 'Microservices với Spring Cloud', 'Xây dựng hệ thống microservices sử dụng Spring Cloud.', 9, 550000.00, 28,
        'PUBLISHED', '2023-08-10 08:20:00', '2023-08-10 08:20:00');
INSERT INTO enrollments (enrollment_id, student_id, course_id, enrollment_date, status, completion_date,
                         progress_percentage)
VALUES (1, 1, 1, '2023-09-01 08:00:00', 'ENROLLED', '2023-10-01 08:00:00', 100.00),
       (2, 4, 2, '2023-09-05 10:30:00', 'ENROLLED', NULL, 50.00),
       (3, 6, 3, '2023-09-10 14:20:00', 'DROPPED', NULL, 20.00),
       (4, 7, 4, '2023-09-12 16:45:00', 'ENROLLED', NULL, 60.00),
       (5, 8, 5, '2023-09-15 09:15:00', 'COMPLETED', '2023-11-01 09:15:00', 100.00),
       (6, 10, 6, '2023-09-20 11:00:00', 'ENROLLED', NULL, 40.00),
       (7, 1, 7, '2023-09-25 13:00:00', 'COMPLETED', '2023-10-25 13:00:00', 100.00),
       (8, 4, 8, '2023-09-27 15:30:00', 'ENROLLED', NULL, 35.00),
       (9, 6, 9, '2023-09-30 17:00:00', 'ENROLLED', NULL, 10.00),
       (10, 7, 10, '2023-10-02 18:20:00', 'ENROLLED', NULL, 5.00);
INSERT INTO lessons (lesson_id, course_id, title, content_url, text_content, order_index, is_published, created_at,
                     updated_at)
VALUES (1, 1, 'Bài học 1 của khóa 1', 'https://example.com/videos/course1_lesson1.mp4',
        'Nội dung văn bản chi tiết cho bài học 1 thuộc khóa 1.', 1, true, '2024-06-01 10:00:00', '2024-06-02 10:00:00'),
       (2, 1, 'Bài học 2 của khóa 1', 'https://example.com/videos/course1_lesson2.mp4',
        'Nội dung văn bản chi tiết cho bài học 2 thuộc khóa 1.', 2, true, '2024-06-03 10:00:00', '2024-06-04 10:00:00'),
       (3, 1, 'Bài học 3 của khóa 1', 'https://example.com/videos/course1_lesson3.mp4',
        'Nội dung văn bản chi tiết cho bài học 3 thuộc khóa 1.', 3, false, '2024-06-05 10:00:00',
        '2024-06-06 10:00:00'),
       (4, 2, 'Bài học 1 của khóa 2', 'https://example.com/videos/course2_lesson1.mp4',
        'Nội dung văn bản chi tiết cho bài học 1 thuộc khóa 2.', 1, true, '2024-06-07 10:00:00', '2024-06-08 10:00:00'),
       (5, 2, 'Bài học 2 của khóa 2', 'https://example.com/videos/course2_lesson2.mp4',
        'Nội dung văn bản chi tiết cho bài học 2 thuộc khóa 2.', 2, true, '2024-06-09 10:00:00', '2024-06-10 10:00:00'),
       (6, 2, 'Bài học 3 của khóa 2', 'https://example.com/videos/course2_lesson3.mp4',
        'Nội dung văn bản chi tiết cho bài học 3 thuộc khóa 2.', 3, false, '2024-06-11 10:00:00',
        '2024-06-12 10:00:00');
-- Khóa học 3
INSERT INTO lessons (lesson_id, course_id, title, content_url, text_content, order_index, is_published, created_at,
                     updated_at)
VALUES (7, 3, 'Bài học 1 của khóa 3', 'https://example.com/videos/course3_lesson1.mp4',
        'Nội dung chi tiết cho bài học 1 - Khóa 3.', 1, true, '2024-06-13 10:00:00', '2024-06-14 10:00:00'),
       (8, 3, 'Bài học 2 của khóa 3', 'https://example.com/videos/course3_lesson2.mp4',
        'Nội dung chi tiết cho bài học 2 - Khóa 3.', 2, true, '2024-06-15 10:00:00', '2024-06-16 10:00:00'),
       (9, 3, 'Bài học 3 của khóa 3', 'https://example.com/videos/course3_lesson3.mp4',
        'Nội dung chi tiết cho bài học 3 - Khóa 3.', 3, false, '2024-06-17 10:00:00', '2024-06-18 10:00:00');

-- Khóa học 4
INSERT INTO lessons (lesson_id, course_id, title, content_url, text_content, order_index, is_published, created_at,
                     updated_at)
VALUES (10, 4, 'Bài học 1 của khóa 4', 'https://example.com/videos/course4_lesson1.mp4',
        'Nội dung chi tiết cho bài học 1 - Khóa 4.', 1, true, '2024-06-19 10:00:00', '2024-06-20 10:00:00'),
       (11, 4, 'Bài học 2 của khóa 4', 'https://example.com/videos/course4_lesson2.mp4',
        'Nội dung chi tiết cho bài học 2 - Khóa 4.', 2, true, '2024-06-21 10:00:00', '2024-06-22 10:00:00'),
       (12, 4, 'Bài học 3 của khóa 4', 'https://example.com/videos/course4_lesson3.mp4',
        'Nội dung chi tiết cho bài học 3 - Khóa 4.', 3, false, '2024-06-23 10:00:00', '2024-06-24 10:00:00');

-- Khóa học 5
INSERT INTO lessons (lesson_id, course_id, title, content_url, text_content, order_index, is_published, created_at,
                     updated_at)
VALUES (13, 5, 'Bài học 1 của khóa 5', 'https://example.com/videos/course5_lesson1.mp4',
        'Nội dung chi tiết cho bài học 1 - Khóa 5.', 1, true, '2024-06-25 10:00:00', '2024-06-26 10:00:00'),
       (14, 5, 'Bài học 2 của khóa 5', 'https://example.com/videos/course5_lesson2.mp4',
        'Nội dung chi tiết cho bài học 2 - Khóa 5.', 2, true, '2024-06-27 10:00:00', '2024-06-28 10:00:00'),
       (15, 5, 'Bài học 3 của khóa 5', 'https://example.com/videos/course5_lesson3.mp4',
        'Nội dung chi tiết cho bài học 3 - Khóa 5.', 3, false, '2024-06-29 10:00:00', '2024-06-30 10:00:00');
INSERT INTO lesson_progress
(progress_id, enrollment_id, lesson_id, is_completed, completed_at, last_accessed_at)
VALUES (1, 1, 1, TRUE, '2023-10-01 08:00:00', '2023-10-05 10:00:00'),
       (2, 1, 2, FALSE, NULL, '2023-10-04 09:00:00'),
       (3, 2, 3, TRUE, '2023-11-20 11:15:00', '2023-11-22 12:00:00'),
       (4, 3, 4, FALSE, NULL, '2023-09-12 16:45:00'),
       (5, 4, 5, TRUE, '2023-12-01 09:15:00', '2023-12-05 13:00:00'),
       (6, 5, 6, FALSE, NULL, '2023-12-10 11:00:00'),
       (7, 6, 7, TRUE, '2024-01-15 13:00:00', '2024-01-18 14:20:00'),
       (8, 7, 8, FALSE, NULL, '2024-02-02 15:30:00'),
       (9, 8, 9, TRUE, '2024-03-15 17:00:00', '2024-03-18 17:30:00'),
       (10, 9, 10, FALSE, NULL, '2024-04-01 18:00:00');
INSERT INTO notifications (user_id, message, type, target_url, is_read, created_at)
VALUES (1, 'Bạn đã đăng ký thành công khóa học Spring Boot Cơ bản.', 'ENROLLMENT', '/courses/1', FALSE,
        '2025-08-01 08:30:00'),
       (2, 'Khóa học Java Nâng cao đã được cập nhật.', 'COURSE_UPDATE', '/courses/2', FALSE, '2025-08-02 09:00:00'),
       (3, 'Bài học mới đã được thêm vào khóa ReactJS.', 'NEW_LESSON', '/courses/3/lessons', TRUE,
        '2025-08-03 10:00:00'),
       (4, 'Bạn đã hoàn thành bài học "Giới thiệu về Spring".', 'PROGRESS', '/courses/1/lessons/1', TRUE,
        '2025-08-04 11:00:00'),
       (5, 'Đánh giá khóa học thành công. Cảm ơn bạn!', 'REVIEW', '/courses/1/reviews', FALSE, '2025-08-04 12:30:00'),
       (1, 'Khóa học SQL Cơ bản đã được xuất bản.', 'COURSE_PUBLISHED', '/courses/5', FALSE, '2025-08-05 09:15:00'),
       (2, 'Bạn có 1 bài học chưa hoàn thành trong khóa Python.', 'REMINDER', '/courses/4/lessons/3', FALSE,
        '2025-08-05 10:45:00'),
       (3, 'Chào mừng bạn đến với hệ thống học trực tuyến!', 'WELCOME', '/', TRUE, '2025-08-01 07:00:00'),
       (4, 'Khóa học JavaScript sẽ bắt đầu vào ngày 10/08.', 'SCHEDULE', '/courses/6', FALSE, '2025-08-04 18:00:00'),
       (5, 'Bạn đã đạt 100% tiến độ trong khóa học!', 'COMPLETION', '/courses/1/progress', TRUE, '2025-08-03 16:00:00');
INSERT INTO reviews (course_id, student_id, rating, comment, created_at, updated_at)
VALUES (1, 1, 5, 'Khóa học rất hữu ích, giảng viên dạy dễ hiểu.', '2025-08-01 08:30:00', '2025-08-01 08:30:00'),
       (2, 2, 4, 'Nội dung tốt, nhưng còn thiếu bài tập thực hành.', '2025-08-01 09:00:00', '2025-08-01 09:00:00'),
       (3, 3, 5, 'Giảng viên nhiệt tình, nội dung chi tiết.', '2025-08-01 10:15:00', '2025-08-01 10:15:00'),
       (4, 4, 3, 'Khóa học ổn, nhưng video hơi dài dòng.', '2025-08-02 11:00:00', '2025-08-02 11:00:00'),
       (5, 5, 2, 'Khóa học không phù hợp với người mới.', '2025-08-02 14:30:00', '2025-08-02 14:30:00'),
       (1, 2, 4, 'Tổng quan rất ổn, nhưng nên bổ sung quiz.', '2025-08-03 08:45:00', '2025-08-03 08:45:00'),
       (2, 3, 5, 'Tôi đã học được rất nhiều từ khóa này.', '2025-08-03 09:20:00', '2025-08-03 09:20:00'),
       (3, 4, 4, 'Nội dung tốt, mong có thêm phần thảo luận.', '2025-08-04 07:30:00', '2025-08-04 07:30:00'),
       (4, 5, 3, 'Thiết kế giao diện chưa thân thiện.', '2025-08-04 08:00:00', '2025-08-04 08:00:00'),
       (5, 1, 5, 'Rất tuyệt vời, cảm ơn giảng viên.', '2025-08-04 08:30:00', '2025-08-04 08:30:00');
