-- Entity privilege test data for EntityPrivilegeDAOBatisTest
-- ids are assigned by auto increment in insertion order (1..5)
INSERT INTO `entity_privilege` (`entity_type`, `entity_id`, `user_uuid`, `privileges`) VALUES
    ('EXAM', 1, 'user-1', 'r'),
    ('EXAM', 1, 'user-2', 'w'),
    ('EXAM', 2, 'user-1', 'm'),
    ('SEB_GROUP', 1, 'user-1', 'r'),
    ('CLIENT_ACCESS', 1, 'user-3', 'roa');
