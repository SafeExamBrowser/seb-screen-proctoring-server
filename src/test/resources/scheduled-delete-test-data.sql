-- Scheduled delete test data for ScheduledDeleteDAOBatisTest
-- scheduled delete 2 is the only pending one
INSERT INTO `scheduled_delete` VALUES
    (1, 'FINISHED', 1000, 500, 1100, 1200, 'owner-1'),
    (2, 'PENDING', 5000, 4000, NULL, NULL, 'owner-2'),
    (3, 'FINISHED', 3000, 2000, 3100, 3200, 'owner-1');

-- info 4 has invalid deletion info JSON
INSERT INTO `scheduled_delete_info` VALUES
    (1, 1, 'DELETED', 'exam-uuid-1', '{"exam":"Exam 1","groups":"2"}', NULL),
    (2, 1, 'ERROR', 'exam-uuid-2', NULL, 'failed to delete'),
    (3, 2, 'PENDING', 'exam-uuid-3', '{"exam":"Exam 3"}', NULL),
    (4, 2, 'PENDING', 'exam-uuid-4', 'no json', NULL);
