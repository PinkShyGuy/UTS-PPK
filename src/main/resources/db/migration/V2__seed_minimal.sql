-- V2__seed_minimal.sql - Seed Data for Testing

-- Insert Users (passwords are 'password123' hashed with BCrypt)
-- BCrypt hash for 'password123': $2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG

INSERT INTO user (name, email, password_hash, role, phone, org_unit, is_active) VALUES
                                                                                    ('Admin User', 'admin@stis.ac.id', '$2a$10$xFCMUqh.zPnw6phCyUBb6Ow3/NmEuepufft2H4OHDd9g69thXaeji', 'ADMIN', '081234567890', 'BPS Pusat', 1),
                                                                                    ('Supervisor Jaya', 'supervisor@stis.ac.id', '$2a$10$xFCMUqh.zPnw6phCyUBb6Ow3/NmEuepufft2H4OHDd9g69thXaeji', 'SUPERVISOR', '081234567891', 'BPS Jakarta', 1),
                                                                                    ('Rama Enumerator', 'rama@stis.ac.id', '$2a$10$xFCMUqh.zPnw6phCyUBb6Ow3/NmEuepufft2H4OHDd9g69thXaeji', 'ENUMERATOR', '081234567892', 'BPS Jakarta Timur', 1),
                                                                                    ('Siti Enumerator', 'siti@stis.ac.id', '$2a$10$xFCMUqh.zPnw6phCyUBb6Ow3/NmEuepufft2H4OHDd9g69thXaeji', 'ENUMERATOR', '081234567893', 'BPS Jakarta Selatan', 1);


-- Insert Areas (Hierarchical: PROV > KAB > KEC > DESA)
INSERT INTO area (code, name, parent_code, level) VALUES
                                                    ('31', 'DKI Jakarta', NULL, 'PROV'),
                                                    ('3171', 'Jakarta Pusat', '31', 'KAB'),
                                                    ('3172', 'Jakarta Utara', '31', 'KAB'),
                                                    ('3173', 'Jakarta Barat', '31', 'KAB'),
                                                    ('3174', 'Jakarta Selatan', '31', 'KAB'),
                                                    ('3175', 'Jakarta Timur', '31', 'KAB'),
                                                    ('3101', 'Kepulauan Seribu', '31', 'KAB'),
                                                    ('317101', 'Gambir', '3171', 'KEC'),
                                                    ('317107', 'Tanah Abang', '3171', 'KEC'),
                                                    ('317501', 'Matraman', '3175', 'KEC'),
                                                    ('3171011001', 'Gambir Kelurahan', '317101', 'DESA'),
                                                    ('3171071006', 'Kebon Kacang', '317107', 'DESA'),
                                                    ('3175011004', 'Palmeriam', '317501', 'DESA');

-- Insert Survey
INSERT INTO survey (code, name, period_start, period_end, description, created_by) VALUES
    ('SUSENAS2025', 'Survei Sosial Ekonomi Nasional 2025', '2025-03-01', '2025-04-30', 'SUSENAS Tahun 2025 untuk DKI Jakarta', 2);

-- Insert Sample Units
INSERT INTO sample_unit (survey_id, sample_code, area_code, address, target_name) VALUES
                                                                                    (1, 'SAMP-001', '3171011001', 'Jl. Medan Merdeka No. 10', 'Bapak Ahmad'),
                                                                                    (1, 'SAMP-002', '3171071006', 'Jl. Kebon Kacang Raya No. 25', 'Ibu Siti'),
                                                                                    (1, 'SAMP-003', '3175011004', 'Jl. Matraman Raya No. 45', 'Bapak Budi');

-- Insert Assignments
INSERT INTO assignment (survey_id, sample_unit_id, enumerator_id, assigned_at, due_date, priority) VALUES
                                                                                                       (1, 1, 3, '2025-03-01 08:00:00.000', '2025-03-15', 'HIGH'),
                                                                                                       (1, 2, 3, '2025-03-01 08:00:00.000', '2025-03-20', 'MEDIUM');

-- Insert Visit Attempts
INSERT INTO visit_attempt (assignment_id, visit_no, visit_time, status, notes, latitude, longitude, created_by) VALUES
                                                                                                                    (1, 1, '2025-03-05 09:30:00.000', 'IN_PROGRESS', 'Responden ada, sedang wawancara', -6.214620, 106.845130, 3),
                                                                                                                    (1, 2, '2025-03-06 14:00:00.000', 'COMPLETED', 'Wawancara selesai, data lengkap', -6.214620, 106.845130, 3),
                                                                                                                    (2, 1, '2025-03-07 10:15:00.000', 'REFUSED', 'Responden menolak diwawancara', -6.218890, 106.843560, 3);

-- Insert Attachments (dummy URLs)
INSERT INTO attachment (visit_attempt_id, file_name, file_url, mime_type, size_bytes) VALUES
                                                                                          (1, 'foto_rumah_001.jpg', '/uploads/1/1/foto_rumah_001.jpg', 'image/jpeg', 245678),
                                                                                          (2, 'foto_ktp_001.jpg', '/uploads/1/1/foto_ktp_001.jpg', 'image/jpeg', 198432);