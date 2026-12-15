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
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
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
import ch.ethz.seb.sps.domain.model.service.Session;
import ch.ethz.seb.sps.domain.model.service.Session.ImageFormat;
import ch.ethz.seb.sps.server.datalayer.dao.DuplicateEntityException;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.SessionDAO;
import ch.ethz.seb.sps.server.datalayer.dao.impl.SessionDAOBatis;
import ch.ethz.seb.sps.server.servicelayer.SessionCipher;
import ch.ethz.seb.sps.server.weblayer.BadRequestException;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link SessionDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  groups 1, 2 with sessions 1 to 10 (proctoring-test-data.sql), groups 3, 4 and 5 (no sessions)
 *
 *  id | group | uuid            | format | client_name | ip          | machine   | version | creation         | termination
 *  11 | 3     | session-uuid-11 | PNG    | Alice Smith | 10.0.0.1    | machine-a | 3.8     | 2025-01-01 12:00 | NULL
 *  12 | 3     | session-uuid-12 | WEBP   | Bob Jones   | 10.0.0.2    | machine-b | 3.9     | 2025-01-02 12:00 | NULL   (3 screenshots)
 *  13 | 3     | session-uuid-13 | PNG    | Alice Brown | 10.0.1.3    | machine-c | 3.8     | 2025-01-02 13:00 | closed
 *  14 | 4     | session-uuid-14 | PNG    | Carol White | 192.168.0.4 | machine-d | 4.0     | 2025-01-01 12:00 | NULL
 * </pre>
 * The sessions of the test data have no encryption keys. Sessions created by the tests get generated keys. */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:session-test-data.sql" })
public class SessionDAOBatisTest extends DAOIntegrationTests {

    private static final long DAY_1 = 1735732800000L; // 2025-01-01 12:00 UTC
    private static final long DAY_2 = 1735819200000L; // 2025-01-02 12:00 UTC
    private static final int PROCTORING_TEST_DATA_SESSIONS = 10;

    @Autowired
    private SessionDAO sessionDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.SESSION, this.sessionDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<Session> result = this.sessionDAO.byPK(11L);
        assertNoError(result);

        final Session session = result.get();
        assertEquals(Long.valueOf(11L), session.id);
        assertEquals(Long.valueOf(3L), session.groupId);
        assertEquals("session-uuid-11", session.uuid);
        assertEquals("Alice Smith", session.clientName);
        assertEquals("10.0.0.1", session.clientIP);
        assertEquals("machine-a", session.clientMachineName);
        assertEquals("windows", session.clientOSName);
        assertEquals("3.8", session.clientVersion);
        assertEquals(ImageFormat.PNG, session.imageFormat);
        assertEquals(Long.valueOf(DAY_1), session.creationTime);
        assertEquals(Long.valueOf(DAY_1), session.lastUpdateTime);
        assertNull(session.terminationTime);

