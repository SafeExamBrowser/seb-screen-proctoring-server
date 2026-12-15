-- Group test data for GroupDAOBatisTest
-- proctoring-test-data.sql already contains exam 1 (started in the past) with the active groups 1 and 2
-- and their sessions
-- exam 2 has ended, exam 3 starts in the future (year 2100), exam 4 has no groups
INSERT INTO `exam` VALUES
    (2, 'exam-uuid-2', 'Math Exam', NULL, NULL, NULL, 'owner-1', NULL, 1000, 1000, NULL, 10000, 20000, 1),
    (3, 'exam-uuid-3', 'Future Exam', NULL, NULL, NULL, 'owner-1', NULL, 1000, 1000, NULL, 4102444800000, NULL, 1),
    (4, 'exam-uuid-4', 'Empty Exam', NULL, NULL, NULL, 'owner-1', NULL, 1000, 1000, NULL, 10000, NULL, 1);

-- group 4 is inactive, group 6 has no exam
INSERT INTO `seb_group` VALUES
    (3, 'group-uuid-3', 'Math Group A', 'math group description', 'owner-1', 1000, 1000, NULL, 2),
    (4, 'group-uuid-4', 'Math Group B', 'second math group', 'owner-1', 2000, 2000, 5000, 2),
    (5, 'group-uuid-5', 'Future Group', 'future group description', 'owner-2', 3000, 3000, NULL, 3),
    (6, 'group-uuid-6', 'Standalone Group', NULL, 'owner-2', 4000, 4000, NULL, NULL);

-- session without screenshots for group 3
INSERT INTO `session` VALUES
    (11, 3, 'session-uuid-11', 0, 'Student', '127.0.0.1', 'localhost', 'windows', '1.0', 1000, 1000, NULL, NULL, NULL);

INSERT INTO `entity_privilege` (`entity_type`, `entity_id`, `user_uuid`, `privileges`) VALUES
    ('SEB_GROUP', 3, 'user-1', 'r'),
    ('EXAM', 2, 'user-2', 'w'),
    ('SEB_GROUP', 5, 'user-3', 'm');
