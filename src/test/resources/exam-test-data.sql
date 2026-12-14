-- Exam test data for ExamDAOBatisTest
-- proctoring-test-data.sql already contains the exam with id 1 (owner 'super-admin', institution 1)
-- with the groups 1 and 2 and their sessions
-- exam 5 is from an LMS that uses plain integers as exam identifier (SEBSP-192)
INSERT INTO `exam` VALUES
    (2, 'exam-uuid-2', 'Math Exam', 'math description', 'http://lms/exam/2', 'MOODLE', 'owner-1', 'supporter-1,supporter-2', 1000, 1000, NULL, 10000, 20000, 1),
    (3, 'exam-uuid-3', 'Physics Exam', 'physics description', 'http://lms/exam/3', 'MOODLE', 'owner-1', NULL, 2000, 2000, NULL, 30000, NULL, 2),
    (4, 'exam-uuid-4', 'Old Math Exam', 'archived', NULL, NULL, 'owner-2', NULL, 3000, 3000, 5000, 40000, 50000, 2),
    (5, '12345', 'Olat Exam', NULL, NULL, 'OLAT', 'owner-2', 'supporter-3', 4000, 4000, NULL, 60000, NULL, NULL);

-- group without sessions for exam 3
INSERT INTO `seb_group` VALUES
    (3, 'group-uuid-3', 'physics group', 'physics group description', 'owner-1', 2000, 2000, NULL, 3);

INSERT INTO `entity_privilege` (`entity_type`, `entity_id`, `user_uuid`, `privileges`) VALUES
    ('EXAM', 2, 'user-1', 'r'),
    ('EXAM', 3, 'user-2', 'w'),
    ('EXAM', 1, 'user-3', 'r');

INSERT INTO `additional_attribute` (`entity_type`, `entity_id`, `name`, `value`) VALUES
    ('EXAM', 2, 'attr', 'value2'),
    ('EXAM', 3, 'attr', 'value3');