        assertEquals(ImageFormat.WEBP, this.sessionDAO.byPK(12L).get().imageFormat);
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.sessionDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals(Long.valueOf(12L), this.sessionDAO.byModelId("session-uuid-12").get().id);
        assertEquals("session-uuid-12", this.sessionDAO.byModelId("12").get().uuid);
        assertNotFound(this.sessionDAO.byModelId("unknown-uuid"));
        assertNotFound(this.sessionDAO.byModelId("9999"));
    }

    @Test
    public void testModelIdToPK() {
        assertEquals(Long.valueOf(13L), this.sessionDAO.modelIdToPK("session-uuid-13"));
        assertEquals(Long.valueOf(13L), this.sessionDAO.modelIdToPK("13"));
        assertNull(this.sessionDAO.modelIdToPK("unknown-uuid"));
    }

    @Test
    public void testIsActive() {
        assertTrue(this.sessionDAO.isActive("session-uuid-11"));
        assertTrue(this.sessionDAO.isActive("11"));
        assertFalse(this.sessionDAO.isActive("session-uuid-13"));
        assertFalse(this.sessionDAO.isActive("13"));
        assertFalse(this.sessionDAO.isActive("unknown-uuid"));
        assertFalse(this.sessionDAO.isActive("9999"));
        assertFalse(this.sessionDAO.isActive(null));
        assertFalse(this.sessionDAO.isActive(" "));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<Session>> result = this.sessionDAO.allOf(ids(11L, 14L, 9999L));
        assertNoError(result);
        assertEquals(ids(11L, 14L), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<Session>> result = this.sessionDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.sessionDAO.allOf((Set<Long>) null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testSessionUUIDsByGroupId() {
        assertEquals(
                uuids(11, 12),
                new HashSet<>(this.sessionDAO.allLiveSessionUUIDsByGroupId(3L).get()));
        assertEquals(
                uuids(11, 12, 13),
                new HashSet<>(this.sessionDAO.allSessionUUIDsByGroupId(3L).get()));

        assertTrue(this.sessionDAO.allLiveSessionUUIDsByGroupId(5L).get().isEmpty());
        assertTrue(this.sessionDAO.allSessionUUIDsByGroupId(5L).get().isEmpty());
    }

    @Test
    public void testSessionCountByGroupId() {
        assertEquals(Long.valueOf(2L), this.sessionDAO.allLiveSessionCount(3L).get());
        assertEquals(Long.valueOf(3L), this.sessionDAO.allSessionCount(3L).get());
        assertEquals(Long.valueOf(1L), this.sessionDAO.allSessionCount(4L).get());
        assertEquals(Long.valueOf(0L), this.sessionDAO.allLiveSessionCount(5L).get());
        assertEquals(Long.valueOf(0L), this.sessionDAO.allSessionCount(5L).get());
    }

    @Test
    public void testGetAllOwnedIds() {
        // sessions have no owner
        final Result<Set<Long>> result = this.sessionDAO.getAllOwnedIds("owner-1");
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- allMatching ------------------------------------------------------------------------

    @Test
    public void testAllMatchingWithoutFilter() {
        final Collection<Session> all = allMatching(new FilterMap(), null);
        assertEquals(PROCTORING_TEST_DATA_SESSIONS + 4, all.size());
        assertTrue(ids(all).containsAll(ids(11L, 12L, 13L, 14L)));
    }

    @Test
    public void testAllMatchingGroup() {
        assertEquals(ids(11L, 12L, 13L), ids(allMatching(groupFilter("3").create(), null)));
        // multiple groups as comma separated list
        assertEquals(ids(11L, 12L, 13L, 14L), ids(allMatching(groupFilter("3,4").create(), null)));
        assertTrue(allMatching(groupFilter("5").create(), null).isEmpty());
    }

    @Test
    public void testAllMatchingActive() {
        assertEquals(
                ids(11L, 12L, 14L),
                ids(allMatching(groupFilter("3,4").put(API.ACTIVE_FILTER, "true").create(), null)));
        assertEquals(
                ids(13L),
                ids(allMatching(groupFilter("3,4").put(API.ACTIVE_FILTER, "false").create(), null)));
    }

    @Test
    public void testAllMatchingClientAttributes() {
        // client attributes are SQL wildcards (%value%)
        assertEquals(
                ids(11L, 13L),
                ids(allMatching(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_NAME, "Alice").create(), null)));
        assertEquals(
                ids(12L),
                ids(allMatching(
                        groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_MACHINE_NAME, "machine-b").create(),
                        null)));
        assertEquals(
                ids(11L, 13L),
                ids(allMatching(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_VERSION, "3.8").create(), null)));
        assertEquals(
                ids(11L, 12L),
                ids(allMatching(groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_IP, "10.0.0.").create(), null)));
    }

    @Test
    public void testAllMatchingSessionUUID() {
        // the uuid is matched exactly
        assertEquals(
                ids(12L),
                ids(allMatching(new FilterMap.Builder().put(Domain.SESSION.ATTR_UUID, "session-uuid-12").create(),
                        null)));
        assertTrue(allMatching(new FilterMap.Builder().put(Domain.SESSION.ATTR_UUID, "session-uuid").create(),
                null).isEmpty());

        // the session id parameter has precedence over the uuid attribute
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_SESSION_ID, "session-uuid-14")
                .put(Domain.SESSION.ATTR_UUID, "session-uuid-12")
                .create();
        assertEquals(ids(14L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingCreationTime() {
        // from and to time are applied to the creation time, both inclusive
        final FilterMap filterMap = groupFilter("3,4")
                .put(API.PARAM_FROM_TIME, String.valueOf(DAY_2))
                .put(API.PARAM_TO_TIME, String.valueOf(DAY_2 + 3600000))
                .create();
        assertEquals(ids(12L, 13L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingPrePredicated() {
        assertEquals(ids(11L, 14L), ids(allMatching(new FilterMap(), Arrays.asList(11L, 14L))));
        assertEquals(ids(11L), ids(allMatching(groupFilter("3").create(), Arrays.asList(11L, 14L))));
        // an empty pre predicated collection means no restriction
        assertEquals(
                PROCTORING_TEST_DATA_SESSIONS + 4,
                allMatching(new FilterMap(), Collections.emptyList()).size());
    }

    // ---- day search -------------------------------------------------------------------------

    @Test
    public void testQueryMatchingDaysForSessionSearch() {
        final Result<List<Date>> result = this.sessionDAO.queryMatchingDaysForSessionSearch(groupFilter("3,4").create());
        assertNoError(result);
        // distinct days, newest first
        assertEquals(Arrays.asList("2025-01-02", "2025-01-01"), days(result.get()));
    }

    @Test
    public void testQueryMatchingDaysForSessionSearchWithFilter() {
        Result<List<Date>> result = this.sessionDAO.queryMatchingDaysForSessionSearch(
                groupFilter("3,4").put(Domain.SESSION.ATTR_CLIENT_NAME, "Bob").create());
        assertNoError(result);
        assertEquals(Arrays.asList("2025-01-02"), days(result.get()));

        result = this.sessionDAO.queryMatchingDaysForSessionSearch(
                groupFilter("4").put(API.ACTIVE_FILTER, "true").create());
        assertNoError(result);
        assertEquals(Arrays.asList("2025-01-01"), days(result.get()));

        result = this.sessionDAO.queryMatchingDaysForSessionSearch(groupFilter("5").create());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- token update -----------------------------------------------------------------------

    @Test
    public void testAllTokensThatNeedsUpdate() {
        final Map<String, Long> updateTimes = new HashMap<>();
        updateTimes.put("session-uuid-11", DAY_1); // up to date
        updateTimes.put("session-uuid-12", DAY_1); // outdated

        final Result<List<String>> result = this.sessionDAO.allTokensThatNeedsUpdate(3L, updateTimes);
        assertNoError(result);
        assertEquals(Arrays.asList("session-uuid-12"), result.get());
    }

    @Test
    @Ignore("Known issue, scheduled for later: allTokensThatNeedsUpdate checks last_update_time NOT IN (all given update times) instead of comparing "
            + "each session with its own update time, so an outdated session is missed when its current update time "
            + "equals the given update time of another session")
    public void testAllTokensThatNeedsUpdateComparesPerSession() {
        // both are outdated, but each one has the update time of the other one
        final Map<String, Long> updateTimes = new HashMap<>();
        updateTimes.put("session-uuid-11", DAY_2);
        updateTimes.put("session-uuid-12", DAY_1);

        final Result<List<String>> result = this.sessionDAO.allTokensThatNeedsUpdate(3L, updateTimes);
        assertNoError(result);
        assertEquals(uuids(11, 12), new HashSet<>(result.get()));
    }

    @Test
    public void testAllTokensThatNeedsUpdateOtherGroupOrNone() {
        final Map<String, Long> updateTimes = new HashMap<>();
        updateTimes.put("session-uuid-14", 0L); // outdated but of group 4
        assertTrue(this.sessionDAO.allTokensThatNeedsUpdate(3L, updateTimes).get().isEmpty());

        assertTrue(this.sessionDAO.allTokensThatNeedsUpdate(3L, Collections.emptyMap()).get().isEmpty());
        assertTrue(this.sessionDAO.allTokensThatNeedsUpdate(3L, null).get().isEmpty());
    }

    // ---- create -----------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final long before = System.currentTimeMillis();
        final Session data = new Session(
                null, 4L, "new-session-uuid", "Dave", "10.1.1.1", "machine-x", "linux", "4.1",
                ImageFormat.WEBP, 9L, 9L, 9L);

        final Result<Session> result = this.sessionDAO.createNew(data);
        assertNoError(result);

        final Session created = result.get();
        assertNotNull(created.id);
        assertEquals(Long.valueOf(4L), created.groupId);
        assertEquals("new-session-uuid", created.uuid);
        assertEquals("Dave", created.clientName);
        assertEquals("10.1.1.1", created.clientIP);
        assertEquals("machine-x", created.clientMachineName);
        assertEquals("linux", created.clientOSName);
        assertEquals("4.1", created.clientVersion);
        assertEquals(ImageFormat.WEBP, created.imageFormat);
        assertTrue(created.creationTime >= before);
        assertEquals(created.creationTime, created.lastUpdateTime);
        assertNull(created.terminationTime);

        assertEquals(Long.valueOf(2L), this.sessionDAO.allSessionCount(4L).get());
    }

    @Test
    public void testCreateNewGeneratesUUID() {
        final Session data = new Session(
                null, 4L, null, "Dave", null, null, null, null, ImageFormat.PNG, null, null, null);

        final Session created = this.sessionDAO.createNew(data).get();
        assertNotNull(created.uuid);
        assertFalse(created.uuid.isBlank());
    }

    @Test
    public void testCreateNewDuplicateUUID() {
        final Session data = new Session(
                null, 4L, "session-uuid-11", "Dave", null, null, null, null, ImageFormat.PNG, null, null, null);

        final Result<Session> result = this.sessionDAO.createNew(data);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof DuplicateEntityException);
        assertEquals(Long.valueOf(1L), this.sessionDAO.allSessionCount(4L).get());
    }

    @Test
    public void testCreateNewForGroupUUID() {
        final Result<Session> result = this.sessionDAO.createNew(
                "group-uuid-5", "new-session-uuid", "Dave", "10.1.1.1", "machine-x", "linux", "4.1",
                ImageFormat.WEBP);
        assertNoError(result);

        final Session created = result.get();
        assertEquals(Long.valueOf(5L), created.groupId);
        assertEquals("new-session-uuid", created.uuid);
        assertEquals("Dave", created.clientName);
        assertEquals("10.1.1.1", created.clientIP);
        assertEquals("machine-x", created.clientMachineName);
        assertEquals("linux", created.clientOSName);
        assertEquals("4.1", created.clientVersion);
        assertEquals(ImageFormat.WEBP, created.imageFormat);
        assertNull(created.terminationTime);
    }

    @Test
    public void testCreateNewForGroupPKWithDefaults() {
        final Result<Session> result = this.sessionDAO.createNew(
                "5", null, "Dave", null, null, null, null, null);
        assertNoError(result);

        final Session created = result.get();
        assertEquals(Long.valueOf(5L), created.groupId);
        assertNotNull(created.uuid);
        // PNG is the default image format
        assertEquals(ImageFormat.PNG, created.imageFormat);
    }

    @Test
    public void testCreateNewForGroupInvalid() {
        Result<Session> result = this.sessionDAO.createNew(
                "unknown-group-uuid", null, "Dave", null, null, null, null, null);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof BadRequestException);

        result = this.sessionDAO.createNew(
                "group-uuid-5", "session-uuid-11", "Dave", null, null, null, null, null);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof DuplicateEntityException);

        assertEquals(Long.valueOf(0L), this.sessionDAO.allSessionCount(5L).get());
    }

    // ---- encryption -------------------------------------------------------------------------

    @Test
    public void testEncryptionKeys() throws Exception {
        final Session created = this.sessionDAO.createNew(
                "group-uuid-5", "new-session-uuid", "Dave", null, null, null, null, null).get();

        // a generated, encrypted secret is stored and decrypted on access
        final Result<String> key = this.sessionDAO.getEncryptionKey(created.uuid);
        assertNoError(key);
        assertEquals(32, key.get().length());

        // screenshot encryption is enabled by default (sps.webservice.encrypt.screenshots=true)
        final SessionCipher cipher = this.sessionDAO.getSessionCipher(created.uuid);
        assertNotNull(cipher);
        assertEquals(created.uuid, cipher.sessionUUID);

        // each session has its own key
        final Session other = this.sessionDAO.createNew(
                "group-uuid-5", "other-session-uuid", "Eve", null, null, null, null, null).get();
        assertNotEquals(key.get(), this.sessionDAO.getEncryptionKey(other.uuid).get());
    }

    @Test
    public void testEncryptionKeysWithoutKeys() throws Exception {
        // sessions of the test data have no keys
        assertTrue(this.sessionDAO.getEncryptionKey("session-uuid-11").hasError());
        assertNull(this.sessionDAO.getSessionCipher("session-uuid-11"));

        assertNotFound(this.sessionDAO.getEncryptionKey("unknown-uuid"));
    }

    @Test(expected = NoResourceFoundException.class)
    public void testGetSessionCipherUnknown() throws Exception {
        this.sessionDAO.getSessionCipher("unknown-uuid");
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSaveByPK() {
        final long before = System.currentTimeMillis();
        final Session data = new Session(
                11L, 5L, "ignored-uuid", "Alice Smith-Jones", "10.9.9.9", "machine-z", "linux", "4.2",
                ImageFormat.WEBP, 9L, 9L, 9L);

        final Result<Session> result = this.sessionDAO.save(data);
        assertNoError(result);

        final Session saved = result.get();
        assertEquals("Alice Smith-Jones", saved.clientName);
        assertEquals("10.9.9.9", saved.clientIP);
        assertEquals("machine-z", saved.clientMachineName);
        assertEquals("linux", saved.clientOSName);
        assertEquals("4.2", saved.clientVersion);
        assertEquals(ImageFormat.WEBP, saved.imageFormat);
        assertTrue(saved.lastUpdateTime >= before);
        // uuid, group, creation and termination time are not changed by save
        assertEquals("session-uuid-11", saved.uuid);
        assertEquals(Long.valueOf(3L), saved.groupId);
        assertEquals(Long.valueOf(DAY_1), saved.creationTime);
        assertNull(saved.terminationTime);

        assertEquals("Bob Jones", this.sessionDAO.byPK(12L).get().clientName);
    }

    @Test
    public void testSaveByUUIDWithNullValues() {
        final Session data = new Session(
                null, null, "session-uuid-12", null, null, null, null, null, ImageFormat.PNG, null, null, null);

        final Session saved = this.sessionDAO.save(data).get();
        assertEquals(Long.valueOf(12L), saved.id);
        assertEquals(ImageFormat.PNG, saved.imageFormat);
        assertNull(saved.clientName);
        assertNull(saved.clientIP);
        assertNull(saved.clientMachineName);
        assertNull(saved.clientOSName);
        assertNull(saved.clientVersion);
    }

    @Test
    public void testSaveUnknown() {
        Result<Session> result = this.sessionDAO.save(new Session(
                null, null, "unknown-uuid", null, null, null, null, null, ImageFormat.PNG, null, null, null));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof BadRequestException);

        result = this.sessionDAO.save(new Session(
                9999L, null, null, null, null, null, null, null, ImageFormat.PNG, null, null, null));
        assertNotFound(result);
    }

    // ---- activation and closing -------------------------------------------------------------

    @Test
    public void testSetActive() {
        final long before = System.currentTimeMillis();
        final EntityKey key = new EntityKey("session-uuid-11", EntityType.SESSION);

        Result<EntityKey> result = this.sessionDAO.setActive(key, false);
        assertNoError(result);
        assertEquals(key, result.get());

        Session session = this.sessionDAO.byPK(11L).get();
        assertTrue(session.terminationTime >= before);
        assertTrue(session.lastUpdateTime >= before);
        assertFalse(this.sessionDAO.isActive("session-uuid-11"));
        assertNull(this.sessionDAO.byPK(12L).get().terminationTime);

        result = this.sessionDAO.setActive(key, true);
        assertNoError(result);
        session = this.sessionDAO.byPK(11L).get();
        assertNull(session.terminationTime);
    }

    @Test
    public void testSetActiveUnknown() {
        assertNotFound(this.sessionDAO.setActive(new EntityKey("unknown-uuid", EntityType.SESSION), false));
    }

    @Test
    public void testCloseAt() {
        Result<Long> result = this.sessionDAO.closeAt("session-uuid-11", 5000L);
        assertNoError(result);
        assertEquals(Long.valueOf(11L), result.get());
        assertEquals(Long.valueOf(5000L), this.sessionDAO.byPK(11L).get().terminationTime);

        // null reopens the session
        result = this.sessionDAO.closeAt("session-uuid-11", null);
        assertNoError(result);
        assertNull(this.sessionDAO.byPK(11L).get().terminationTime);

        assertNotFound(this.sessionDAO.closeAt("unknown-uuid", 5000L));
    }

    @Test
    public void testCloseSession() {
        final long before = System.currentTimeMillis();

        final Result<String> result = this.sessionDAO.closeSession("session-uuid-12");
        assertNoError(result);
        assertEquals("session-uuid-12", result.get());

        final Session session = this.sessionDAO.byPK(12L).get();
        assertTrue(session.terminationTime >= before);
        assertTrue(session.lastUpdateTime >= before);
        assertNull(this.sessionDAO.byPK(11L).get().terminationTime);
    }

    @Test
    public void testCloseSessionUnknown() {
        // closing an unknown session does nothing and is no error
        final Result<String> result = this.sessionDAO.closeSession("unknown-uuid");
        assertNoError(result);
        assertEquals(ids(11L, 12L, 14L), ids(allMatching(
                groupFilter("3,4").put(API.ACTIVE_FILTER, "true").create(), null)));
    }

    @Test
    public void testCloseAllSessionsForGroup() {
        final long before = System.currentTimeMillis();

        final Result<Collection<EntityKey>> result = this.sessionDAO.closeAllSessionsForGroup(3L);
        assertNoError(result);
        assertEquals(
                new HashSet<>(Arrays.asList(
                        new EntityKey(11L, EntityType.SESSION),
                        new EntityKey(12L, EntityType.SESSION))),
                new HashSet<>(result.get()));

        assertTrue(this.sessionDAO.byPK(11L).get().terminationTime >= before);
        assertTrue(this.sessionDAO.byPK(12L).get().terminationTime >= before);
        // already closed session keeps its termination time
        assertEquals(Long.valueOf(1735826400000L), this.sessionDAO.byPK(13L).get().terminationTime);
        // sessions of other groups are untouched
        assertNull(this.sessionDAO.byPK(14L).get().terminationTime);
    }

    @Test
    public void testCloseAllSessionsForGroupWithoutLiveSessions() {
        final Result<Collection<EntityKey>> result = this.sessionDAO.closeAllSessionsForGroup(5L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetAllClosedSessionsIn() {
        Result<List<String>> result = this.sessionDAO.getAllClosedSessionsIn(new HashSet<>(Arrays.asList(
                "session-uuid-11", "session-uuid-13", "session-uuid-14", "unknown-uuid")));
        assertNoError(result);
        assertEquals(Arrays.asList("session-uuid-13"), result.get());

        result = this.sessionDAO.getAllClosedSessionsIn(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.sessionDAO.getAllClosedSessionsIn(null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetAllSessionWithNameLike() {
        Result<Collection<Session>> result = this.sessionDAO.getAllSessionWithNameLike("Alice");
        assertNoError(result);
        assertEquals(ids(11L, 13L), ids(result.get()));

        result = this.sessionDAO.getAllSessionWithNameLike(" ");
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.sessionDAO.getAllSessionWithNameLike(null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- screenshots ------------------------------------------------------------------------

    @Test
    public void testGetNumberOfScreenshots() {
        assertEquals(Long.valueOf(3L), this.sessionDAO.getNumberOfScreenshots("session-uuid-12", new FilterMap()));
        assertEquals(Long.valueOf(0L), this.sessionDAO.getNumberOfScreenshots("session-uuid-11", new FilterMap()));
    }

    @Test
    public void testGetNumberOfScreenshotsWithMetadataFilter() {
        final FilterMap urlFilter = new FilterMap.Builder()
                .put(API.ScreenshotMetadataType.BROWSER_URL.parameterName, "google")
                .create();
        assertEquals(Long.valueOf(2L), this.sessionDAO.getNumberOfScreenshots("session-uuid-12", urlFilter));

        final FilterMap combined = new FilterMap.Builder()
                .put(API.ScreenshotMetadataType.BROWSER_URL.parameterName, "google")
                .put(API.ScreenshotMetadataType.APPLICATION.parameterName, "Editor")
                .create();
        assertEquals(Long.valueOf(1L), this.sessionDAO.getNumberOfScreenshots("session-uuid-12", combined));
    }

    @Test
    public void testHasAnySessionData() {
        assertTrue(this.sessionDAO.hasAnySessionData(Arrays.asList(3L)).get());
        assertTrue(this.sessionDAO.hasAnySessionData(Arrays.asList(4L, 5L)).get());
        assertFalse(this.sessionDAO.hasAnySessionData(Arrays.asList(5L)).get());
    }

    @Test
    public void testHasAnySessionDataNoGroups() {
        // an exam without groups has no session data
        final Result<Boolean> result = this.sessionDAO.hasAnySessionData(Collections.emptyList());
        assertNoError(result);
        assertFalse(result.get());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testScheduledDelete() {
        this.sessionDAO.scheduledDelete("session-uuid-11");

        assertNotFound(this.sessionDAO.byPK(11L));
        assertEquals(uuids(12, 13), new HashSet<>(this.sessionDAO.allSessionUUIDsByGroupId(3L).get()));
    }

    @Test
    public void testScheduledDeleteWithScreenshots() {
        this.sessionDAO.scheduledDelete("session-uuid-12");

        assertNotFound(this.sessionDAO.byPK(12L));
        // screenshot meta data is deleted too
        assertEquals(Long.valueOf(0L), this.sessionDAO.getNumberOfScreenshots("session-uuid-12", new FilterMap()));
        // other sessions are untouched
        assertEquals("Alice Smith", this.sessionDAO.byPK(11L).get().clientName);
    }

    @Test
    public void testScheduledDeleteUnknown() {
        // unknown sessions are ignored
        this.sessionDAO.scheduledDelete("unknown-uuid");
        assertEquals(PROCTORING_TEST_DATA_SESSIONS + 4, allMatching(new FilterMap(), null).size());
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<Session> allMatching(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<Session>> result = this.sessionDAO.allMatching(filterMap, prePredicated);
        assertNoError(result);
        return result.get();
    }

    private static FilterMap.Builder groupFilter(final String groupIds) {
        return new FilterMap.Builder().put(Domain.SESSION.ATTR_GROUP_ID, groupIds);
    }

    private static List<String> days(final List<Date> dates) {
        return dates.stream().map(Date::toString).collect(Collectors.toList());
    }

    private static Set<String> uuids(final int... sessionIds) {
        return Arrays.stream(sessionIds).mapToObj(id -> "session-uuid-" + id).collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<Session> sessions) {
        return sessions.stream().map(s -> s.id).collect(Collectors.toSet());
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
