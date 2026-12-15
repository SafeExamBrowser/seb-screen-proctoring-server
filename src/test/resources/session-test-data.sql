-- Session test data for SessionDAOBatisTest
-- proctoring-test-data.sql already contains the groups 1 and 2 with the sessions 1 to 10
-- group 5 has no sessions
INSERT INTO `seb_group` VALUES
    (3, 'group-uuid-3', 'group 3', NULL, 'owner-1', 1000, 1000, NULL, NULL),
    (4, 'group-uuid-4', 'group 4', NULL, 'owner-1', 1000, 1000, NULL, NULL),
    (5, 'group-uuid-5', 'group 5', NULL, 'owner-1', 1000, 1000, NULL, NULL);

-- creation times: 1735732800000 = 2025-01-01 12:00 UTC, 1735819200000 = 2025-01-02 12:00 UTC
-- session 13 is closed, session 12 uses WEBP image format
INSERT INTO `session` VALUES
    (11, 3, 'session-uuid-11', 0, 'Alice Smith', '10.0.0.1', 'machine-a', 'windows', '3.8', 1735732800000, 1735732800000, NULL, NULL, NULL),
    (12, 3, 'session-uuid-12', 1, 'Bob Jones', '10.0.0.2', 'machine-b', 'macos', '3.9', 1735819200000, 1735819200000, NULL, NULL, NULL),
    (13, 3, 'session-uuid-13', 0, 'Alice Brown', '10.0.1.3', 'machine-c', 'windows', '3.8', 1735822800000, 1735822800000, 1735826400000, NULL, NULL),
    (14, 4, 'session-uuid-14', 0, 'Carol White', '192.168.0.4', 'machine-d', 'ios', '4.0', 1735732800000, 1735732800000, NULL, NULL, NULL);

-- screenshot meta data for session 12 (no image blobs)
INSERT INTO `screenshot_data` (`session_uuid`, `timestamp`, `image_format`, `meta_data`) VALUES
    ('session-uuid-12', 1735819201000, 1, '{"screenProctoringMetadataURL":"https://google.com","screenProctoringMetadataApplication":"Browser"}'),
    ('session-uuid-12', 1735819202000, 1, '{"screenProctoringMetadataURL":"https://moodle.org","screenProctoringMetadataApplication":"Browser"}'),
    ('session-uuid-12', 1735819203000, 1, '{"screenProctoringMetadataURL":"https://google.com/search","screenProctoringMetadataApplication":"Editor"}');
