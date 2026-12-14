/*
 * Copyright (c) 2025 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.integrationtests.datalayer.batis.dao;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotDataLiveCacheRecord;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.ScreenshotDataLiveCacheDAO;
import ch.ethz.seb.sps.server.datalayer.dao.impl.ScreenshotDataLiveCacheDAOBatis;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link ScreenshotDataLiveCacheDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  session     | screenshot data ids | cache entry (id, latest screenshot id)
 *  live-uuid-1 | 2001, 2002, 2003    | 101, 2002 (outdated)
 *  live-uuid-2 | 2004                | 102, NULL
 *  live-uuid-3 | -                   | 103, NULL
 *  live-uuid-4 | 1999, 2005, 2006    | -
 * </pre>
 * The session uuids have no session records on purpose, so that the background cleanup of the live proctoring
 * cache (deletes entries of closed sessions only) does not interfere with these tests.
 * The cache entries 1 to 10 of proctoring-test-data.sql are ignored by the tests since some of them belong to
 * closed sessions and may be deleted by the background cleanup at any time. */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:screenshot-data-live-cache-test-data.sql" })
public class ScreenshotDataLiveCacheDAOBatisTest extends DAOIntegrationTests {

    @Autowired
    private ScreenshotDataLiveCacheDAO screenshotDataLiveCacheDAO;

    // ---- getAll -----------------------------------------------------------------------------

    @Test
    public void testGetAll() {
        final Map<String, ScreenshotDataLiveCacheRecord> all = allBySession();
        assertEquals(3, all.size());

        assertEquals(Long.valueOf(101L), all.get("live-uuid-1").getId());
        assertEquals(Long.valueOf(2002L), all.get("live-uuid-1").getIdLatestSsd());
        assertEquals(Long.valueOf(102L), all.get("live-uuid-2").getId());
        assertNull(all.get("live-uuid-2").getIdLatestSsd());
        assertNull(all.get("live-uuid-3").getIdLatestSsd());
    }

    // ---- createCacheEntry -------------------------------------------------------------------

    @Test
    public void testCreateCacheEntryExistingWithLatestId() {
        // an existing entry with a latest screenshot id is used as it is
        final Result<ScreenshotDataLiveCacheRecord> result = this.screenshotDataLiveCacheDAO
                .createCacheEntry("live-uuid-1");
        assertNoError(result);
        assertEquals(Long.valueOf(101L), result.get().getId());
        assertEquals("live-uuid-1", result.get().getSessionUuid());
        assertEquals(Long.valueOf(2002L), result.get().getIdLatestSsd());
        assertEquals(3, allBySession().size());
    }

    @Test
    public void testCreateCacheEntryExistingWithoutLatestId() {
        // an existing entry without latest screenshot id is updated with the last screenshot of the session
        final Result<ScreenshotDataLiveCacheRecord> result = this.screenshotDataLiveCacheDAO
                .createCacheEntry("live-uuid-2");
        assertNoError(result);
        assertEquals(Long.valueOf(102L), result.get().getId());
        assertEquals(Long.valueOf(2004L), result.get().getIdLatestSsd());

        assertEquals(Long.valueOf(2004L), allBySession().get("live-uuid-2").getIdLatestSsd());
        assertEquals(3, allBySession().size());
    }

    @Test
    public void testCreateCacheEntryExistingWithoutScreenshots() {
        // an existing entry without latest screenshot id and no screenshots of the session cannot be completed
        final Result<ScreenshotDataLiveCacheRecord> result = this.screenshotDataLiveCacheDAO
                .createCacheEntry("live-uuid-3");
        assertTrue(result.hasError());
        assertFalse(result.getError() instanceof NoResourceFoundException);

        // the entry remains unchanged
        final Map<String, ScreenshotDataLiveCacheRecord> all = allBySession();
        assertEquals(3, all.size());
        assertNull(all.get("live-uuid-3").getIdLatestSsd());
    }

    @Test
    public void testCreateCacheEntryNew() {
        final Result<ScreenshotDataLiveCacheRecord> result = this.screenshotDataLiveCacheDAO
                .createCacheEntry("live-uuid-4");
        assertNoError(result);
        assertNotNull(result.get().getId());
        assertEquals("live-uuid-4", result.get().getSessionUuid());
        // the last screenshot of the session (max id)
        assertEquals(Long.valueOf(2006L), result.get().getIdLatestSsd());

        final Map<String, ScreenshotDataLiveCacheRecord> all = allBySession();
        assertEquals(4, all.size());
        assertEquals(result.get().getId(), all.get("live-uuid-4").getId());

        // a second call uses the created entry
        final Result<ScreenshotDataLiveCacheRecord> second = this.screenshotDataLiveCacheDAO
                .createCacheEntry("live-uuid-4");
        assertNoError(second);
        assertEquals(result.get().getId(), second.get().getId());
        assertEquals(4, allBySession().size());
    }

    @Test
    public void testCreateCacheEntryWithoutScreenshots() {
        // no screenshot for the session yet: no entry is created
        final Result<ScreenshotDataLiveCacheRecord> result = this.screenshotDataLiveCacheDAO
                .createCacheEntry("unknown-uuid");
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof NoResourceFoundException);
        assertEquals(3, allBySession().size());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDeleteCacheEntry() {
        final Result<String> result = this.screenshotDataLiveCacheDAO.deleteCacheEntry("live-uuid-1");
        assertNoError(result);
        assertEquals("live-uuid-1", result.get());

        final Map<String, ScreenshotDataLiveCacheRecord> all = allBySession();
        assertEquals(2, all.size());
        assertFalse(all.containsKey("live-uuid-1"));
    }

    @Test
    public void testDeleteCacheEntryUnknown() {
        final Result<String> result = this.screenshotDataLiveCacheDAO.deleteCacheEntry("unknown-uuid");
        assertNoError(result);
        assertEquals(3, allBySession().size());
    }

    @Test
    public void testDeleteAll() {
        final List<String> uuids = Arrays.asList("live-uuid-1", "live-uuid-3", "unknown-uuid");

        final Result<List<String>> result = this.screenshotDataLiveCacheDAO.deleteAll(uuids);
        assertNoError(result);
        assertEquals(uuids, result.get());

        final Map<String, ScreenshotDataLiveCacheRecord> all = allBySession();
        assertEquals(Collections.singleton("live-uuid-2"), all.keySet());
    }

    @Test
    public void testDeleteAllEmpty() {
        final Result<List<String>> result = this.screenshotDataLiveCacheDAO.deleteAll(Collections.emptyList());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(3, allBySession().size());
    }

    // ---- helper -----------------------------------------------------------------------------

    /** All cache entries of the live-uuid-* sessions of this test mapped by session uuid.
     * The entries of proctoring-test-data.sql are ignored since the background cleanup may delete some of them. */
    private Map<String, ScreenshotDataLiveCacheRecord> allBySession() {
        final Result<Collection<ScreenshotDataLiveCacheRecord>> result = this.screenshotDataLiveCacheDAO.getAll();
        assertNoError(result);

        final Map<String, ScreenshotDataLiveCacheRecord> map = new HashMap<>();
        result.get().stream()
                .filter(rec -> rec.getSessionUuid().startsWith("live-uuid-"))
                .forEach(rec -> map.put(rec.getSessionUuid(), rec));
        return map;
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
