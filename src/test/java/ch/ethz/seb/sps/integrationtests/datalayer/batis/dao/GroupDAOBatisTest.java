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
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.domain.Domain;
import ch.ethz.seb.sps.domain.api.API;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.service.Group;
import ch.ethz.seb.sps.domain.model.service.GroupViewData;
import ch.ethz.seb.sps.server.datalayer.dao.EntityPrivilegeDAO;
import ch.ethz.seb.sps.server.datalayer.dao.GroupDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.SessionDAO;
import ch.ethz.seb.sps.server.datalayer.dao.impl.GroupDAOBatis;
import ch.ethz.seb.sps.server.weblayer.BadRequestException;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link GroupDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  exams: 1 (proctoring-test-data.sql, started in the past), 2 'Math Exam' (ended), 3 'Future Exam' (starts 2100),
 *         4 'Empty Exam' (no groups)
 *
 *  id | uuid         | name             | owner       | creation   | termination | exam
 *   1 | 3cfb99c0-..  | test_group       | super-admin | 0          | NULL        | 1     (proctoring-test-data.sql, with sessions)
 *   2 | 1cfb88c0-..  | exam_group       | super-admin | 1721743..  | NULL        | 1     (proctoring-test-data.sql, with sessions)
 *   3 | group-uuid-3 | Math Group A     | owner-1     | 1000       | NULL        | 2     (session 11 without screenshots)
 *   4 | group-uuid-4 | Math Group B     | owner-1     | 2000       | 5000        | 2
 *   5 | group-uuid-5 | Future Group     | owner-2     | 3000       | NULL        | 3
 *   6 | group-uuid-6 | Standalone Group | owner-2     | 4000       | NULL        | NULL
 *
 *  entity privileges: SEB_GROUP 3 -> user-1 (r), EXAM 2 -> user-2 (w), SEB_GROUP 5 -> user-3 (m)
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:group-test-data.sql" })
public class GroupDAOBatisTest extends DAOIntegrationTests {

