-- Xóa database nếu đã tồn tại và tạo mới
DROP DATABASE IF EXISTS `pjjava`;
CREATE DATABASE `pjjava` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `pjjava`;

-- ==========================================
-- 1. TẠO BẢNG USERS
-- ==========================================
CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(100) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `full_name` VARCHAR(100) NOT NULL,
  `phone` VARCHAR(20) DEFAULT NULL,
  `role` VARCHAR(30) NOT NULL,
  `is_locked` TINYINT(1) NOT NULL DEFAULT '0',
  `created_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 2. TẠO BẢNG JOBS
-- ==========================================
CREATE TABLE `jobs` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL,
  `description` TEXT NOT NULL,
  `location` VARCHAR(200) DEFAULT NULL,
  `salary` VARCHAR(100) DEFAULT NULL,
  `is_open` TINYINT(1) NOT NULL DEFAULT '1',
  `employer_id` BIGINT NOT NULL,
  `created_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `FK_jobs_employer` (`employer_id`),
  CONSTRAINT `FK_jobs_employer` FOREIGN KEY (`employer_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==========================================
-- 3. TẠO BẢNG APPLICATIONS
-- ==========================================
CREATE TABLE `applications` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `candidate_id` BIGINT NOT NULL,
  `job_id` BIGINT NOT NULL,
  `cv_url` VARCHAR(500) NOT NULL,
  `status` VARCHAR(30) NOT NULL,
  `employer_feedback` TEXT DEFAULT NULL,
  `applied_at` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `FK_app_candidate` (`candidate_id`),
  KEY `FK_app_job` (`job_id`),
  CONSTRAINT `FK_app_candidate` FOREIGN KEY (`candidate_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `FK_app_job` FOREIGN KEY (`job_id`) REFERENCES `jobs` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ==========================================
-- THÊM DỮ LIỆU MẪU (Mock Data)
-- Passwords đều được mã hóa BCrypt tương ứng với "123456"
-- ==========================================

-- 1. Insert Users
-- Mật khẩu "123456": $2a$10$W2neF9.6Agi6kAKVq8q3fec5dHW8KUA.b0VSIGdIZyGrawaOaN.vS
INSERT INTO `users` (`email`, `password`, `full_name`, `phone`, `role`, `is_locked`) VALUES 
('admin@gmail.com', '$2a$10$W2neF9.6Agi6kAKVq8q3fec5dHW8KUA.b0VSIGdIZyGrawaOaN.vS', 'Quản trị viên', '0123456789', 'ROLE_ADMIN', 0),
('employer1@gmail.com', '$2a$10$W2neF9.6Agi6kAKVq8q3fec5dHW8KUA.b0VSIGdIZyGrawaOaN.vS', 'Công ty TNHH Phần mềm FPT', '0987654321', 'ROLE_EMPLOYER', 0),
('employer2@gmail.com', '$2a$10$W2neF9.6Agi6kAKVq8q3fec5dHW8KUA.b0VSIGdIZyGrawaOaN.vS', 'Công ty CP VNG', '0912345678', 'ROLE_EMPLOYER', 0),
('candidate1@gmail.com', '$2a$10$W2neF9.6Agi6kAKVq8q3fec5dHW8KUA.b0VSIGdIZyGrawaOaN.vS', 'Nguyễn Văn A', '0933111222', 'ROLE_CANDIDATE', 0),
('candidate2@gmail.com', '$2a$10$W2neF9.6Agi6kAKVq8q3fec5dHW8KUA.b0VSIGdIZyGrawaOaN.vS', 'Trần Thị B', '0944333444', 'ROLE_CANDIDATE', 0);

-- 2. Insert Jobs
INSERT INTO `jobs` (`title`, `description`, `location`, `salary`, `is_open`, `employer_id`) VALUES 
('Lập trình viên Java Spring Boot', '- Phát triển backend hệ thống với Java Spring Boot\n- Kinh nghiệm trên 1 năm\n- Biết sử dụng Redis, MySQL', 'Hà Nội', '15.000.000 - 25.000.000 VNĐ', 1, 2),
('Frontend Developer (ReactJS)', '- Phát triển giao diện ReactJS, Tailwind CSS\n- Tích hợp RESTful API\n- Môi trường làm việc năng động', 'TP. Hồ Chí Minh', 'Lên đến 20.000.000 VNĐ', 1, 2),
('Chuyên viên Phân tích nghiệp vụ (BA)', '- Thu thập yêu cầu từ khách hàng\n- Viết tài liệu SRS, URD\n- Kỹ năng giao tiếp tốt', 'Đà Nẵng', 'Thỏa thuận', 1, 3);

-- 3. Insert Applications
INSERT INTO `applications` (`candidate_id`, `job_id`, `cv_url`, `status`, `employer_feedback`) VALUES 
(4, 1, 'https://res.cloudinary.com/demo/image/upload/sample_cv_java.pdf', 'PENDING', NULL),
(5, 1, 'https://res.cloudinary.com/demo/image/upload/sample_cv_react.pdf', 'REVIEWING', 'CV khá tốt, đang chờ phản hồi từ sếp'),
(4, 2, 'https://res.cloudinary.com/demo/image/upload/sample_cv_java.pdf', 'REJECTED', 'Thiếu kinh nghiệm về ReactJS'),
(5, 3, 'https://res.cloudinary.com/demo/image/upload/sample_cv_ba.pdf', 'INTERVIEWING', 'Mời phỏng vấn vào lúc 9h sáng thứ 2 tuần sau');
