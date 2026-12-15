-- Audit log test data for AuditLogDAOBatisTest
-- ids are assigned by auto increment in insertion order (1..4)
INSERT INTO `audit_log` (`user_uuid`, `timestamp`, `activity_type`, `entity_type`, `entity_id`, `message`) VALUES
    ('user-uuid-1', 1000, 'CREATE', 'EXAM', 1, 'created exam 1'),
    ('user-uuid-1', 2000, 'MODIFY', 'EXAM', 1, 'modified exam 1'),
    ('user-uuid-2', 3000, 'LOGIN', 'USER', 2, 'login user 2'),
    ('user-uuid-2', 4000, 'DELETE', 'SEB_GROUP', 3, 'deleted group 3');
