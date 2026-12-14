-- Additional attribute test data for AdditionalAttributesDAOImplTest
-- ids are assigned by auto increment in insertion order (1..4)
INSERT INTO `additional_attribute` (`entity_type`, `entity_id`, `name`, `value`) VALUES
    ('EXAM', 1, 'attr1', 'value1'),
    ('EXAM', 1, 'attr2', 'value2'),
    ('EXAM', 2, 'attr1', 'value3'),
    ('SEB_GROUP', 1, 'attr1', 'value4');
