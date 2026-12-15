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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.domain.Domain;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.service.ScheduledDelete;
import ch.ethz.seb.sps.domain.model.service.ScheduledDeleteInfo;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.ScheduledDeleteDAO;
import ch.ethz.seb.sps.server.datalayer.dao.impl.ScheduledDeleteDAOBatis;
import ch.ethz.seb.sps.utils.Nullable;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link ScheduledDeleteDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  id | state    | delete_due | schedule | start | end  | owner
 *   1 | FINISHED | 1000       | 500      | 1100  | 1200 | owner-1
 *   2 | PENDING  | 5000       | 4000     | NULL  | NULL | owner-2
 *   3 | FINISHED | 3000       | 2000     | 3100  | 3200 | owner-1
 *
 *  info id | scheduled delete | state   | exam        | deletion info                   | error
 *   1      | 1                | DELETED | exam-uuid-1 | {"exam":"Exam 1","groups":"2"}  | NULL
 *   2      | 1                | ERROR   | exam-uuid-2 | NULL                            | failed to delete
 *   3      | 2                | PENDING | exam-uuid-3 | {"exam":"Exam 3"}               | NULL
 *   4      | 2                | PENDING | exam-uuid-4 | 'no json' (invalid)             | NULL
 * </pre>
 * The ScheduledDeleteTask that processes pending deletes runs the first time 30 minutes after startup
 * and does not interfere with these tests. */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:scheduled-delete-test-data.sql" })
public class ScheduledDeleteDAOBatisTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L);

    @Autowired
    private ScheduledDeleteDAO scheduledDeleteDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.SCHEDULED_DELETE, this.scheduledDeleteDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ScheduledDelete> result = this.scheduledDeleteDAO.byPK(1L);
        assertNoError(result);

        final ScheduledDelete delete = result.get();
        assertEquals(Long.valueOf(1L), delete.id());
        assertEquals(ScheduledDelete.State.FINISHED, delete.state());
        assertEquals(Long.valueOf(1000L), delete.deleteDueTime());
        assertEquals(Long.valueOf(500L), delete.scheduleTime());
        assertEquals(Long.valueOf(1100L), delete.startTime());
        assertEquals(Long.valueOf(1200L), delete.endTime());
        assertEquals("owner-1", delete.ownerUUID());

        // with all infos
        final Map<Long, ScheduledDeleteInfo> infos = infosById(delete);
        assertEquals(ids(1L, 2L), infos.keySet());

        final ScheduledDeleteInfo deleted = infos.get(1L);
        assertEquals(Long.valueOf(1L), deleted.scheduledDeleteId());
        assertEquals(ScheduledDeleteInfo.State.DELETED, deleted.state());
        assertEquals("exam-uuid-1", deleted.examUUID());
        assertEquals(map("exam", "Exam 1", "groups", "2"), deleted.deletionInfo());
        assertNull(deleted.errorInfo());

        final ScheduledDeleteInfo error = infos.get(2L);
        assertEquals(ScheduledDeleteInfo.State.ERROR, error.state());
        assertEquals("exam-uuid-2", error.examUUID());
        assertTrue(error.deletionInfo().isEmpty());
        assertEquals("failed to delete", error.errorInfo());
    }

    @Test
    public void testByPKInvalidDeletionInfo() {
        // invalid deletion info JSON is mapped to an empty deletion info
        final ScheduledDeleteInfo info = infosById(this.scheduledDeleteDAO.byPK(2L).get()).get(4L);
        assertEquals("exam-uuid-4", info.examUUID());
        assertTrue(info.deletionInfo().isEmpty());
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.scheduledDeleteDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals(Long.valueOf(3L), this.scheduledDeleteDAO.byModelId("3").get().id());
        assertNotFound(this.scheduledDeleteDAO.byModelId("9999"));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ScheduledDelete>> result = this.scheduledDeleteDAO.allOf(ids(1L, 3L, 9999L));
        assertNoError(result);
        assertEquals(ids(1L, 3L), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<ScheduledDelete>> result = this.scheduledDeleteDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.scheduledDeleteDAO.allOf((Set<Long>) null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllMatchingWithoutFilter() {
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap())));
    }

    @Test
    public void testAllMatchingState() {
        assertEquals(
                ids(2L),
                ids(allMatching(filter(Domain.SCHEDULED_DELETE.ATTR_STATE, ScheduledDelete.State.PENDING.name()))));
        assertEquals(
                ids(1L, 3L),
                ids(allMatching(filter(Domain.SCHEDULED_DELETE.ATTR_STATE, ScheduledDelete.State.FINISHED.name()))));
    }

    @Test
    public void testAllMatchingDeleteDueTime() {
        // all with delete due time older or equal than the given time
        assertEquals(
                ids(1L, 3L),
                ids(allMatching(filter(Domain.SCHEDULED_DELETE.ATTR_DELETE_DUE_TIME, "3000"))));
        assertTrue(allMatching(filter(Domain.SCHEDULED_DELETE.ATTR_DELETE_DUE_TIME, "999")).isEmpty());
    }

    @Test
    public void testGetAllOwnedIds() {
        final Result<Set<Long>> result = this.scheduledDeleteDAO.getAllOwnedIds("owner-1");
        assertNoError(result);
        assertEquals(ids(1L, 3L), result.get());
        assertTrue(this.scheduledDeleteDAO.getAllOwnedIds("unknown-owner").get().isEmpty());
    }

    @Test
    public void testGetDeleteReadyForProcessing() {
        final Result<Nullable<ScheduledDelete>> result = this.scheduledDeleteDAO.getDeleteReadyForProcessing();
        assertNoError(result);
        assertFalse(result.get().isNull());
        assertEquals(Long.valueOf(2L), result.get().getElement().id());
        assertEquals(2, result.get().getElement().info().size());
    }

    @Test
    public void testGetDeleteReadyForProcessingNone() {
        this.scheduledDeleteDAO.startProcessing(2L);

        final Result<Nullable<ScheduledDelete>> result = this.scheduledDeleteDAO.getDeleteReadyForProcessing();
        assertNoError(result);
        assertTrue(result.get().isNull());
    }

    // ---- create -----------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final ScheduledDelete data = new ScheduledDelete(
                null, ScheduledDelete.State.FINISHED, 9000L, 8000L, 1L, 2L, "owner-3",
                Arrays.asList(
                        new ScheduledDeleteInfo(
                                null, null, null, "exam-uuid-5", map("exam", "Exam 5"), null),
                        new ScheduledDeleteInfo(
                                null, null, ScheduledDeleteInfo.State.ERROR, "exam-uuid-6", null, "some error")));

        final Result<ScheduledDelete> result = this.scheduledDeleteDAO.createNew(data);
        assertNoError(result);

        final ScheduledDelete created = result.get();
        assertNotNull(created.id());
        // a new scheduled delete is always pending and not started yet
        assertEquals(ScheduledDelete.State.PENDING, created.state());
        assertEquals(Long.valueOf(9000L), created.deleteDueTime());
        assertEquals(Long.valueOf(8000L), created.scheduleTime());
        assertNull(created.startTime());
        assertNull(created.endTime());
        assertEquals("owner-3", created.ownerUUID());

        final Map<String, ScheduledDeleteInfo> infos = created.info().stream()
                .collect(Collectors.toMap(ScheduledDeleteInfo::examUUID, Function.identity()));
        assertEquals(new HashSet<>(Arrays.asList("exam-uuid-5", "exam-uuid-6")), infos.keySet());

        // info without state is pending
        final ScheduledDeleteInfo info5 = infos.get("exam-uuid-5");
        assertEquals(created.id(), info5.scheduledDeleteId());
        assertEquals(ScheduledDeleteInfo.State.PENDING, info5.state());
        assertEquals(map("exam", "Exam 5"), info5.deletionInfo());
        assertNull(info5.errorInfo());

        // the given info state and error info is used
        final ScheduledDeleteInfo info6 = infos.get("exam-uuid-6");
        assertEquals(ScheduledDeleteInfo.State.ERROR, info6.state());
        assertTrue(info6.deletionInfo().isEmpty());
        assertEquals("some error", info6.errorInfo());
    }

    @Test
    public void testCreateNewWithoutInfo() {
        final ScheduledDelete data = new ScheduledDelete(
                null, null, 9000L, 8000L, null, null, "owner-3", null);

        final Result<ScheduledDelete> result = this.scheduledDeleteDAO.createNew(data);
        assertNoError(result);
        assertTrue(result.get().info().isEmpty());
        assertEquals(ids(result.get().id()), this.scheduledDeleteDAO.getAllOwnedIds("owner-3").get());
    }

    @Test
    public void testSaveUnsupported() {
        final ScheduledDelete delete = this.scheduledDeleteDAO.byPK(1L).get();
        assertTrue(this.scheduledDeleteDAO.save(delete).hasError());
    }

    // ---- processing -------------------------------------------------------------------------

    @Test
    public void testStartAndEndProcessing() {
        final long before = System.currentTimeMillis();

        this.scheduledDeleteDAO.startProcessing(2L);
        ScheduledDelete delete = this.scheduledDeleteDAO.byPK(2L).get();
        assertEquals(ScheduledDelete.State.RUNNING, delete.state());
        assertTrue(delete.startTime() >= before);
        assertNull(delete.endTime());

        this.scheduledDeleteDAO.endProcessing(2L);
        delete = this.scheduledDeleteDAO.byPK(2L).get();
        assertEquals(ScheduledDelete.State.FINISHED, delete.state());
        assertTrue(delete.endTime() >= delete.startTime());

        // others are untouched
        assertEquals(Long.valueOf(1100L), this.scheduledDeleteDAO.byPK(1L).get().startTime());
    }

    @Test
    public void testSingleDeletionWithoutError() {
        this.scheduledDeleteDAO.startSingleDeletion(3L);
        assertEquals(ScheduledDeleteInfo.State.RUNNING, info(2L, 3L).state());
        assertEquals(ScheduledDeleteInfo.State.PENDING, info(2L, 4L).state());

        this.scheduledDeleteDAO.endSingleDeletion(3L, null);
        final ScheduledDeleteInfo info = info(2L, 3L);
        assertEquals(ScheduledDeleteInfo.State.DELETED, info.state());
        assertNull(info.errorInfo());
    }

    @Test
    public void testSingleDeletionWithError() {
        this.scheduledDeleteDAO.startSingleDeletion(4L);
        this.scheduledDeleteDAO.endSingleDeletion(4L, "deletion failed");

        final ScheduledDeleteInfo info = info(2L, 4L);
        assertEquals(ScheduledDeleteInfo.State.ERROR, info.state());
        assertEquals("deletion failed", info.errorInfo());
    }

    @Test
    public void testSingleDeletionTruncatesLongError() {
        this.scheduledDeleteDAO.endSingleDeletion(4L, StringUtils.repeat('x', 5000));

        final ScheduledDeleteInfo info = info(2L, 4L);
        assertEquals(ScheduledDeleteInfo.State.ERROR, info.state());
        assertEquals(4000, info.errorInfo().length());
        assertTrue(info.errorInfo().endsWith("..."));
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Set<EntityKey> keys = new HashSet<>(Arrays.asList(
                new EntityKey(1L, EntityType.SCHEDULED_DELETE),
                new EntityKey(2L, EntityType.SCHEDULED_DELETE),
                new EntityKey(3L, EntityType.EXAM)));

        final Result<Collection<EntityKey>> result = this.scheduledDeleteDAO.delete(keys);
        assertNoError(result);
        assertEquals(
                new HashSet<>(Arrays.asList(
                        new EntityKey(1L, EntityType.SCHEDULED_DELETE),
                        new EntityKey(2L, EntityType.SCHEDULED_DELETE))),
                new HashSet<>(result.get()));

        // infos are deleted too
        assertEquals(ids(3L), ids(allMatching(new FilterMap())));
        assertNotFound(this.scheduledDeleteDAO.byPK(1L));
        assertTrue(this.scheduledDeleteDAO.getDeleteReadyForProcessing().get().isNull());
    }

    @Test
    public void testDeleteEmpty() {
        final Result<Collection<EntityKey>> result = this.scheduledDeleteDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap())));
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<ScheduledDelete> allMatching(final FilterMap filterMap) {
        final Result<Collection<ScheduledDelete>> result = this.scheduledDeleteDAO.allMatching(filterMap);
        assertNoError(result);
        return result.get();
    }

    private ScheduledDeleteInfo info(final Long scheduledDeleteId, final Long infoId) {
        return infosById(this.scheduledDeleteDAO.byPK(scheduledDeleteId).get()).get(infoId);
    }

    private static Map<Long, ScheduledDeleteInfo> infosById(final ScheduledDelete delete) {
        return delete.info().stream().collect(Collectors.toMap(ScheduledDeleteInfo::id, Function.identity()));
    }

    private static Map<String, String> map(final String... keyValues) {
        final Map<String, String> result = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            result.put(keyValues[i], keyValues[i + 1]);
        }
        return result;
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<ScheduledDelete> deletes) {
        return deletes.stream().map(ScheduledDelete::id).collect(Collectors.toSet());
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
