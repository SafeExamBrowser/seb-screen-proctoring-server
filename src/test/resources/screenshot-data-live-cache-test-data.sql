-- Live cache test data for ScreenshotDataLiveCacheDAOBatisTest
-- NOTE: the session uuids have no session record on purpose. The live proctoring cache cleanup task only deletes
--       cache entries of sessions that are closed in the session table and does therefore not interfere
INSERT INTO `screenshot_data` VALUES
    (2001, 'live-uuid-1', 1000, 0, NULL),
    (2002, 'live-uuid-1', 2000, 0, NULL),
    (2003, 'live-uuid-1', 3000, 0, NULL),
    (2004, 'live-uuid-2', 1000, 0, NULL),
    (2005, 'live-uuid-4', 1000, 0, NULL),
    (2006, 'live-uuid-4', 2000, 0, NULL),
    -- inserted last but with a lower id: the latest screenshot entry is determined by max(id)
    (1999, 'live-uuid-4', 500, 0, NULL);

-- proctoring-test-data.sql already contains the cache entries 1 to 10 of its sessions. Some of these sessions are
-- closed, so the background cleanup may delete their entries at any time. The tests only consider the live-uuid-* entries
-- entry 101 has an (outdated) latest screenshot id, entry 102 and 103 have none
-- live-uuid-3 has no screenshots, live-uuid-4 has screenshots but no cache entry
INSERT INTO `screenshot_data_live_cache` VALUES
    (101, 'live-uuid-1', 2002),
    (102, 'live-uuid-2', NULL),
    (103, 'live-uuid-3', NULL);
