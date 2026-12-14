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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.joda.time.DateTimeZone;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringRunner;

import ch.ethz.seb.sps.domain.Domain;
import ch.ethz.seb.sps.domain.api.API;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.user.AuditLog;
import ch.ethz.seb.sps.domain.model.user.AuditLog.AuditLogType;
import ch.ethz.seb.sps.domain.model.user.UserAccount;
import ch.ethz.seb.sps.domain.model.user.UserInfo;
import ch.ethz.seb.sps.server.ScreenProctoringServer;
import ch.ethz.seb.sps.server.datalayer.dao.AuditLogDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.impl.AuditLogDAOBatis;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link AuditLogDAOBatis}.
 * <p>
 * Starts a server instance with the "test" profile (H2 in-memory DB) like ServiceTest_PROCTORING does.
 * Before each test the schema is recreated and the audit log test data is applied:
 * <pre>
 *  id | user_uuid   | timestamp | activity_type | entity_type | entity_id
 *   1 | user-uuid-1 | 1000      | CREATE        | EXAM        | 1
 *   2 | user-uuid-1 | 2000      | MODIFY        | EXAM        | 1
 *   3 | user-uuid-2 | 3000      | LOGIN         | USER        | 2
 *   4 | user-uuid-2 | 4000      | DELETE        | SEB_GROUP   | 3
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:audit-log-test-data.sql"})
public class AuditLogDAOBatisTest extends DAOIntegrationTests {

    private static final int INITIAL_LOG_COUNT = 4;
    private static final String TEST_USER_UUID = "test-user-uuid";
    private static final Long TEST_USER_ID = 42L;

    @Autowired
    private AuditLogDAO auditLogDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.AUDIT_LOG, this.auditLogDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<AuditLog> result = this.auditLogDAO.byPK(1L);
        assertNoError(result);

