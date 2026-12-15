-- Screenshot data test data for ScreenshotDataDAOBatisTest
-- proctoring-test-data.sql already contains screenshot data with ids 1 to 100 from July 2024 for the groups 1 and 2
INSERT INTO `seb_group` VALUES
    (3, 'group-uuid-3', 'group 3', NULL, 'owner-1', 1000, 1000, NULL, NULL),
    (4, 'group-uuid-4', 'group 4', NULL, 'owner-1', 1000, 1000, NULL, NULL);

-- session 11 and 14 have the same client name
INSERT INTO `session` VALUES
    (11, 3, 'session-uuid-11', 0, 'Alice', '10.0.0.1', 'machine-a', 'windows', '3.8', 1735732800000, 1735732800000, NULL, NULL, NULL),
    (12, 3, 'session-uuid-12', 1, 'Bob', '10.0.0.2', 'machine-b', 'macos', '3.9', 1735819200000, 1735819200000, NULL, NULL, NULL),
    (13, 4, 'session-uuid-13', 0, 'Carol', '192.168.0.3', 'machine-c', 'windows', '4.0', 1735819200000, 1735819200000, NULL, NULL, NULL),
    (14, 3, 'session-uuid-14', 0, 'Alice', '10.0.0.4', 'machine-d', 'linux', '4.0', 1735819200000, 1735819200000, NULL, NULL, NULL);

-- timestamps: 1735732800000 = 2025-01-01 12:00 UTC, 1735819200000 = 2025-01-02 12:00 UTC
-- image format 0 = PNG, 1 = WEBP
INSERT INTO `screenshot_data` VALUES
    (1001, 'session-uuid-11', 1735732801000, 0, '{"screenProctoringMetadataApplication":"Browser","screenProctoringMetadataWindowTitle":"Moodle Quiz","screenProctoringMetadataURL":"https://moodle.org"}'),
    (1002, 'session-uuid-11', 1735732802000, 0, '{"screenProctoringMetadataApplication":"Browser","screenProctoringMetadataWindowTitle":"Google","screenProctoringMetadataURL":"https://google.com"}'),
    (1003, 'session-uuid-11', 1735732803000, 0, '{"screenProctoringMetadataApplication":"Editor","screenProctoringMetadataWindowTitle":"Notes"}'),
    (1004, 'session-uuid-12', 1735819201000, 1, '{"screenProctoringMetadataApplication":"Browser","screenProctoringMetadataWindowTitle":"Moodle Quiz"}'),
    (1005, 'session-uuid-12', 1735819202000, 1, NULL),
    (1006, 'session-uuid-13', 1735819203000, 0, '{"screenProctoringMetadataApplication":"Browser","screenProctoringMetadataWindowTitle":"Moodle Quiz"}'),
    (1007, 'session-uuid-14', 1735819204000, 0, '{"screenProctoringMetadataApplication":"Browser","screenProctoringMetadataWindowTitle":"Moodle Quiz"}');