    private static final String GROUP_1_UUID = "3cfb99c0-34a5-4ffd-a11c-6d9790b3f24c";
    private static final String GROUP_2_UUID = "1cfb88c0-34a5-4ffd-a11c-6d9790b3f24c";
    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L, 6L);

    @Autowired
    private GroupDAO groupDAO;
    @Autowired
    private EntityPrivilegeDAO entityPrivilegeDAO;
    @Autowired
    private SessionDAO sessionDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.SEB_GROUP, this.groupDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<Group> result = this.groupDAO.byPK(3L);
        assertNoError(result);

        final Group group = result.get();
        assertEquals(Long.valueOf(3L), group.id);
        assertEquals("group-uuid-3", group.uuid);
        assertEquals("Math Group A", group.name);
        assertEquals("math group description", group.description);
        assertEquals("owner-1", group.owner);
        assertEquals(Long.valueOf(1000L), group.creationTime);
        assertEquals(Long.valueOf(1000L), group.lastUpdateTime);
        assertNull(group.terminationTime);
        assertEquals(Long.valueOf(2L), group.exam_id);
        assertTrue(group.isActive());
    }

    @Test
    public void testByPKIncludesExamPrivileges() {
        // the privileges of a group are its own privileges plus the privileges of its exam
        final Group group3 = this.groupDAO.byPK(3L).get();
        assertEquals(
                new HashSet<>(Arrays.asList("SEB_GROUP:3:user-1:r", "EXAM:2:user-2:w")),
                privileges(group3));

        final Group group4 = this.groupDAO.byPK(4L).get();
        assertEquals(Collections.singleton("EXAM:2:user-2:w"), privileges(group4));

        final Group group5 = this.groupDAO.byPK(5L).get();
        assertEquals(Collections.singleton("SEB_GROUP:5:user-3:m"), privileges(group5));

        assertTrue(this.groupDAO.byPK(6L).get().entityPrivileges.isEmpty());
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.groupDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals(Long.valueOf(4L), this.groupDAO.byModelId("group-uuid-4").get().id);
        assertEquals("group-uuid-4", this.groupDAO.byModelId("4").get().uuid);
        assertNotFound(this.groupDAO.byModelId("unknown-uuid"));
        assertNotFound(this.groupDAO.byModelId("9999"));
    }

    @Test
    public void testModelIdToPK() {
        assertEquals(Long.valueOf(5L), this.groupDAO.modelIdToPK("group-uuid-5"));
        assertEquals(Long.valueOf(5L), this.groupDAO.modelIdToPK("5"));
    }

    @Test
    public void testModelIdToPKUnknownUUID() {
        // unknown uuid is logged and null is returned
        assertNull(this.groupDAO.modelIdToPK("unknown-uuid"));
    }

    @Test
    public void testExistsByUUID() {
        assertTrue(this.groupDAO.existsByUUID("group-uuid-3"));
        assertTrue(this.groupDAO.existsByUUID(GROUP_1_UUID));
        assertFalse(this.groupDAO.existsByUUID("3"));
        assertFalse(this.groupDAO.existsByUUID("unknown-uuid"));
    }

    @Test
    public void testIsActive() {
        assertTrue(this.groupDAO.isActive("group-uuid-3"));
        assertTrue(this.groupDAO.isActive("3"));
        assertFalse(this.groupDAO.isActive("group-uuid-4"));
        assertFalse(this.groupDAO.isActive("4"));
        assertFalse(this.groupDAO.isActive("9999"));
        assertFalse(this.groupDAO.isActive(null));
        assertFalse(this.groupDAO.isActive(" "));
    }

    @Test
    public void testIsActiveUnknownUUID() {
        assertFalse(this.groupDAO.isActive("unknown-uuid"));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<Group>> result = this.groupDAO.allOf(ids(3L, 6L, 9999L));
        assertNoError(result);
        assertEquals(ids(3L, 6L), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<Group>> result = this.groupDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.groupDAO.allOf((Set<Long>) null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllMatchingWithoutFilter() {
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testAllMatchingActive() {
        final FilterMap active = new FilterMap.Builder().put(API.ACTIVE_FILTER, "true").create();
        assertEquals(ids(1L, 2L, 3L, 5L, 6L), ids(allMatching(active, null)));

        final FilterMap inactive = new FilterMap.Builder().put(API.ACTIVE_FILTER, "false").create();
        assertEquals(ids(4L), ids(allMatching(inactive, null)));
    }

    @Test
    public void testAllMatchingName() {
        // name filter is a SQL wildcard (%name%)
        final FilterMap filterMap = new FilterMap.Builder().put(Domain.SEB_GROUP.ATTR_NAME, "Math").create();
        assertEquals(ids(3L, 4L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingExamId() {
        final FilterMap filterMap = new FilterMap.Builder().put(Domain.SEB_GROUP.ATTR_EXAM_ID, "2").create();
        assertEquals(ids(3L, 4L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingDescription() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.SEB_GROUP.ATTR_DESCRIPTION, "description")
                .create();
        assertEquals(ids(1L, 2L, 3L, 5L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingCreationTime() {
        // from and to time are applied to the creation time, both inclusive
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, "2000")
                .put(API.PARAM_TO_TIME, "3000")
                .create();
        assertEquals(ids(4L, 5L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingPrePredicated() {
        assertEquals(ids(3L, 5L), ids(allMatching(new FilterMap(), Arrays.asList(3L, 5L))));
        // an empty pre predicated collection means no restriction
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), Collections.emptyList())));
    }

    @Test
    public void testAllMatchingCombined() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.SEB_GROUP.ATTR_EXAM_ID, "2")
                .put(API.ACTIVE_FILTER, "true")
                .create();
        assertEquals(ids(3L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testGetAllOwnedIds() {
        final Result<Set<Long>> result = this.groupDAO.getAllOwnedIds("owner-1");
        assertNoError(result);
        assertEquals(ids(3L, 4L), result.get());
        assertTrue(this.groupDAO.getAllOwnedIds("unknown-owner").get().isEmpty());
    }

    @Test
    public void testGetAllOwnedEntityPKs() {
        final Result<Set<Long>> result = ((GroupDAOBatis) this.groupDAO).getAllOwnedEntityPKs("owner-2");
        assertNoError(result);
        assertEquals(ids(5L, 6L), result.get());
    }

    @Test
    public void testByGroupName() {
        // only active groups are considered
        final FilterMap filterMap = new FilterMap.Builder().put(API.PARAM_GROUP_NAME, "Math").create();
        Result<Collection<Group>> result = this.groupDAO.byGroupName(filterMap);
        assertNoError(result);
        assertEquals(ids(3L), ids(result.get()));

        result = this.groupDAO.byGroupName(new FilterMap());
        assertNoError(result);
        assertEquals(ids(1L, 2L, 3L, 5L, 6L), ids(result.get()));
    }

    @Test
    public void testByExamId() {
        Result<Collection<Group>> result = this.groupDAO.byExamId(2L);
        assertNoError(result);
        assertEquals(ids(3L, 4L), ids(result.get()));

        result = this.groupDAO.byExamId(4L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testByExamUUID() {
        Result<Collection<Group>> result = this.groupDAO.byExamUUID("exam-uuid-2");
        assertNoError(result);
        assertEquals(ids(3L, 4L), ids(result.get()));

        result = this.groupDAO.byExamUUID("a33d1f74-d5f2-47a3-8993-dc4d813bd4e4");
        assertNoError(result);
        assertEquals(ids(1L, 2L), ids(result.get()));

        result = this.groupDAO.byExamUUID("unknown-uuid");
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllIdsForExamsIds() {
        Result<Collection<Long>> result = this.groupDAO.allIdsForExamsIds(Arrays.asList(1L, 2L));
        assertNoError(result);
        assertEquals(ids(1L, 2L, 3L, 4L), new HashSet<>(result.get()));

        result = this.groupDAO.allIdsForExamsIds(Arrays.asList(4L, 9999L));
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetGroupIdsForExam() {
        Result<Collection<Long>> result = this.groupDAO.getGroupIdsForExam(2L);
        assertNoError(result);
        assertEquals(ids(3L, 4L), new HashSet<>(result.get()));

        result = this.groupDAO.getGroupIdsForExam(4L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testActiveGroupUUIDs() {
        final Result<Collection<String>> result = this.groupDAO.activeGroupUUIDs();
        assertNoError(result);
        assertEquals(
                new HashSet<>(Arrays.asList(GROUP_1_UUID, GROUP_2_UUID, "group-uuid-3", "group-uuid-5", "group-uuid-6")),
                new HashSet<>(result.get()));
    }

    @Test
    public void testNeedsUpdate() {
        assertFalse(this.groupDAO.needsUpdate("group-uuid-3", 1000L));
        assertTrue(this.groupDAO.needsUpdate("group-uuid-3", 999L));
        assertTrue(this.groupDAO.needsUpdate("unknown-uuid", 1000L));
    }

    // ---- group view data with exam ----------------------------------------------------------

    @Test
    public void testGetGroupWithExamData() {
        final Result<GroupViewData> result = this.groupDAO.getGroupWithExamData(3L);
        assertNoError(result);

        final GroupViewData group = result.get();
        assertEquals(Long.valueOf(3L), group.id);
        assertEquals("group-uuid-3", group.uuid);
        assertEquals("Math Group A", group.name);
        assertEquals("math group description", group.description);
        assertEquals("owner-1", group.owner);
        assertEquals(Long.valueOf(1000L), group.creationTime);
        assertEquals(Long.valueOf(1000L), group.lastUpdateTime);
        assertNull(group.terminationTime);
        assertEquals("exam-uuid-2", group.examViewData.uuid);
        assertEquals("Math Exam", group.examViewData.name);
        assertEquals(Long.valueOf(10000L), group.examViewData.startTime);
        assertEquals(Long.valueOf(20000L), group.examViewData.endTime);
    }

    @Test
    public void testGetGroupWithExamDataWithoutExam() {
        final Result<GroupViewData> result = this.groupDAO.getGroupWithExamData(6L);
        assertNoError(result);
        assertEquals("Standalone Group", result.get().name);
        assertNull(result.get().examViewData.uuid);
        assertNull(result.get().examViewData.name);
    }

    @Test
    public void testGetGroupWithExamDataNotFound() {
        assertTrue(this.groupDAO.getGroupWithExamData(9999L).hasError());
    }

    @Test
    public void testGetGroupIdsWithExamData() {
        // groups without exam are included (left join)
        assertEquals(ALL_IDS, groupIdsWithExamData(new FilterMap(), null));

        assertEquals(
                ids(3L, 4L),
                groupIdsWithExamData(new FilterMap.Builder().put(API.PARAM_EXAM_NAME, "Math").create(), null));
        assertEquals(
                ids(3L, 4L, 5L, 6L),
                groupIdsWithExamData(new FilterMap.Builder().put(API.PARAM_GROUP_NAME, "Group").create(), null));
        assertEquals(
                ids(4L),
                groupIdsWithExamData(new FilterMap.Builder().put(API.ACTIVE_FILTER, "false").create(), null));
        assertEquals(
                ids(1L, 2L, 3L, 5L),
                groupIdsWithExamData(
                        new FilterMap.Builder().put(Domain.SEB_GROUP.ATTR_DESCRIPTION, "description").create(),
                        null));
        assertEquals(ids(2L, 6L), groupIdsWithExamData(new FilterMap(), Arrays.asList(2L, 6L)));
    }

    @Test
    public void testGetGroupsWithExamDataDefault() {
        // default: only active groups of exams that already started
        assertEquals(ids(1L, 2L, 3L), groupsWithExamData(new FilterMap(), null));
    }

    @Test
    public void testGetGroupsWithExamDataIncludePastExams() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_INCLUDE_PAST_EXAMS, "true")
                .create();
        assertEquals(ids(1L, 2L, 3L, 4L), groupsWithExamData(filterMap, null));
    }

    @Test
    public void testGetGroupsWithExamDataIncludeUpcomingExams() {
        // groups without exam have no start time and are only included with upcoming exams
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_INCLUDE_UPCOMING_EXAMS, "true")
                .create();
        assertEquals(ids(1L, 2L, 3L, 5L, 6L), groupsWithExamData(filterMap, null));
    }

    @Test
    public void testGetGroupsWithExamDataIncludeAll() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_INCLUDE_PAST_EXAMS, "true")
                .put(API.PARAM_INCLUDE_UPCOMING_EXAMS, "true")
                .create();
        assertEquals(ALL_IDS, groupsWithExamData(filterMap, null));
        assertEquals(ids(4L, 5L), groupsWithExamData(filterMap, Arrays.asList(4L, 5L)));
        assertEquals(ALL_IDS, groupsWithExamData(filterMap, Collections.emptyList()));
    }

    @Test
    public void testGetGroupsWithExamDataMapsExam() {
        final GroupViewData group = this.groupDAO.getGroupsWithExamData(new FilterMap(), Arrays.asList(3L))
                .get()
                .iterator()
                .next();
        assertEquals("Math Group A", group.name);
        assertEquals("exam-uuid-2", group.examViewData.uuid);
        assertEquals("Math Exam", group.examViewData.name);
    }

    // ---- create -----------------------------------------------------------------------------

    @Test
    public void testCreateNewByName() {
        final long before = System.currentTimeMillis();
        final Result<Group> result = this.groupDAO.createNew("new-group");
        assertNoError(result);

        final Group created = result.get();
        assertNotNull(created.id);
        assertTrue(created.id > 6L);
        // the given name is used as uuid, name and description
        assertEquals("new-group", created.uuid);
        assertEquals("new-group", created.name);
        assertEquals("new-group", created.description);
        assertNull(created.owner);
        assertNull(created.exam_id);
        assertTrue(created.creationTime >= before);
        assertEquals(created.creationTime, created.lastUpdateTime);
        assertNull(created.terminationTime);
    }

    @Test
    public void testCreateNew() {
        final Group data = new Group(
                null, "new-uuid", "New Group", "new description", "owner-3", 9L, 9L, 9L, 4L);

        final Result<Group> result = this.groupDAO.createNew(data);
        assertNoError(result);

        final Group created = result.get();
        assertEquals("new-uuid", created.uuid);
        assertEquals("New Group", created.name);
        assertEquals("new description", created.description);
        assertEquals("owner-3", created.owner);
        assertEquals(Long.valueOf(4L), created.exam_id);
        // times are set by the DAO
        assertNotEquals(Long.valueOf(9L), created.creationTime);
        assertNull(created.terminationTime);

        assertEquals(ids(created.id), new HashSet<>(this.groupDAO.allIdsForExamsIds(Arrays.asList(4L)).get()));
    }

    @Test
    public void testCreateNewGeneratesUUID() {
        final Group data = new Group(null, null, "New Group", null, "owner-3", null, null, null, null);

        final Group created = this.groupDAO.createNew(data).get();
        assertNotNull(created.uuid);
        assertFalse(created.uuid.isBlank());
        assertTrue(this.groupDAO.existsByUUID(created.uuid));
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSaveByPK() {
        final long before = System.currentTimeMillis();
        final Group data = new Group(
                3L, "ignored-uuid", "Math Group A2", "new description", "ignored-owner", 9L, 9L, 9L, 5L);

        final Result<Group> result = this.groupDAO.save(data);
        assertNoError(result);

        final Group saved = result.get();
        // only name and description are changed
        assertEquals("Math Group A2", saved.name);
        assertEquals("new description", saved.description);
        assertTrue(saved.lastUpdateTime >= before);
        assertEquals("group-uuid-3", saved.uuid);
        assertEquals("owner-1", saved.owner);
        assertEquals(Long.valueOf(1000L), saved.creationTime);
        assertNull(saved.terminationTime);
        assertEquals(Long.valueOf(2L), saved.exam_id);

        assertEquals("Math Group B", this.groupDAO.byPK(4L).get().name);
    }

    @Test
    public void testSaveByUUID() {
        final Group data = new Group(null, "group-uuid-6", "Renamed", null, null, null, null, null, null);

        final Result<Group> result = this.groupDAO.save(data);
        assertNoError(result);
        assertEquals(Long.valueOf(6L), result.get().id);
        assertEquals("Renamed", result.get().name);
        assertNull(result.get().description);
    }

    @Test
    public void testSaveUnknown() {
        Result<Group> result = this.groupDAO.save(
                new Group(null, "unknown-uuid", "name", null, null, null, null, null, null));
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof BadRequestException);

        result = this.groupDAO.save(new Group(9999L, null, "name", null, null, null, null, null, null));
        assertNotFound(result);
    }

    // ---- activation -------------------------------------------------------------------------

    @Test
    public void testSetActive() {
        final long before = System.currentTimeMillis();
        final EntityKey key = new EntityKey("group-uuid-3", EntityType.SEB_GROUP);

        Result<EntityKey> result = this.groupDAO.setActive(key, false);
        assertNoError(result);
        assertEquals(key, result.get());

        Group group = this.groupDAO.byPK(3L).get();
        assertNotNull(group.terminationTime);
        assertTrue(group.terminationTime >= before);
        assertTrue(group.lastUpdateTime >= before);
        assertFalse(this.groupDAO.isActive("group-uuid-3"));
        assertNull(this.groupDAO.byPK(5L).get().terminationTime);

        result = this.groupDAO.setActive(key, true);
        assertNoError(result);
        group = this.groupDAO.byPK(3L).get();
        assertNull(group.terminationTime);
        assertTrue(this.groupDAO.isActive("group-uuid-3"));
    }

    @Test
    public void testSetActiveEntity() {
        final Group inactive = this.groupDAO.byPK(4L).get();
        final Result<Group> result = this.groupDAO.setActive(inactive, true);
        assertNoError(result);
        assertNull(result.get().terminationTime);
    }

    @Test
    public void testSetActiveUnknown() {
        assertNotFound(this.groupDAO.setActive(new EntityKey("unknown-uuid", EntityType.SEB_GROUP), false));
    }

    @Test
    public void testApplyActivationForAllOfExam() {
        final long before = System.currentTimeMillis();

        Result<Collection<EntityKey>> result = this.groupDAO.applyActivationForAllOfExam(2L, false);
        assertNoError(result);
        assertEquals(
                new HashSet<>(Arrays.asList(
                        new EntityKey(3L, EntityType.SEB_GROUP),
                        new EntityKey(4L, EntityType.SEB_GROUP))),
                new HashSet<>(result.get()));

        assertTrue(this.groupDAO.byPK(3L).get().terminationTime >= before);
        assertTrue(this.groupDAO.byPK(4L).get().terminationTime >= before);
        // groups of other exams are untouched
        assertEquals(ids(1L, 2L, 5L, 6L), ids(allMatching(
                new FilterMap.Builder().put(API.ACTIVE_FILTER, "true").create(), null)));

        result = this.groupDAO.applyActivationForAllOfExam(2L, true);
        assertNoError(result);
        assertNull(this.groupDAO.byPK(3L).get().terminationTime);
        assertNull(this.groupDAO.byPK(4L).get().terminationTime);
    }

    @Test
    public void testApplyActivationForAllOfExamWithoutGroups() {
        final Result<Collection<EntityKey>> result = this.groupDAO.applyActivationForAllOfExam(4L, false);
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        // no other group is touched
        assertEquals(ids(1L, 2L, 3L, 5L, 6L), ids(allMatching(
                new FilterMap.Builder().put(API.ACTIVE_FILTER, "true").create(), null)));
        assertEquals(Long.valueOf(1000L), this.groupDAO.byPK(3L).get().lastUpdateTime);
    }

    @Test
    public void testMarkGroupsForUpdate() {
        final long before = System.currentTimeMillis();

        final Result<Collection<String>> result = this.groupDAO.markGroupsForUpdate(2L);
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList("group-uuid-3", "group-uuid-4")), new HashSet<>(result.get()));

        assertTrue(this.groupDAO.byPK(3L).get().lastUpdateTime >= before);
        assertTrue(this.groupDAO.byPK(4L).get().lastUpdateTime >= before);
        assertTrue(this.groupDAO.needsUpdate("group-uuid-3", 1000L));
        // other groups are untouched
        assertEquals(Long.valueOf(3000L), this.groupDAO.byPK(5L).get().lastUpdateTime);
    }

    @Test
    public void testMarkGroupsForUpdateWithoutGroups() {
        final Result<Collection<String>> result = this.groupDAO.markGroupsForUpdate(4L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.groupDAO.delete("group-uuid-3");
        assertNoError(result);
        assertEquals(Collections.singletonList(new EntityKey("group-uuid-3", EntityType.SEB_GROUP)), result.get());

        assertNotFound(this.groupDAO.byPK(3L));
        // sessions and entity privileges of the group are deleted too
        assertTrue(this.sessionDAO.allSessionUUIDsByGroupId(3L).get().isEmpty());
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.SEB_GROUP, 3L).get().isEmpty());

        // others are untouched, also the privileges of the exam
        assertEquals(ids(1L, 2L, 4L, 5L, 6L), ids(allMatching(new FilterMap(), null)));
        assertEquals(1, this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 2L).get().size());
        assertEquals(1, this.entityPrivilegeDAO.getEntityPrivileges(EntityType.SEB_GROUP, 5L).get().size());
    }

    @Test
    public void testDeleteByPK() {
        final Result<Collection<EntityKey>> result = this.groupDAO.delete("5");
        assertNoError(result);
        assertNotFound(this.groupDAO.byPK(5L));
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.SEB_GROUP, 5L).get().isEmpty());
    }

    @Test
    public void testMassDeleteUnsupported() {
        final Result<Collection<EntityKey>> result =
                this.groupDAO.delete(Collections.singleton(new EntityKey(6L, EntityType.SEB_GROUP)));
        assertTrue(result.hasError());
        assertFalse(this.groupDAO.byPK(6L).hasError());
    }

    @Test
    public void testScheduledDelete() {
        this.groupDAO.scheduledDelete("group-uuid-5");

        assertNotFound(this.groupDAO.byPK(5L));
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.SEB_GROUP, 5L).get().isEmpty());
        assertEquals(ids(1L, 2L, 3L, 4L, 6L), ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testScheduledDeleteWithSessionsFails() {
        // sessions must be deleted before, otherwise the foreign key constraint fails
        try {
            this.groupDAO.scheduledDelete("group-uuid-3");
            fail("Expected an exception because group 3 still has a session");
        } catch (final Exception e) {
            // expected
        }

        // everything is rolled back
        assertFalse(this.groupDAO.byPK(3L).hasError());
        assertEquals(1, this.entityPrivilegeDAO.getEntityPrivileges(EntityType.SEB_GROUP, 3L).get().size());
        assertEquals(1, this.sessionDAO.allSessionUUIDsByGroupId(3L).get().size());
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<Group> allMatching(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<Group>> result = this.groupDAO.allMatching(filterMap, prePredicated);
        assertNoError(result);
        return result.get();
    }

    private Set<Long> groupIdsWithExamData(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<Long>> result = this.groupDAO.getGroupIdsWithExamData(filterMap, prePredicated);
        assertNoError(result);
        return new HashSet<>(result.get());
    }

    private Set<Long> groupsWithExamData(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<GroupViewData>> result = this.groupDAO.getGroupsWithExamData(filterMap, prePredicated);
        assertNoError(result);
        return result.get().stream().map(g -> g.id).collect(Collectors.toSet());
    }

    private static Set<String> privileges(final Group group) {
        return group.entityPrivileges.stream()
                .map(p -> p.entityType + ":" + p.entityId + ":" + p.userUUID + ":" + p.privileges)
                .collect(Collectors.toSet());
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<Group> groups) {
        return groups.stream().map(g -> g.id).collect(Collectors.toSet());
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