        final AuditLog auditLog = result.get();
        assertEquals(Long.valueOf(1L), auditLog.id);
        assertEquals("user-uuid-1", auditLog.userUUID);
        assertEquals("", auditLog.username);
        assertEquals(Long.valueOf(1000L), auditLog.timestamp);
        assertEquals(AuditLogType.CREATE, auditLog.activityType);
        assertEquals(EntityType.EXAM, auditLog.entityType);
        assertEquals("1", auditLog.entityId);
        assertEquals("created exam 1", auditLog.message);
    }

    @Test
    public void testByPKNotFound() {
        final Result<AuditLog> result = this.auditLogDAO.byPK(9999L);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof NoResourceFoundException);
    }

    @Test
    public void testAllOf() {
        final Result<Collection<AuditLog>> result = this.auditLogDAO.allOf(new HashSet<>(Arrays.asList(1L, 3L)));
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(1L, 3L)), ids(result.get()));
    }

    @Test
    public void testAllOfSkipsUnknownIds() {
        final Result<Collection<AuditLog>> result =
                this.auditLogDAO.allOf(new HashSet<>(Arrays.asList(2L, 9999L)));
        assertNoError(result);
        assertEquals(Collections.singleton(2L), ids(result.get()));
    }

    @Test
    public void testAllOfEmpty() {
        final Result<Collection<AuditLog>> result = this.auditLogDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllMatchingWithoutFilter() {
        final Collection<AuditLog> all = allLogs();
        assertEquals(INITIAL_LOG_COUNT, all.size());
        assertEquals(new HashSet<>(Arrays.asList(1L, 2L, 3L, 4L)), ids(all));
    }

    @Test
    public void testAllMatchingFromTime() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, "2000")
                .create();

        final Result<Collection<AuditLog>> result = this.auditLogDAO.allMatching(filterMap, null);
        assertNoError(result);
        // from time is inclusive
        assertEquals(new HashSet<>(Arrays.asList(2L, 3L, 4L)), ids(result.get()));
    }

    @Test
    public void testAllMatchingToTime() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_TO_TIME, "3000")
                .create();

        final Result<Collection<AuditLog>> result = this.auditLogDAO.allMatching(filterMap, null);
        assertNoError(result);
        // to time is exclusive
        assertEquals(new HashSet<>(Arrays.asList(1L, 2L)), ids(result.get()));
    }

    @Test
    public void testAllMatchingFromToTime() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, "1500")
                .put(API.PARAM_TO_TIME, "3500")
                .create();

        final Result<Collection<AuditLog>> result = this.auditLogDAO.allMatching(filterMap, null);
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(2L, 3L)), ids(result.get()));
    }

    @Test
    public void testAllMatchingNoMatch() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, "5000")
                .create();

        final Result<Collection<AuditLog>> result = this.auditLogDAO.allMatching(filterMap, null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllMatchingUserUUID() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.AUDIT_LOG.ATTR_USER_UUID, "user-uuid-2")
                .create();

        final Result<Collection<AuditLog>> result = this.auditLogDAO.allMatching(filterMap, null);
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(3L, 4L)), ids(result.get()));
    }

    @Test
    public void testGetAllOwnedIds() {
        final Result<Set<Long>> result = this.auditLogDAO.getAllOwnedIds("user-uuid-1");
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- write functions --------------------------------------------------------------------

    @Test
    public void testLog() {
        final UserInfo user = testUser();
        final long before = System.currentTimeMillis();

        final Result<UserInfo> result = this.auditLogDAO.log(user, AuditLogType.ACTIVATE, user);
        assertNoError(result);
        assertSame(user, result.get());

        final AuditLog auditLog = singleNewLog();
        assertEquals(TEST_USER_UUID, auditLog.userUUID);
        assertEquals(AuditLogType.ACTIVATE, auditLog.activityType);
        assertEquals(EntityType.USER, auditLog.entityType);
        assertEquals(String.valueOf(TEST_USER_ID), auditLog.entityId);
        assertTrue(auditLog.timestamp >= before);
        assertTrue(auditLog.timestamp <= System.currentTimeMillis());
        // message is "<name> = <entity as pretty JSON>"
        assertTrue(auditLog.message.startsWith("Test = "));
        assertTrue(auditLog.message.contains(TEST_USER_UUID));
    }

    @Test
    public void testLogTruncatesLongMessage() {
        final UserInfo user = testUser();
        final StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            longName.append('x');
        }
        final UserInfo userWithLongName = new UserInfo(
                TEST_USER_ID, TEST_USER_UUID, longName.toString(), "User", "testuser", "test@example.com",
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("ADMIN"), 0L, 0L, null, null);

        final Result<UserInfo> result = this.auditLogDAO.log(user, AuditLogType.MODIFY, userWithLongName);
        assertNoError(result);

        final AuditLog auditLog = singleNewLog();
        assertTrue(auditLog.message.length() <= 4000);
    }

    @Test
    public void testLogLogin() {
        final UserInfo user = testUser();
        this.auditLogDAO.logLogin(user);

        final AuditLog auditLog = singleNewLog();
        assertEquals(TEST_USER_UUID, auditLog.userUUID);
        assertEquals(AuditLogType.LOGIN, auditLog.activityType);
        assertEquals(EntityType.USER, auditLog.entityType);
        assertEquals(String.valueOf(TEST_USER_ID), auditLog.entityId);
    }

    @Test
    public void testLogLogout() {
        final UserInfo user = testUser();
        this.auditLogDAO.logLogout(user);

        final AuditLog auditLog = singleNewLog();
        assertEquals(TEST_USER_UUID, auditLog.userUUID);
        assertEquals(AuditLogType.LOGOUT, auditLog.activityType);
        assertEquals(EntityType.USER, auditLog.entityType);
        assertEquals(String.valueOf(TEST_USER_ID), auditLog.entityId);
    }

    @Test
    public void testLogRegisterAccount() {
        final UserInfo user = testUser();
        final Result<UserAccount> result = this.auditLogDAO.logRegisterAccount(user);
        assertNoError(result);
        assertSame(user, result.get());

        final AuditLog auditLog = singleNewLog();
        assertEquals(TEST_USER_UUID, auditLog.userUUID);
        assertEquals(AuditLogType.REGISTER, auditLog.activityType);
        assertEquals(EntityType.USER, auditLog.entityType);
        assertEquals(String.valueOf(TEST_USER_ID), auditLog.entityId);
    }

    @Test
    public void testLogCreate() {
        final UserInfo user = testUser();
        final Result<UserInfo> result = this.auditLogDAO.logCreate(user, user);
        assertNoError(result);
        assertSame(user, result.get());

        final AuditLog auditLog = singleNewLog();
        assertEquals(AuditLogType.CREATE, auditLog.activityType);
        assertEquals(EntityType.USER, auditLog.entityType);
        assertEquals(String.valueOf(TEST_USER_ID), auditLog.entityId);
    }

    @Test
    public void testLogModify() {
        final UserInfo user = testUser();
        final Result<UserInfo> result = this.auditLogDAO.logModify(user, user);
        assertNoError(result);
        assertSame(user, result.get());

        final AuditLog auditLog = singleNewLog();
        assertEquals(AuditLogType.MODIFY, auditLog.activityType);
        assertEquals(EntityType.USER, auditLog.entityType);
        assertEquals(String.valueOf(TEST_USER_ID), auditLog.entityId);
    }

    @Test
    public void testLogDelete() {
        final UserInfo user = testUser();
        final Result<UserInfo> result = this.auditLogDAO.logDelete(user, user);
        assertNoError(result);
        assertSame(user, result.get());

        final AuditLog auditLog = singleNewLog();
        assertEquals(AuditLogType.DELETE, auditLog.activityType);
        assertEquals(EntityType.USER, auditLog.entityType);
        assertEquals(String.valueOf(TEST_USER_ID), auditLog.entityId);
    }

    @Test
    public void testLogDeleted() {
        final UserInfo user = testUser();
        final List<EntityKey> keys = Arrays.asList(
                new EntityKey(10L, EntityType.EXAM),
                new EntityKey(11L, EntityType.EXAM));

        final Result<Collection<EntityKey>> result = this.auditLogDAO.logDeleted(user, keys, EntityType.EXAM);
        assertNoError(result);
        assertSame(keys, result.get());

        final AuditLog auditLog = singleNewLog();
        assertEquals(TEST_USER_UUID, auditLog.userUUID);
        assertEquals(AuditLogType.DELETE, auditLog.activityType);
        assertEquals(EntityType.EXAM, auditLog.entityType);
        assertEquals("-1", auditLog.entityId);
        // message is the JSON of the given entity keys
        assertTrue(auditLog.message.contains("10"));
        assertTrue(auditLog.message.contains("11"));
        assertTrue(auditLog.message.contains(EntityType.EXAM.name()));
    }

    @Test
    public void testLogDeletedEmptyOrNull() {
        final UserInfo user = testUser();

        Result<Collection<EntityKey>> result =
                this.auditLogDAO.logDeleted(user, Collections.emptyList(), EntityType.EXAM);
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.auditLogDAO.logDeleted(user, null, EntityType.EXAM);
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        // nothing has been written
        assertEquals(INITIAL_LOG_COUNT, allLogs().size());
    }

    @Test
    public void testCreateNew() {
        final AuditLog data = new AuditLog(
                77L,
                TEST_USER_UUID,
                "testuser",
                null,
                AuditLogType.MODIFY, // createNew always writes CREATE as activity type
                EntityType.EXAM,
                "77",
                "some message");

        final Result<AuditLog> result = this.auditLogDAO.createNew(data);
        assertNoError(result);
        assertSame(data, result.get());

        final AuditLog auditLog = singleNewLog();
        assertEquals(TEST_USER_UUID, auditLog.userUUID);
        assertEquals(AuditLogType.CREATE, auditLog.activityType);
        assertEquals(EntityType.EXAM, auditLog.entityType);
        assertEquals("77", auditLog.entityId);
        assertNotNull(auditLog.timestamp);
        // message is "<username> = <entity as pretty JSON>"
        assertTrue(auditLog.message.startsWith("testuser = "));
        assertTrue(auditLog.message.contains("some message"));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSave() {
        this.auditLogDAO.save(this.auditLogDAO.byPK(1L).get());
    }

    @Test
    public void testDelete() {
        final Set<EntityKey> keys = new HashSet<>(Arrays.asList(
                new EntityKey(1L, EntityType.AUDIT_LOG),
                new EntityKey(3L, EntityType.AUDIT_LOG)));

        final Result<Collection<EntityKey>> result = this.auditLogDAO.delete(keys);
        assertNoError(result);
        assertEquals(keys, new HashSet<>(result.get()));

        assertTrue(this.auditLogDAO.byPK(1L).hasError());
        assertTrue(this.auditLogDAO.byPK(3L).hasError());
        assertEquals(new HashSet<>(Arrays.asList(2L, 4L)), ids(allLogs()));
    }

    @Test
    public void testDeleteIgnoresOtherEntityTypes() {
        final Set<EntityKey> keys = new HashSet<>(Arrays.asList(
                new EntityKey(1L, EntityType.EXAM),
                new EntityKey(2L, EntityType.AUDIT_LOG)));

        final Result<Collection<EntityKey>> result = this.auditLogDAO.delete(keys);
        assertNoError(result);
        assertEquals(
                Collections.singleton(new EntityKey(2L, EntityType.AUDIT_LOG)),
                new HashSet<>(result.get()));

        assertEquals(new HashSet<>(Arrays.asList(1L, 3L, 4L)), ids(allLogs()));
    }

    @Test
    public void testDeleteEmpty() {
        final Result<Collection<EntityKey>> result = this.auditLogDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(INITIAL_LOG_COUNT, allLogs().size());
    }

    // ---- helper -----------------------------------------------------------------------------

    private UserInfo testUser() {
        return new UserInfo(
                TEST_USER_ID,
                TEST_USER_UUID,
                "Test",
                "User",
                "testuser",
                "test@example.com",
                Locale.ENGLISH,
                DateTimeZone.UTC,
                Collections.singleton("ADMIN"),
                0L,
                0L,
                null,
                null);
    }

    private Collection<AuditLog> allLogs() {
        final Result<Collection<AuditLog>> result = this.auditLogDAO.allMatching(new FilterMap(), null);
        assertNoError(result);
        return result.get();
    }

    /** Asserts that exactly one log entry was added to the initial test data and returns it */
    private AuditLog singleNewLog() {
        final List<AuditLog> newLogs = allLogs()
                .stream()
                .filter(l -> l.id > INITIAL_LOG_COUNT)
                .collect(Collectors.toList());
        assertEquals(1, newLogs.size());
        return newLogs.get(0);
    }

    private static Set<Long> ids(final Collection<AuditLog> logs) {
        return logs.stream().map(l -> l.id).collect(Collectors.toSet());
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
