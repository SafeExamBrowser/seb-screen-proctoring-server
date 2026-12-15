-- User test data for UserDAOBatisTest
-- proctoring-test-data.sql already contains the user 1 'super-admin' (uuid 'super-admin', role ADMIN, institution 1)
-- the passwords are plain placeholder strings, not valid BCrypt hashes
-- user 4 is inactive and has no email
INSERT INTO `user` VALUES
    (2, 'user-uuid-2', 'Anna', 'Muster', 'anna', 'password-hash-2', 'anna@example.com', 'de', 'Europe/Zurich', 'PROCTOR,TEACHER', 1000, 1000, NULL, 1),
    (3, 'user-uuid-3', 'Bert', 'Beispiel', 'bert', 'password-hash-3', 'bert@example.com', 'en', 'UTC', 'TEACHER', 2000, 2000, NULL, 2),
    (4, 'user-uuid-4', 'Clara', 'Muster', 'clara', 'password-hash-4', NULL, 'en', 'UTC', 'INST_ADMIN', 3000, 3000, 5000, 2);

-- privilege on user 2 for user 3 and privileges of the users 2 and 3 on exam 1
INSERT INTO `entity_privilege` (`entity_type`, `entity_id`, `user_uuid`, `privileges`) VALUES
    ('USER', 2, 'user-uuid-3', 'r'),
    ('EXAM', 1, 'user-uuid-3', 'w'),
    ('EXAM', 1, 'user-uuid-2', 'r');
