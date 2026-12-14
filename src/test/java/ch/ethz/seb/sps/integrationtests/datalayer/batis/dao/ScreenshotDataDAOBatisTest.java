/*
 * Copyright (c) 2025 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.integrationtests.datalayer.batis.dao;

import static org.junit.Assert.*;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.domain.Domain;
import ch.ethz.seb.sps.domain.api.API;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.PageSortOrder;
import ch.ethz.seb.sps.domain.model.service.ScreenshotData;
import ch.ethz.seb.sps.domain.model.service.Session.ImageFormat;
import ch.ethz.seb.sps.domain.model.service.UserListForApplicationSearch;
import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotDataRecord;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.ScreenshotDataDAO;
import ch.ethz.seb.sps.server.datalayer.dao.impl.ScreenshotDataDAOBatis;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link ScreenshotDataDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  screenshot data 1 to 100 from July 2024 of the groups 1 and 2 (proctoring-test-data.sql)
 *
 *  session         | group | client | ip          | machine   | os      | version
 *  session-uuid-11 | 3     | Alice  | 10.0.0.1    | machine-a | windows | 3.8
 *  session-uuid-12 | 3     | Bob    | 10.0.0.2    | machine-b | macos   | 3.9
 *  session-uuid-13 | 4     | Carol  | 192.168.0.3 | machine-c | windows | 4.0
 *  session-uuid-14 | 3     | Alice  | 10.0.0.4    | machine-d | linux   | 4.0
 *
 *  id   | session | timestamp         | format | application | window title
 *  1001 | 11      | 2025-01-01 +1s    | PNG    | Browser     | Moodle Quiz   (url moodle.org)
 *  1002 | 11      | 2025-01-01 +2s    | PNG    | Browser     | Google        (url google.com)
 *  1003 | 11      | 2025-01-01 +3s    | PNG    | Editor      | Notes
 *  1004 | 12      | 2025-01-02 +1s    | WEBP   | Browser     | Moodle Quiz
 *  1005 | 12      | 2025-01-02 +2s    | WEBP   | (no meta data)
 *  1006 | 13      | 2025-01-02 +3s    | PNG    | Browser     | Moodle Quiz
 *  1007 | 14      | 2025-01-02 +4s    | PNG    | Browser     | Moodle Quiz
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:screenshot-data-test-data.sql" })
public class ScreenshotDataDAOBatisTest extends DAOIntegrationTests {

    private static final long DAY_1 = 1735732800000L; // 2025-01-01 12:00 UTC
    private static final long DAY_2 = 1735819200000L; // 2025-01-02 12:00 UTC
    private static final List<Long> ALL_TEST_IDS = Arrays.asList(1001L, 1002L, 1003L, 1004L, 1005L, 1006L, 1007L);

    // The distinct metadata queries use the MySQL JSON functions JSON_EXTRACT and JSON_UNQUOTE in the
    // SearchApplicationMapper.CustomSQLProvider. These are not supported by the H2 test database.
    private static final String MYSQL_JSON_FUNCTIONS_NOT_SUPPORTED_BY_H2 =
            "Uses MySQL JSON functions (JSON_EXTRACT, JSON_UNQUOTE) that are not supported by H2";

    @Autowired
    private ScreenshotDataDAO screenshotDataDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.SCREENSHOT_DATA, this.screenshotDataDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ScreenshotData> result = this.screenshotDataDAO.byPK(1002L);
        assertNoError(result);

        final ScreenshotData data = result.get();
        assertEquals(Long.valueOf(1002L), data.id);
        assertEquals("session-uuid-11", data.sessionUUID);
        assertEquals(Long.valueOf(DAY_1 + 2000), data.timestamp);
        assertEquals(ImageFormat.PNG, data.imageFormat);
        assertTrue(data.metaData.contains("https://google.com"));

        final ScreenshotData webp = this.screenshotDataDAO.byPK(1005L).get();
        assertEquals(ImageFormat.WEBP, webp.imageFormat);
        assertNull(webp.metaData);
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.screenshotDataDAO.byPK(9999L));
    }

    @Test
    public void testRecordByPK() {
        final Result<ScreenshotDataRecord> result = this.screenshotDataDAO.recordByPK(1004L);
        assertNoError(result);
        assertEquals("session-uuid-12", result.get().getSessionUuid());
        assertEquals(Integer.valueOf(1), result.get().getImageFormat());

        // NOTE: an unknown id results in an error (Result does not allow null values: "value has null reference")
        assertTrue(this.screenshotDataDAO.recordByPK(9999L).hasError());
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ScreenshotData>> result = this.screenshotDataDAO.allOf(ids(1001L, 1006L, 9999L));
        assertNoError(result);
        assertEquals(ids(1001L, 1006L), idsOfData(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<ScreenshotData>> result = this.screenshotDataDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.screenshotDataDAO.allOf((Set<Long>) null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllOfSession() {
        Result<Collection<ScreenshotDataRecord>> result = this.screenshotDataDAO.allOfSession("session-uuid-11");
        assertNoError(result);
        assertEquals(ids(1001L, 1002L, 1003L), idsOfRecords(result.get()));

        result = this.screenshotDataDAO.allOfSession("unknown-uuid");
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetNumberOfEntriesForSession() {
        assertEquals(Long.valueOf(3L), this.screenshotDataDAO.getNumberOfEntriesForSession("session-uuid-11"));
        assertEquals(Long.valueOf(2L), this.screenshotDataDAO.getNumberOfEntriesForSession("session-uuid-12"));
        assertEquals(Long.valueOf(0L), this.screenshotDataDAO.getNumberOfEntriesForSession("unknown-uuid"));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void testGetLatest() {
        final Result<ScreenshotDataRecord> result = this.screenshotDataDAO.getLatest("session-uuid-11");
        assertNoError(result);
        assertEquals(Long.valueOf(1003L), result.get().getId());

        assertNotFound(this.screenshotDataDAO.getLatest("unknown-uuid"));
    }

    @Test
    public void testAllOfMappedToSession() {
        final Result<Map<String, ScreenshotDataRecord>> result =
                this.screenshotDataDAO.allOfMappedToSession(Arrays.asList(1003L, 1005L, 9999L));
        assertNoError(result);

        final Map<String, ScreenshotDataRecord> mapping = result.get();
        assertEquals(new HashSet<>(Arrays.asList("session-uuid-11", "session-uuid-12")), mapping.keySet());
        assertEquals(Long.valueOf(1003L), mapping.get("session-uuid-11").getId());
        assertEquals(Long.valueOf(1005L), mapping.get("session-uuid-12").getId());
    }

    @Test
    public void testAllOfMappedToSessionWithNullIds() {
        // sessions without any screenshot yet have no latest screenshot id
        final Result<Map<String, ScreenshotDataRecord>> result =
                this.screenshotDataDAO.allOfMappedToSession(Arrays.asList(1003L, null));
        assertNoError(result);
        assertEquals(Collections.singleton("session-uuid-11"), result.get().keySet());
    }

    @Test
    public void testAllOfMappedToSessionEmptyOrNull() {
        Result<Map<String, ScreenshotDataRecord>> result =
                this.screenshotDataDAO.allOfMappedToSession(Collections.emptyList());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.screenshotDataDAO.allOfMappedToSession(null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetAllOwnedIds() {
        final Result<Set<Long>> result = this.screenshotDataDAO.getAllOwnedIds("owner-1");
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- allMatching ------------------------------------------------------------------------

    @Test
    public void testAllMatchingWithoutFilter() {
        final Collection<ScreenshotData> all = allMatching(new FilterMap(), null);
        assertTrue(idsOfData(all).containsAll(ALL_TEST_IDS));
        assertEquals(100 + ALL_TEST_IDS.size(), all.size());
    }

    @Test
    public void testAllMatchingFilters() {
        assertEquals(
                ids(1004L, 1005L),
                idsOfData(allMatching(filter(Domain.SCREENSHOT_DATA.ATTR_IMAGE_FORMAT, "1"), ALL_TEST_IDS)));
        // meta data is a SQL wildcard
        assertEquals(
                ids(1003L),
                idsOfData(allMatching(filter(Domain.SCREENSHOT_DATA.ATTR_META_DATA, "Editor"), null)));
        // timestamp filter is inclusive (from)
        assertEquals(
                ids(1004L, 1005L, 1006L, 1007L),
                idsOfData(allMatching(filter(Domain.SCREENSHOT_DATA.ATTR_TIMESTAMP, String.valueOf(DAY_2 + 1000)),
                        null)));
    }

    @Test
    public void testAllMatchingPrePredicated() {
        assertEquals(ids(1001L, 1007L), idsOfData(allMatching(new FilterMap(), Arrays.asList(1001L, 1007L))));
        assertEquals(100 + ALL_TEST_IDS.size(), allMatching(new FilterMap(), Collections.emptyList()).size());
    }

    // ---- search -----------------------------------------------------------------------------

    @Test
    public void testSearchScreenshotDataBySessionAndGroup() {
        assertEquals(ids(1001L, 1002L, 1003L), search(filter(API.PARAM_SESSION_ID, "session-uuid-11")));
        assertEquals(ids(1001L, 1002L, 1003L, 1004L, 1005L, 1007L), search(filter(Domain.SESSION.ATTR_GROUP_ID, "3")));
        assertEquals(new HashSet<>(ALL_TEST_IDS), search(filter(Domain.SESSION.ATTR_GROUP_ID, "3,4")));
    }

    @Test
    public void testSearchScreenshotDataBySessionAttributes() {
        // session attributes are SQL wildcards (%value%)
        assertEquals(
                ids(1001L, 1002L, 1003L, 1007L),
                search(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_NAME, "Alice").create()));
        assertEquals(
                ids(1001L, 1002L, 1003L, 1004L, 1005L, 1007L),
                search(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_IP, "10.0.0.").create()));
        assertEquals(
                ids(1006L),
                search(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_MACHINE_NAME, "machine-c").create()));
        assertEquals(
                ids(1004L, 1005L),
                search(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_OS_NAME, "mac").create()));
        assertEquals(
                ids(1006L, 1007L),
                search(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_VERSION, "4.0").create()));
    }

    @Test
    public void testSearchScreenshotDataByTimeRange() {
        // from and to time are both inclusive
        final FilterMap filterMap = groupFilter("3,4")
                .put(API.PARAM_FROM_TIME, String.valueOf(DAY_1 + 2000))
                .put(API.PARAM_TO_TIME, String.valueOf(DAY_2 + 1000))
                .create();
        assertEquals(ids(1002L, 1003L, 1004L), search(filterMap));
    }

    @Test
    public void testSearchScreenshotDataByMetadata() {
        assertEquals(
                ids(1002L),
                search(groupFilter("3,4")
                        .put(API.ScreenshotMetadataType.BROWSER_URL.parameterName, "google")
                        .create()));
        assertEquals(
                ids(1003L),
                search(groupFilter("3,4")
                        .put(API.ScreenshotMetadataType.APPLICATION.parameterName, "Editor")
                        .create()));
        assertEquals(
                ids(1001L, 1004L, 1006L, 1007L),
                search(groupFilter("3,4")
                        .put(API.ScreenshotMetadataType.APPLICATION.parameterName, "Browser")
                        .put(API.ScreenshotMetadataType.ACTIVE_WINDOW_TITLE.parameterName, "Moodle")
                        .create()));
    }

    @Test
    public void testSelectMatchingScreenshotDataPerDay() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, String.valueOf(DAY_1))
                .create();

        Result<List<Date>> result = this.screenshotDataDAO.selectMatchingScreenshotDataPerDay(filterMap);
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList("2025-01-01", "2025-01-02")), days(result.get()));
        assertEquals(2, result.get().size());

        result = this.screenshotDataDAO.selectMatchingScreenshotDataPerDay(new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, String.valueOf(DAY_1))
                .put(API.ScreenshotMetadataType.APPLICATION.parameterName, "Editor")
                .create());
        assertNoError(result);
        assertEquals(Collections.singleton("2025-01-01"), days(result.get()));

        result = this.screenshotDataDAO.selectMatchingScreenshotDataPerDay(new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, String.valueOf(DAY_2 + 10000))
                .create());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetScreenshotTimestamps() {
        // ascending: all timestamps after the given one
        Result<Collection<Long>> result = this.screenshotDataDAO
                .getScreenshotTimestamps("session-uuid-11", DAY_1 + 1000, PageSortOrder.ASCENDING);
        assertNoError(result);
        assertEquals(Arrays.asList(DAY_1 + 2000, DAY_1 + 3000), new ArrayList<>(result.get()));

        // descending: all timestamps before the given one, newest first
        result = this.screenshotDataDAO
                .getScreenshotTimestamps("session-uuid-11", DAY_1 + 3000, PageSortOrder.DESCENDING);
        assertNoError(result);
        assertEquals(Arrays.asList(DAY_1 + 2000, DAY_1 + 1000), new ArrayList<>(result.get()));

        // without timestamp all of the session
        result = this.screenshotDataDAO.getScreenshotTimestamps("session-uuid-11", null, PageSortOrder.ASCENDING);
        assertNoError(result);
        assertEquals(Arrays.asList(DAY_1 + 1000, DAY_1 + 2000, DAY_1 + 3000), new ArrayList<>(result.get()));

        result = this.screenshotDataDAO.getScreenshotTimestamps("unknown-uuid", null, PageSortOrder.ASCENDING);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- application search -----------------------------------------------------------------

    @Test
    @Ignore(MYSQL_JSON_FUNCTIONS_NOT_SUPPORTED_BY_H2)
    public void testGetDistinctMetadataAppForExam() {
        final Result<Collection<String>> result = this.screenshotDataDAO.getDistinctMetadataAppForExam(Arrays.asList(3L));
        assertNoError(result);
        assertEquals(Arrays.asList("Browser", "Editor"), new ArrayList<>(result.get()));
    }

    @Test
    public void testGetDistinctMetadataAppForExamNoGroups() {
        Result<Collection<String>> result = this.screenshotDataDAO.getDistinctMetadataAppForExam(Collections.emptyList());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.screenshotDataDAO.getDistinctMetadataAppForExam(null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    @Ignore(MYSQL_JSON_FUNCTIONS_NOT_SUPPORTED_BY_H2)
    public void testGetDistinctMetadataWindowForExam() {
        final Result<Collection<String>> result =
                this.screenshotDataDAO.getDistinctMetadataWindowForExam("Browser", Arrays.asList(3L));
        assertNoError(result);
        assertEquals(Arrays.asList("Google", "Moodle Quiz"), new ArrayList<>(result.get()));
    }

    @Test
    public void testCountDistinctMetadataWindowForExam() {
        // counts all screenshots of the application (total amount), not the distinct window titles
        Result<Long> result = this.screenshotDataDAO.countDistinctMetadataWindowForExam("Browser", Arrays.asList(3L));
        assertNoError(result);
        assertEquals(Long.valueOf(4L), result.get());

        result = this.screenshotDataDAO.countDistinctMetadataWindowForExam("Browser", Arrays.asList(3L, 4L));
        assertNoError(result);
        assertEquals(Long.valueOf(5L), result.get());

        result = this.screenshotDataDAO.countDistinctMetadataWindowForExam("Editor", Arrays.asList(4L));
        assertNoError(result);
        assertEquals(Long.valueOf(0L), result.get());
    }

    @Test
    public void testGetUserListForApplicationSearch() {
        final Result<List<UserListForApplicationSearch>> result = this.screenshotDataDAO
                .getUserListForApplicationSearch("Browser", "Moodle Quiz", Arrays.asList(3L, 4L));
        assertNoError(result);

        // grouped by client name, ordered by client name
        final List<UserListForApplicationSearch> users = result.get();
        assertEquals(
                Arrays.asList("Alice", "Bob", "Carol"),
                users.stream().map(UserListForApplicationSearch::username).collect(Collectors.toList()));

        // Alice has two sessions with matching screenshots: the first session and screenshot is used
        final UserListForApplicationSearch alice = users.getFirst();
        assertEquals("session-uuid-11", alice.sessionUuid());
        assertEquals(Long.valueOf(DAY_1 + 1000), alice.firstScreenshotCaptureTime());
        assertEquals(Integer.valueOf(2), alice.count());

        final UserListForApplicationSearch bob = users.get(1);
        assertEquals("session-uuid-12", bob.sessionUuid());
        assertEquals(Long.valueOf(DAY_2 + 1000), bob.firstScreenshotCaptureTime());
        assertEquals(Integer.valueOf(1), bob.count());
    }

    @Test
    public void testGetUserListForApplicationSearchNoMatch() {
        final Result<List<UserListForApplicationSearch>> result = this.screenshotDataDAO
                .getUserListForApplicationSearch("Editor", "Moodle Quiz", Arrays.asList(3L, 4L));
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetTimestampListForApplicationSearch() {
        Result<List<Long>> result = this.screenshotDataDAO
                .getTimestampListForApplicationSearch("session-uuid-11", "Browser", "Moodle Quiz");
        assertNoError(result);
        assertEquals(Arrays.asList(DAY_1 + 1000), result.get());

        result = this.screenshotDataDAO
                .getTimestampListForApplicationSearch("session-uuid-11", "Browser", "");
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(DAY_1 + 1000, DAY_1 + 2000)), new HashSet<>(result.get()));

        result = this.screenshotDataDAO
                .getTimestampListForApplicationSearch("session-uuid-12", "Editor", "Notes");
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- write functions --------------------------------------------------------------------

    @Test
    public void testSave() {
        final Result<Long> result = this.screenshotDataDAO.save(
                "session-uuid-13", DAY_2 + 5000, ImageFormat.WEBP, "{\"key\":\"value\"}");
        assertNoError(result);

        final ScreenshotData saved = this.screenshotDataDAO.byPK(result.get()).get();
        assertEquals("session-uuid-13", saved.sessionUUID);
        assertEquals(Long.valueOf(DAY_2 + 5000), saved.timestamp);
        assertEquals(ImageFormat.WEBP, saved.imageFormat);
        assertEquals("{\"key\":\"value\"}", saved.metaData);
        assertEquals(Long.valueOf(2L), this.screenshotDataDAO.getNumberOfEntriesForSession("session-uuid-13"));
    }

    @Test
    public void testSaveWithoutImageFormatAndMetadata() {
        final Result<Long> result = this.screenshotDataDAO.save("session-uuid-13", DAY_2 + 5000, null, null);
        assertNoError(result);

        final ScreenshotData saved = this.screenshotDataDAO.byPK(result.get()).get();
        assertNull(saved.imageFormat);
        assertNull(saved.metaData);
    }

    @Test
    public void testCreateNewAndSaveEntity() {
        final ScreenshotData data = new ScreenshotData(
                null, "session-uuid-13", DAY_2 + 5000, ImageFormat.PNG, "{\"a\":\"b\"}");

        Result<ScreenshotData> result = this.screenshotDataDAO.createNew(data);
        assertNoError(result);
        assertNotNull(result.get().id);
        assertEquals("session-uuid-13", result.get().sessionUUID);
        assertEquals(ImageFormat.PNG, result.get().imageFormat);

        // save always creates a new entry
        result = this.screenshotDataDAO.save(data);
        assertNoError(result);
        assertEquals(Long.valueOf(3L), this.screenshotDataDAO.getNumberOfEntriesForSession("session-uuid-13"));
    }

    @Test
    public void testDelete() {
        final Set<EntityKey> keys = new HashSet<>(Arrays.asList(
                new EntityKey(1001L, EntityType.SCREENSHOT_DATA),
                new EntityKey(1002L, EntityType.SCREENSHOT_DATA),
                new EntityKey(9999L, EntityType.SCREENSHOT_DATA),
                new EntityKey(1003L, EntityType.EXAM)));

        final Result<Collection<EntityKey>> result = this.screenshotDataDAO.delete(keys);
        assertNoError(result);
        assertEquals(
                new HashSet<>(Arrays.asList(
                        new EntityKey(1001L, EntityType.SCREENSHOT_DATA),
                        new EntityKey(1002L, EntityType.SCREENSHOT_DATA))),
                new HashSet<>(result.get()));

        assertEquals(ids(1003L), idsOfRecords(this.screenshotDataDAO.allOfSession("session-uuid-11").get()));
        assertEquals(Long.valueOf(2L), this.screenshotDataDAO.getNumberOfEntriesForSession("session-uuid-12"));
    }

    @Test
    public void testDeleteEmpty() {
        final Result<Collection<EntityKey>> result = this.screenshotDataDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<ScreenshotData> allMatching(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<ScreenshotData>> result = this.screenshotDataDAO.allMatching(filterMap, prePredicated);
        assertNoError(result);
        return result.get();
    }

    private Set<Long> search(final FilterMap filterMap) {
        final Result<Collection<ScreenshotDataRecord>> result = this.screenshotDataDAO.searchScreenshotData(filterMap);
        assertNoError(result);
        return idsOfRecords(result.get());
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static FilterMap.Builder groupFilter(final String groupIds) {
        return new FilterMap.Builder().put(Domain.SESSION.ATTR_GROUP_ID, groupIds);
    }

    private static Set<String> days(final List<Date> dates) {
        return dates.stream().map(Date::toString).collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> idsOfData(final Collection<ScreenshotData> data) {
        return data.stream().map(d -> d.id).collect(Collectors.toSet());
    }

    private static Set<Long> idsOfRecords(final Collection<ScreenshotDataRecord> records) {
        return records.stream().map(ScreenshotDataRecord::getId).collect(Collectors.toSet());
    }

    private static void assertNotFound(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected NoResourceFoundException but was: " + result.getError(),
                result.getError() instanceof NoResourceFoundException);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
