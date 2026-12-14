/*
 * Copyright (c) 2025 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.integrationtests.datalayer.batis.dao;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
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
import ch.ethz.seb.sps.domain.model.service.Exam;
import ch.ethz.seb.sps.domain.model.user.EntityPrivilege;
import ch.ethz.seb.sps.server.datalayer.dao.AdditionalAttributesDAO;
import ch.ethz.seb.sps.server.datalayer.dao.DuplicateEntityException;
import ch.ethz.seb.sps.server.datalayer.dao.EntityPrivilegeDAO;
import ch.ethz.seb.sps.server.datalayer.dao.ExamDAO;
import ch.ethz.seb.sps.server.datalayer.dao.GroupDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.impl.ExamDAOBatis;
import ch.ethz.seb.sps.server.weblayer.BadRequestException;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link ExamDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  id | uuid        | name          | owner       | supporter               | creation | termination | start         | end           | inst
 *   1 | a33d1f74-.. | test exam 01  | super-admin | ''                      | 17098..  | NULL        | 1709890124393 | 1709890124397 | 1     (proctoring-test-data.sql)
 *   2 | exam-uuid-2 | Math Exam     | owner-1     | supporter-1,supporter-2 | 1000     | NULL        | 10000         | 20000         | 1
 *   3 | exam-uuid-3 | Physics Exam  | owner-1     | NULL                    | 2000     | NULL        | 30000         | NULL          | 2
 *   4 | exam-uuid-4 | Old Math Exam | owner-2     | NULL                    | 3000     | 5000        | 40000         | 50000         | 2
 *   5 | 12345       | Olat Exam     | owner-2     | supporter-3             | 4000     | NULL        | 60000         | NULL          | NULL
 *
 *  groups:                exam 1 -> groups 1, 2 (with sessions), exam 3 -> group 3 (no sessions)
 *  entity privileges:     EXAM 2 -> user-1 (r), EXAM 3 -> user-2 (w), EXAM 1 -> user-3 (r)
 *  additional attributes: EXAM 2 -> attr=value2, EXAM 3 -> attr=value3
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:exam-test-data.sql" })
public class ExamDAOBatisTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L, 5L);

    @Autowired
    private ExamDAO examDAO;
    @Autowired
    private GroupDAO groupDAO;
    @Autowired
    private EntityPrivilegeDAO entityPrivilegeDAO;
    @Autowired
    private AdditionalAttributesDAO additionalAttributesDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.EXAM, this.examDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<Exam> result = this.examDAO.byPK(2L);
        assertNoError(result);

        final Exam exam = result.get();
        assertEquals(Long.valueOf(2L), exam.id);
        assertEquals("exam-uuid-2", exam.uuid);
        assertEquals("Math Exam", exam.name);
        assertEquals("math description", exam.description);
        assertEquals("http://lms/exam/2", exam.url);
        assertEquals("MOODLE", exam.type);
        assertEquals("owner-1", exam.owner);
        assertEquals(Arrays.asList("supporter-1", "supporter-2"), new ArrayList<>(exam.supporter));
        assertEquals(Long.valueOf(1000L), exam.creationTime);
        assertEquals(Long.valueOf(1000L), exam.lastUpdateTime);
        assertNull(exam.terminationTime);
        assertEquals(Long.valueOf(10000L), exam.startTime);
        assertEquals(Long.valueOf(20000L), exam.endTime);
        assertEquals(Long.valueOf(1L), exam.institutionId);
        assertTrue(exam.isActive());
    }

    @Test
    public void testByPKWithoutSupporterAndWithPrivileges() {
        final Exam exam = this.examDAO.byPK(3L).get();
        assertTrue(exam.supporter.isEmpty());
        assertNull(exam.endTime);

        assertEquals(1, exam.entityPrivileges.size());
        final EntityPrivilege privilege = exam.entityPrivileges.iterator().next();
        assertEquals(EntityType.EXAM, privilege.entityType);
        assertEquals(Long.valueOf(3L), privilege.entityId);
        assertEquals("user-2", privilege.userUUID);
        assertEquals("w", privilege.privileges);

        assertTrue(this.examDAO.byPK(4L).get().entityPrivileges.isEmpty());
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.examDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals(Long.valueOf(3L), this.examDAO.byModelId("exam-uuid-3").get().id);
        assertEquals("exam-uuid-3", this.examDAO.byModelId("3").get().uuid);
        // numeric exam uuid is resolved as uuid, not as PK (SEBSP-192)
        assertEquals(Long.valueOf(5L), this.examDAO.byModelId("12345").get().id);
    }

    @Test
    public void testByModelIdNotFound() {
        assertNotFound(this.examDAO.byModelId("unknown-uuid"));
        assertNotFound(this.examDAO.byModelId("9999"));
    }

    @Test
    public void testModelIdToPK() {
        assertEquals(Long.valueOf(2L), this.examDAO.modelIdToPK("exam-uuid-2"));
        assertEquals(Long.valueOf(2L), this.examDAO.modelIdToPK("2"));
        // SEBSP-192: an existing numeric uuid wins over the PK interpretation
        assertEquals(Long.valueOf(5L), this.examDAO.modelIdToPK("12345"));
        // no exam with that uuid and not a number
        assertNull(this.examDAO.modelIdToPK("unknown-uuid"));
    }

    @Test
    public void testExistsByUUID() {
        assertTrue(this.examDAO.existsByUUID("exam-uuid-2"));
        assertTrue(this.examDAO.existsByUUID("12345"));
        assertFalse(this.examDAO.existsByUUID("2"));
        assertFalse(this.examDAO.existsByUUID("unknown-uuid"));
    }

    @Test
    public void testIsActive() {
        assertTrue(this.examDAO.isActive("exam-uuid-2"));
        assertTrue(this.examDAO.isActive("2"));
        assertTrue(this.examDAO.isActive("12345"));
        assertFalse(this.examDAO.isActive("exam-uuid-4"));
        assertFalse(this.examDAO.isActive("4"));
        assertFalse(this.examDAO.isActive("unknown-uuid"));
        assertFalse(this.examDAO.isActive("9999"));
        assertFalse(this.examDAO.isActive(null));
        assertFalse(this.examDAO.isActive(" "));
    }

    @Test
    public void testIsExamRunning() {
        assertTrue(this.examDAO.isExamRunning(2L));
        assertTrue(this.examDAO.isExamRunning(3L));
        assertFalse(this.examDAO.isExamRunning(4L));
        assertFalse(this.examDAO.isExamRunning(9999L));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<Exam>> result = this.examDAO.allOf(ids(2L, 4L, 9999L));
        assertNoError(result);
        assertEquals(ids(2L, 4L), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<Exam>> result = this.examDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.examDAO.allOf((Set<Long>) null);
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
        assertEquals(ids(1L, 2L, 3L, 5L), ids(allMatching(active, null)));

        final FilterMap inactive = new FilterMap.Builder().put(API.ACTIVE_FILTER, "false").create();
        assertEquals(ids(4L), ids(allMatching(inactive, null)));
    }

    @Test
    public void testAllMatchingName() {
        // name filter is a SQL wildcard (%name%)
        final FilterMap filterMap = new FilterMap.Builder().put(Domain.EXAM.ATTR_NAME, "Math").create();
        assertEquals(ids(2L, 4L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingDescription() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.EXAM.ATTR_DESCRIPTION, "description")
                .create();
        assertEquals(ids(2L, 3L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingCreationTime() {
        // from and to time are applied to the creation time, both inclusive
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, "2000")
                .put(API.PARAM_TO_TIME, "3000")
                .create();
        assertEquals(ids(3L, 4L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingPrePredicated() {
        assertEquals(ids(2L, 4L), ids(allMatching(new FilterMap(), Arrays.asList(2L, 4L))));
        // an empty pre predicated collection means no restriction
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), Collections.emptyList())));
    }

    @Test
    public void testAllMatchingCombined() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.EXAM.ATTR_NAME, "Math")
                .put(API.ACTIVE_FILTER, "true")
                .create();
        assertEquals(ids(2L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testGetExamsWithin() {
        // from and to time are applied to the start time, both inclusive
        final FilterMap filterMap = new FilterMap.Builder()
                .put(API.PARAM_FROM_TIME, "30000")
                .put(API.PARAM_TO_TIME, "50000")
                .create();

        Result<Collection<Exam>> result = this.examDAO.getExamsWithin(filterMap, null);
        assertNoError(result);
        assertEquals(ids(3L, 4L), ids(result.get()));

        result = this.examDAO.getExamsWithin(filterMap, Arrays.asList(3L, 5L));
        assertNoError(result);
        assertEquals(ids(3L), ids(result.get()));

        result = this.examDAO.getExamsWithin(filterMap, Collections.emptyList());
        assertNoError(result);
        assertEquals(ids(3L, 4L), ids(result.get()));
    }

    @Test
    public void testGetExamsWithinWithoutFilter() {
        final Result<Collection<Exam>> result = this.examDAO.getExamsWithin(new FilterMap(), null);
        assertNoError(result);
        assertEquals(ALL_IDS, ids(result.get()));
    }

    @Test
    public void testGetExamsForScheduledDeletion() {
        // all exams with start time older or equal than the given time, active or not
        Result<Collection<Exam>> result = this.examDAO.getExamsForScheduledDeletion(40000L);
        assertNoError(result);
        assertEquals(ids(2L, 3L, 4L), ids(result.get()));

        result = this.examDAO.getExamsForScheduledDeletion(5000L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testHasRunningLifeExams() {
        // all exams of the test data have ended or have no end time
        assertFalse(this.examDAO.hasRunningLifeExams());

        final long now = System.currentTimeMillis();
        createExam("running-uuid", now - 60000, now + 3600000);
        assertTrue(this.examDAO.hasRunningLifeExams());
    }

    @Test
    public void testHasRunningLifeExamsIgnoresFutureAndOpenEndedExams() {
        final long now = System.currentTimeMillis();
        // not yet started
        createExam("future-uuid", now + 3600000, now + 7200000);
        // started but no end time
        createExam("open-uuid", now - 60000, null);
        assertFalse(this.examDAO.hasRunningLifeExams());
    }

    @Test
    public void testGetAllExamIdsOfInstitution() {
        assertEquals(ids(1L, 2L), new HashSet<>(this.examDAO.getAllExamIdsOfInstitution(1L)));
        assertEquals(ids(3L, 4L), new HashSet<>(this.examDAO.getAllExamIdsOfInstitution(2L)));
        assertTrue(this.examDAO.getAllExamIdsOfInstitution(99L).isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetAllExamIdsOfInstitutionNull() {
        this.examDAO.getAllExamIdsOfInstitution(null);
    }

    @Test
    public void testGetAllOwnedIds() {
        final Result<Set<Long>> result = this.examDAO.getAllOwnedIds("owner-1");
        assertNoError(result);
        assertEquals(ids(2L, 3L), result.get());
        assertTrue(this.examDAO.getAllOwnedIds("unknown-owner").get().isEmpty());
    }

    @Test
    public void testGetAllOwnedEntityPKs() {
        final Result<Set<Long>> result = ((ExamDAOBatis) this.examDAO).getAllOwnedEntityPKs("owner-2");
        assertNoError(result);
        assertEquals(ids(4L, 5L), result.get());
    }

    @Test
    public void testPksByExamName() {
        // only active exams are considered
        final FilterMap filterMap = new FilterMap.Builder().put(API.PARAM_EXAM_NAME, "Math").create();
        Result<Collection<Exam>> result = this.examDAO.pksByExamName(filterMap);
        assertNoError(result);
        assertEquals(ids(2L), ids(result.get()));

        result = this.examDAO.pksByExamName(new FilterMap());
        assertNoError(result);
        assertEquals(ids(1L, 2L, 3L, 5L), ids(result.get()));
    }

    // ---- create -----------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final long before = System.currentTimeMillis();
        final Exam data = new Exam(
                null, "new-uuid", "New Exam", "new description", "http://lms/new", "MOODLE", "owner-3",
                Arrays.asList("supporter-a", "supporter-b"), null, null, null, 70000L, 80000L, 3L);

        final Result<Exam> result = this.examDAO.createNew(data);
        assertNoError(result);

        final Exam created = result.get();
        assertNotNull(created.id);
        assertTrue(created.id > 5L);
        assertEquals("new-uuid", created.uuid);
        assertEquals("New Exam", created.name);
        assertEquals("new description", created.description);
        assertEquals("http://lms/new", created.url);
        assertEquals("MOODLE", created.type);
        assertEquals("owner-3", created.owner);
        assertEquals(Arrays.asList("supporter-a", "supporter-b"), new ArrayList<>(created.supporter));
        assertTrue(created.creationTime >= before);
        assertEquals(created.creationTime, created.lastUpdateTime);
        assertNull(created.terminationTime);
        assertEquals(Long.valueOf(70000L), created.startTime);
        assertEquals(Long.valueOf(80000L), created.endTime);
        assertEquals(Long.valueOf(3L), created.institutionId);
        assertTrue(created.entityPrivileges.isEmpty());

        assertEquals(created.id, this.examDAO.modelIdToPK("new-uuid"));
        assertEquals(ids(created.id), this.examDAO.getAllOwnedIds("owner-3").get());
    }

    @Test
    public void testCreateNewDefaults() {
        final long before = System.currentTimeMillis();
        final Exam data = new Exam(
                null, null, "New Exam", null, null, null, "owner-3",
                null, null, null, null, null, null, null);

        final Result<Exam> result = this.examDAO.createNew(data);
        assertNoError(result);

        final Exam created = result.get();
        // random uuid is generated
        assertNotNull(created.uuid);
        assertFalse(created.uuid.isBlank());
        // start time defaults to the creation time
        assertEquals(created.creationTime, created.startTime);
        assertTrue(created.startTime >= before);
        assertNull(created.endTime);
        assertNull(created.institutionId);
        assertTrue(created.supporter.isEmpty());
    }

    @Test
    public void testCreateNewDuplicateUUID() {
        final Exam data = new Exam(
                null, "exam-uuid-2", "Duplicate", null, null, null, "owner-3",
                null, null, null, null, null, null, null);

        final Result<Exam> result = this.examDAO.createNew(data);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof DuplicateEntityException);
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSaveByPK() {
        final long before = System.currentTimeMillis();
        final Exam data = new Exam(
                2L, "ignored-uuid", "Math Exam 2", "new description", "http://lms/new", "OLAT", "ignored-owner",
                Arrays.asList("supporter-x"), 9L, 9L, 9L, 11000L, 21000L, 2L);

        final Result<Exam> result = this.examDAO.save(data);
        assertNoError(result);

        final Exam saved = result.get();
        assertEquals(Long.valueOf(2L), saved.id);
        assertEquals("Math Exam 2", saved.name);
        assertEquals("new description", saved.description);
        assertEquals("http://lms/new", saved.url);
        assertEquals("OLAT", saved.type);
        assertEquals(Arrays.asList("supporter-x"), new ArrayList<>(saved.supporter));
        assertEquals(Long.valueOf(11000L), saved.startTime);
        assertEquals(Long.valueOf(21000L), saved.endTime);
        assertEquals(Long.valueOf(2L), saved.institutionId);
        assertTrue(saved.lastUpdateTime >= before);
        // uuid, owner, creation and termination time are not changed by save
        assertEquals("exam-uuid-2", saved.uuid);
        assertEquals("owner-1", saved.owner);
        assertEquals(Long.valueOf(1000L), saved.creationTime);
        assertNull(saved.terminationTime);

        assertEquals("Math Exam 2", this.examDAO.byPK(2L).get().name);
        assertEquals("Physics Exam", this.examDAO.byPK(3L).get().name);
    }

    @Test
    public void testSaveByUUID() {
        final Exam data = new Exam(
                null, "exam-uuid-3", "Physics Exam 2", null, null, null, null,
                null, null, null, null, null, null, 2L);

        final Result<Exam> result = this.examDAO.save(data);
        assertNoError(result);
        assertEquals(Long.valueOf(3L), result.get().id);
        assertEquals("Physics Exam 2", result.get().name);
    }

    @Test
    public void testSaveNullValues() {
        final Exam data = new Exam(
                2L, null, "Math Exam", null, null, null, null,
                null, null, null, null, null, null, null);

        final Exam saved = this.examDAO.save(data).get();
        // description, url, type, end time and supporter are cleared
        assertNull(saved.description);
        assertNull(saved.url);
        assertNull(saved.type);
        assertNull(saved.endTime);
        assertTrue(saved.supporter.isEmpty());
        // start time and institution are only updated when present
        assertEquals(Long.valueOf(10000L), saved.startTime);
        assertEquals(Long.valueOf(1L), saved.institutionId);
    }

    @Test
    public void testSaveClearsSupporter() {
        final Exam data = new Exam(
                5L, null, "Olat Exam", null, null, "OLAT", null,
                Collections.emptyList(), null, null, null, null, null, null);

        final Exam saved = this.examDAO.save(data).get();
        assertTrue(saved.supporter.isEmpty());
        assertTrue(this.examDAO.byPK(5L).get().supporter.isEmpty());
    }

    @Test
    public void testSaveUnknown() {
        final Exam unknownUUID = new Exam(
                null, "unknown-uuid", "name", null, null, null, null,
                null, null, null, null, null, null, null);
        Result<Exam> result = this.examDAO.save(unknownUUID);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof BadRequestException);

        final Exam unknownPK = new Exam(
                9999L, null, "name", null, null, null, null,
                null, null, null, null, null, null, null);
        result = this.examDAO.save(unknownPK);
        assertNotFound(result);
    }

    // ---- update institution -----------------------------------------------------------------

    @Test
    public void testUpdateInstitution() {
        assertTrue(this.examDAO.updateInstitution("exam-uuid-3", 5L, Arrays.asList("supporter-a")));

        final Exam exam = this.examDAO.byPK(3L).get();
        assertEquals(Long.valueOf(5L), exam.institutionId);
        assertEquals(Arrays.asList("supporter-a"), new ArrayList<>(exam.supporter));
        // nothing else changed
        assertEquals("Physics Exam", exam.name);
        assertEquals(Long.valueOf(2000L), exam.lastUpdateTime);
    }

    @Test
    public void testUpdateInstitutionNoChange() {
        assertFalse(this.examDAO.updateInstitution(
                "exam-uuid-2", 1L, Arrays.asList("supporter-1", "supporter-2")));

        final Exam exam = this.examDAO.byPK(2L).get();
        assertEquals(Long.valueOf(1L), exam.institutionId);
        assertEquals(Arrays.asList("supporter-1", "supporter-2"), new ArrayList<>(exam.supporter));
    }

    @Test
    public void testUpdateInstitutionSupporterOnly() {
        assertTrue(this.examDAO.updateInstitution("exam-uuid-2", 1L, Arrays.asList("supporter-1")));

        final Exam exam = this.examDAO.byPK(2L).get();
        assertEquals(Long.valueOf(1L), exam.institutionId);
        assertEquals(Arrays.asList("supporter-1"), new ArrayList<>(exam.supporter));
    }

    @Test
    public void testUpdateInstitutionWithoutInstitutionKeepsInstitution() {
        // no institution given: only the supporter shall change
        assertTrue(this.examDAO.updateInstitution("exam-uuid-2", null, Arrays.asList("supporter-1")));

        final Exam exam = this.examDAO.byPK(2L).get();
        assertEquals(Arrays.asList("supporter-1"), new ArrayList<>(exam.supporter));
        assertEquals(Long.valueOf(1L), exam.institutionId);
    }

    @Test
    public void testUpdateInstitutionInvalid() {
        assertFalse(this.examDAO.updateInstitution(" ", 5L, Arrays.asList("supporter-a")));
        assertFalse(this.examDAO.updateInstitution("unknown-uuid", 5L, Arrays.asList("supporter-a")));
        assertEquals(ids(3L, 4L), new HashSet<>(this.examDAO.getAllExamIdsOfInstitution(2L)));
    }

    // ---- activation -------------------------------------------------------------------------

    @Test
    public void testSetActive() {
        final long before = System.currentTimeMillis();
        final EntityKey key = new EntityKey("exam-uuid-2", EntityType.EXAM);

        Result<EntityKey> result = this.examDAO.setActive(key, false);
        assertNoError(result);
        assertEquals(key, result.get());

        Exam exam = this.examDAO.byPK(2L).get();
        assertNotNull(exam.terminationTime);
        assertTrue(exam.terminationTime >= before);
        assertTrue(exam.lastUpdateTime >= before);
        assertFalse(this.examDAO.isActive("exam-uuid-2"));
        assertFalse(this.examDAO.isExamRunning(2L));
        // other exams are untouched
        assertNull(this.examDAO.byPK(3L).get().terminationTime);

        result = this.examDAO.setActive(key, true);
        assertNoError(result);

        exam = this.examDAO.byPK(2L).get();
        assertNull(exam.terminationTime);
        assertTrue(this.examDAO.isActive("exam-uuid-2"));
    }

    @Test
    public void testSetActiveEntity() {
        final Exam inactive = this.examDAO.byPK(4L).get();
        final Result<Exam> result = this.examDAO.setActive(inactive, true);
        assertNoError(result);
        assertNull(result.get().terminationTime);
        assertTrue(this.examDAO.isActive("exam-uuid-4"));
    }

    @Test
    public void testSetActiveUnknown() {
        assertNotFound(this.examDAO.setActive(new EntityKey("unknown-uuid", EntityType.EXAM), false));
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Result<Collection<EntityKey>> result = this.examDAO.delete("exam-uuid-3");
        assertNoError(result);
        assertEquals(Collections.singletonList(new EntityKey("exam-uuid-3", EntityType.EXAM)), result.get());

        assertNotFound(this.examDAO.byPK(3L));
        // groups, additional attributes and entity privileges of the exam are deleted too
        assertTrue(this.groupDAO.byPK(3L).hasError());
        assertTrue(this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 3L).get().isEmpty());
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 3L).get().isEmpty());

        // other exams and their dependencies are untouched
        assertEquals(ids(1L, 2L, 4L, 5L), ids(allMatching(new FilterMap(), null)));
        assertEquals(1, this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 2L).get().size());
        assertEquals(1, this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 2L).get().size());
        assertFalse(this.groupDAO.byPK(1L).hasError());
    }

    @Test
    public void testDeleteByPK() {
        final Result<Collection<EntityKey>> result = this.examDAO.delete("2");
        assertNoError(result);
        assertNotFound(this.examDAO.byPK(2L));
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 2L).get().isEmpty());
    }

    @Test
    public void testMassDeleteUnsupported() {
        final Result<Collection<EntityKey>> result =
                this.examDAO.delete(Collections.singleton(new EntityKey(2L, EntityType.EXAM)));
        assertTrue(result.hasError());
        assertFalse(this.examDAO.byPK(2L).hasError());
    }

    @Test
    public void testScheduledDelete() {
        this.examDAO.scheduledDelete("exam-uuid-2");

        assertNotFound(this.examDAO.byPK(2L));
        assertTrue(this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 2L).get().isEmpty());
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 2L).get().isEmpty());
        assertEquals(ids(1L, 3L, 4L, 5L), ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testScheduledDeleteWithGroupsFails() {
        // groups must be deleted before, otherwise the foreign key constraint fails
        try {
            this.examDAO.scheduledDelete("exam-uuid-3");
            fail("Expected an exception because exam 3 still has a group");
        } catch (final Exception e) {
            // expected
        }

        // everything is rolled back
        assertFalse(this.examDAO.byPK(3L).hasError());
        assertFalse(this.groupDAO.byPK(3L).hasError());
        assertEquals(1, this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 3L).get().size());
        assertEquals(1, this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 3L).get().size());
    }

    // ---- helper -----------------------------------------------------------------------------

    private Exam createExam(final String uuid, final Long startTime, final Long endTime) {
        return this.examDAO.createNew(new Exam(
                null, uuid, "Exam " + uuid, null, null, null, "owner-3",
                null, null, null, null, startTime, endTime, null))
                .getOrThrow();
    }

    private Collection<Exam> allMatching(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<Exam>> result = this.examDAO.allMatching(filterMap, prePredicated);
        assertNoError(result);
        return result.get();
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<Exam> exams) {
        return exams.stream().map(e -> e.id).collect(Collectors.toSet());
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
