-- Client access test data for ClientAccessDAOBatisTest
-- proctoring-test-data.sql already contains the client access with id 1 (name 'test', owner 'super-admin')
-- The client secrets here are not encrypted. The DAO falls back to the raw value if decryption fails
INSERT INTO `client_access` VALUES
    (2, 'uuid-2', 'client-a', 'description a', 'client-id-a', 'secret-a', 'owner-1', 1000, 1000, NULL),
    (3, 'uuid-3', 'client-b', 'description b', 'client-id-b', 'secret-b', 'owner-1', 2000, 2000, NULL),
    (4, 'uuid-4', 'other-c', 'other description', 'client-id-c', 'secret-c', 'owner-2', 3000, 3000, 5000);

INSERT INTO `entity_privilege` (`entity_type`, `entity_id`, `user_uuid`, `privileges`) VALUES
    ('CLIENT_ACCESS', 2, 'user-1', 'r'),
    ('CLIENT_ACCESS', 3, 'user-2', 'w'),
    ('EXAM', 2, 'user-1', 'r');
