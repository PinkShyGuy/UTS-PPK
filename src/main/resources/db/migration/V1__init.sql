-- V1__init.sql - Initial Schema for Monitoring Survey System

-- User Table
CREATE TABLE user (
                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                      name VARCHAR(120) NOT NULL,
                      email VARCHAR(190) NOT NULL UNIQUE,
                      password_hash VARCHAR(100) NOT NULL,
                      role ENUM('ADMIN', 'SUPERVISOR', 'ENUMERATOR', 'ANALYST') NOT NULL,
                      phone VARCHAR(30),
                      org_unit VARCHAR(100),
                      is_active TINYINT(1) NOT NULL DEFAULT 1,
                      created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                      INDEX idx_user_role (role),
                      INDEX idx_user_email (email),
                      INDEX idx_user_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Area Table (Hierarchical)
CREATE TABLE area (
                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                      code VARCHAR(50) NOT NULL UNIQUE,
                      name VARCHAR(150) NOT NULL,
                      parent_code VARCHAR(50) NULL,
                      level ENUM('PROV', 'KAB', 'KEC', 'DESA') NOT NULL,
                      CONSTRAINT fk_area_parent FOREIGN KEY (parent_code)
                          REFERENCES area(code) ON DELETE SET NULL,
                      INDEX idx_area_code (code),
                      INDEX idx_area_parent (parent_code),
                      INDEX idx_area_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Survey Table
CREATE TABLE survey (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        code VARCHAR(50) NOT NULL UNIQUE,
                        name VARCHAR(150) NOT NULL,
                        period_start DATE NOT NULL,
                        period_end DATE NOT NULL,
                        description TEXT,
                        created_by BIGINT NOT NULL,
                        created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                        CONSTRAINT fk_survey_created_by FOREIGN KEY (created_by)
                            REFERENCES user(id) ON DELETE RESTRICT,
                        INDEX idx_survey_code (code),
                        INDEX idx_survey_period (period_start, period_end),
                        INDEX idx_survey_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Sample Unit Table
CREATE TABLE sample_unit (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             survey_id BIGINT NOT NULL,
                             sample_code VARCHAR(100) NOT NULL,
                             area_code VARCHAR(50) NOT NULL,
                             address VARCHAR(255),
                             target_name VARCHAR(150),
                             CONSTRAINT uq_sample UNIQUE KEY (survey_id, sample_code),
                             CONSTRAINT fk_sample_survey FOREIGN KEY (survey_id)
                                 REFERENCES survey(id) ON DELETE CASCADE,
                             CONSTRAINT fk_sample_area FOREIGN KEY (area_code)
                                 REFERENCES area(code) ON DELETE RESTRICT,
                             INDEX idx_sample_survey (survey_id),
                             INDEX idx_sample_area (area_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Assignment Table
CREATE TABLE assignment (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            survey_id BIGINT NOT NULL,
                            sample_unit_id BIGINT NOT NULL,
                            enumerator_id BIGINT NOT NULL,
                            assigned_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                            due_date DATE,
                            priority ENUM('LOW', 'MEDIUM', 'HIGH') NOT NULL DEFAULT 'MEDIUM',
                            CONSTRAINT uq_assignment UNIQUE KEY (sample_unit_id),
                            CONSTRAINT fk_assignment_survey FOREIGN KEY (survey_id)
                                REFERENCES survey(id) ON DELETE CASCADE,
                            CONSTRAINT fk_assignment_sample FOREIGN KEY (sample_unit_id)
                                REFERENCES sample_unit(id) ON DELETE CASCADE,
                            CONSTRAINT fk_assignment_enumerator FOREIGN KEY (enumerator_id)
                                REFERENCES user(id) ON DELETE RESTRICT,
                            INDEX idx_assignment_survey (survey_id),
                            INDEX idx_assignment_enumerator (enumerator_id),
                            INDEX idx_assignment_due_date (due_date),
                            INDEX idx_assignment_priority (priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Visit Attempt Table
CREATE TABLE visit_attempt (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               assignment_id BIGINT NOT NULL,
                               visit_no INT NOT NULL,
                               visit_time DATETIME(3) NOT NULL,
                               status ENUM('NOT_VISITED', 'IN_PROGRESS', 'COMPLETED', 'REFUSED',
                'RESPONDENT_NOT_FOUND', 'REVISIT_REQUIRED') NOT NULL,
                               notes TEXT,
                               latitude DECIMAL(9, 6),
                               longitude DECIMAL(9, 6),
                               created_by BIGINT NOT NULL,
                               created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                               CONSTRAINT uq_visit_order UNIQUE KEY (assignment_id, visit_no),
                               CONSTRAINT fk_visit_assignment FOREIGN KEY (assignment_id)
                                   REFERENCES assignment(id) ON DELETE CASCADE,
                               CONSTRAINT fk_visit_created_by FOREIGN KEY (created_by)
                                   REFERENCES user(id) ON DELETE RESTRICT,
                               INDEX idx_visit_assignment (assignment_id),
                               INDEX idx_visit_time (visit_time),
                               INDEX idx_visit_status (status),
                               INDEX idx_visit_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Attachment Table
CREATE TABLE attachment (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            visit_attempt_id BIGINT NOT NULL,
                            file_name VARCHAR(200) NOT NULL,
                            file_url VARCHAR(500) NOT NULL,
                            mime_type VARCHAR(100),
                            size_bytes BIGINT,
                            uploaded_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
                            CONSTRAINT fk_attachment_visit FOREIGN KEY (visit_attempt_id)
                                REFERENCES visit_attempt(id) ON DELETE CASCADE,
                            INDEX idx_attachment_visit (visit_attempt_id),
                            INDEX idx_attachment_uploaded (uploaded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;