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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.domain.api.API.PrivilegeType;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.user.EntityPrivilege;
import ch.ethz.seb.sps.server.datalayer.dao.EntityPrivilegeChangeEvent;
import ch.ethz.seb.sps.server.datalayer.dao.EntityPrivilegeDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.impl.EntityPrivilegeDAOBatis;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link EntityPrivilegeDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the entity privilege test data is applied:
 * <pre>
 *  id | entity_type   | entity_id | user_uuid | privileges
 *   1 | EXAM          | 1         | user-1    | r
 *   2 | EXAM          | 1         | user-2    | w
 *   3 | EXAM          | 2         | user-1    | m
 *   4 | SEB_GROUP     | 1         | user-1    | r
 *   5 | CLIENT_ACCESS | 1         | user-3    | roa
 * </pre>
 * Published {@link EntityPrivilegeChangeEvent}s are recorded per test. */
@RecordApplicationEvents
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:entity-privilege-test-data.sql" })
public class EntityPrivilegeDAOBatisTest extends DAOIntegrationTests {

    @Autowired
    private EntityPrivilegeDAO entityPrivilegeDAO;
    @Autowired
    private ApplicationEvents applicationEvents;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testGetEntityPrivileges() {
        final Result<Collection<EntityPrivilege>> result =
                this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 1L);
        assertNoError(result);
        assertEquals(ids(1L, 2L), ids(result.get()));

        final Map<String, String> privileges = byUser(result.get());
        assertEquals("r", privileges.get("user-1"));
        assertEquals("w", privileges.get("user-2"));
    }

    @Test
    public void testGetEntityPrivilegesMapsAllFields() {
        final Collection<EntityPrivilege> privileges =
                this.entityPrivilegeDAO.getEntityPrivileges(EntityType.CLIENT_ACCESS, 1L).get();
        assertEquals(1, privileges.size());

        final EntityPrivilege privilege = privileges.iterator().next();
        assertEquals(Long.valueOf(5L), privilege.id);
        assertEquals(EntityType.CLIENT_ACCESS, privilege.entityType);
        assertEquals(Long.valueOf(1L), privilege.entityId);
        assertEquals("user-3", privilege.userUUID);
        assertEquals(PrivilegeType.READ_ONLY_ACTIVE.flag, privilege.privileges);
    }

    @Test
    public void testGetEntityPrivilegesDistinguishesEntityType() {
        // EXAM 1 and SEB_GROUP 1 have the same entity id
        assertEquals(ids(4L), ids(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.SEB_GROUP, 1L).get()));
    }

    @Test
    public void testGetEntityPrivilegesNone() {
        final Result<Collection<EntityPrivilege>> result =
                this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 9999L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetEntityIdsWithPrivilegeForUser() {
        // without privilege type (as used by UserServiceImpl) all privileges are considered
        Result<Set<Long>> result =
                this.entityPrivilegeDAO.getEntityIdsWithPrivilegeForUser(EntityType.EXAM, "user-1", null);
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(1L, 2L)), result.get());

        result = this.entityPrivilegeDAO.getEntityIdsWithPrivilegeForUser(EntityType.SEB_GROUP, "user-1", null);
        assertNoError(result);
        assertEquals(Collections.singleton(1L), result.get());

        result = this.entityPrivilegeDAO.getEntityIdsWithPrivilegeForUser(EntityType.EXAM, "user-3", null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetEntityIdsWithPrivilegeForUserFiltersPrivilegeType() {
        // user-1 has "r" on EXAM 1 and "m" on EXAM 2, user-2 has "w" on EXAM 1
        assertEquals(
                Collections.singleton(1L),
                entityIdsWithPrivilege(EntityType.EXAM, "user-1", PrivilegeType.READ));
        assertEquals(
                Collections.singleton(2L),
                entityIdsWithPrivilege(EntityType.EXAM, "user-1", PrivilegeType.MODIFY));
        assertEquals(
                Collections.singleton(1L),
                entityIdsWithPrivilege(EntityType.EXAM, "user-2", PrivilegeType.WRITE));
        assertEquals(
                Collections.singleton(1L),
                entityIdsWithPrivilege(EntityType.CLIENT_ACCESS, "user-3", PrivilegeType.READ_ONLY_ACTIVE));
    }

    @Test
    public void testGetEntityIdsWithPrivilegeForUserExactPrivilegeMatch() {
        // privilege types are matched exactly, not hierarchically
        assertTrue(entityIdsWithPrivilege(EntityType.EXAM, "user-1", PrivilegeType.WRITE).isEmpty());
        assertTrue(entityIdsWithPrivilege(EntityType.EXAM, "user-2", PrivilegeType.READ).isEmpty());
        // same privilege on other entity type is not considered
        assertEquals(
                Collections.singleton(1L),
                entityIdsWithPrivilege(EntityType.SEB_GROUP, "user-1", PrivilegeType.READ));
    }

    @Test
    public void testGetEntityIdsWithPrivilegeForUserAfterAdd() {
        this.entityPrivilegeDAO.addPrivilege(EntityType.EXAM, 3L, "user-1", PrivilegeType.MODIFY).getOrThrow();
        assertEquals(
                new HashSet<>(Arrays.asList(2L, 3L)),
                entityIdsWithPrivilege(EntityType.EXAM, "user-1", PrivilegeType.MODIFY));
    }

    @Test
    public void testGetEntityPrivilegesForUser() {
        final Result<Collection<EntityPrivilege>> result =
                this.entityPrivilegeDAO.getEntityPrivilegesForUser("user-1");
        assertNoError(result);
        assertEquals(ids(1L, 3L, 4L), ids(result.get()));

        assertTrue(this.entityPrivilegeDAO.getEntityPrivilegesForUser("unknown-user").get().isEmpty());
    }

    // ---- add --------------------------------------------------------------------------------

    @Test
    public void testAddPrivilege() {
        final Result<EntityPrivilege> result = this.entityPrivilegeDAO
                .addPrivilege(EntityType.EXAM, 2L, "user-2", PrivilegeType.MODIFY);
        assertNoError(result);

        final EntityPrivilege added = result.get();
        assertNotNull(added.id);
        assertTrue(added.id > 5L);
        assertEquals(EntityType.EXAM, added.entityType);
        assertEquals(Long.valueOf(2L), added.entityId);
        assertEquals("user-2", added.userUUID);
        assertEquals(PrivilegeType.MODIFY.flag, added.privileges);

        assertEquals(ids(3L, added.id), ids(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 2L).get()));
        assertChangeEvents(EntityType.EXAM, 2L);
    }

    @Test
    public void testAddPrivilegeExisting() {
        // user-1 already has a privilege for EXAM 1: the existing one is returned unchanged
        final Result<EntityPrivilege> result = this.entityPrivilegeDAO
                .addPrivilege(EntityType.EXAM, 1L, "user-1", PrivilegeType.WRITE);
        assertNoError(result);

        final EntityPrivilege existing = result.get();
        assertEquals(Long.valueOf(1L), existing.id);
        assertEquals(PrivilegeType.READ.flag, existing.privileges);

        assertEquals(ids(1L, 2L), ids(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 1L).get()));
        assertEquals("r", byUser(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 1L).get()).get("user-1"));
        // nothing changed, no event
        assertChangeEvents();
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDeletePrivilege() {
        final Result<EntityKey> result = this.entityPrivilegeDAO.deletePrivilege(EntityType.EXAM, 1L, "user-2");
        assertNoError(result);
        assertEquals(new EntityKey(2L, EntityType.ENTITY_PRIVILEGE), result.get());

        assertEquals(ids(1L), ids(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 1L).get()));
        assertChangeEvents(EntityType.EXAM, 1L);
    }

    @Test
    public void testDeletePrivilegeNotFound() {
        assertNotFound(this.entityPrivilegeDAO.deletePrivilege(EntityType.EXAM, 2L, "user-2"));
        // same entity id but other entity type
        assertNotFound(this.entityPrivilegeDAO.deletePrivilege(EntityType.SEB_GROUP, 1L, "user-2"));

        assertEquals(5, allPrivileges().size());
        assertChangeEvents();
    }

    @Test
    public void testDeleteAllPrivileges() {
        final Result<Collection<EntityKey>> result = this.entityPrivilegeDAO.deleteAllPrivileges(EntityType.EXAM, 1L);
        assertNoError(result);
        assertEquals(
                new HashSet<>(Arrays.asList(
                        new EntityKey(1L, EntityType.ENTITY_PRIVILEGE),
                        new EntityKey(2L, EntityType.ENTITY_PRIVILEGE))),
                new HashSet<>(result.get()));

        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 1L).get().isEmpty());
        // privileges of other entities are untouched
        assertEquals(ids(3L, 4L, 5L), ids(allPrivileges()));
        assertChangeEvents(EntityType.EXAM, 1L);
    }

    @Test
    public void testDeleteAllPrivilegesNone() {
        final Result<Collection<EntityKey>> result =
                this.entityPrivilegeDAO.deleteAllPrivileges(EntityType.EXAM, 9999L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(5, allPrivileges().size());
        assertChangeEvents();
    }

    @Test
    public void testDeleteAllPrivilegesForUser() {
        this.entityPrivilegeDAO.deleteAllPrivilegesForUser("user-1");

        assertTrue(this.entityPrivilegeDAO.getEntityPrivilegesForUser("user-1").get().isEmpty());
        assertEquals(ids(2L, 5L), ids(allPrivileges()));
    }

    @Test
    public void testDeleteAllPrivilegesForUnknownUser() {
        this.entityPrivilegeDAO.deleteAllPrivilegesForUser("unknown-user");
        assertEquals(5, allPrivileges().size());
    }

    // ---- update -----------------------------------------------------------------------------

    @Test
    public void testUpdatePrivilege() {
        this.entityPrivilegeDAO.updatePrivilege(1L, PrivilegeType.WRITE);

        final Map<Long, String> privileges = byId(allPrivileges());
        assertEquals("w", privileges.get(1L));
        // others are untouched
        assertEquals("w", privileges.get(2L));
        assertEquals("m", privileges.get(3L));
        assertEquals("r", privileges.get(4L));
        assertEquals("roa", privileges.get(5L));
    }

    @Test
    public void testUpdatePrivilegeUnknown() {
        this.entityPrivilegeDAO.updatePrivilege(9999L, PrivilegeType.WRITE);
        assertEquals(initialPrivileges(), byId(allPrivileges()));
    }

    @Test
    public void testUpdatePrivileges() {
        this.entityPrivilegeDAO.updatePrivileges(Arrays.asList(1L, 4L, 5L), PrivilegeType.MODIFY);

        final Map<Long, String> privileges = byId(allPrivileges());
        assertEquals("m", privileges.get(1L));
        assertEquals("w", privileges.get(2L));
        assertEquals("m", privileges.get(3L));
        assertEquals("m", privileges.get(4L));
        assertEquals("m", privileges.get(5L));
    }

    @Test
    public void testUpdatePrivilegesEmptyOrNull() {
        this.entityPrivilegeDAO.updatePrivileges(Collections.emptyList(), PrivilegeType.WRITE);
        this.entityPrivilegeDAO.updatePrivileges(null, PrivilegeType.WRITE);
        assertEquals(initialPrivileges(), byId(allPrivileges()));
    }

    // ---- helper -----------------------------------------------------------------------------

    private Set<Long> entityIdsWithPrivilege(
            final EntityType entityType,
            final String userUUID,
            final PrivilegeType privilegeType) {

        final Result<Set<Long>> result =
                this.entityPrivilegeDAO.getEntityIdsWithPrivilegeForUser(entityType, userUUID, privilegeType);
        assertNoError(result);
        return result.get();
    }

    /** All privileges of the test data, collected over the involved users */
    private Collection<EntityPrivilege> allPrivileges() {
        return Arrays.asList("user-1", "user-2", "user-3")
                .stream()
                .flatMap(user -> this.entityPrivilegeDAO.getEntityPrivilegesForUser(user).get().stream())
                .collect(Collectors.toList());
    }

    private static Map<Long, String> initialPrivileges() {
        final Map<Long, String> result = new HashMap<>();
        result.put(1L, "r");
        result.put(2L, "w");
        result.put(3L, "m");
        result.put(4L, "r");
        result.put(5L, "roa");
        return result;
    }

    /** Asserts that exactly the given change events (pairs of EntityType, entity id) have been published */
    private void assertChangeEvents(final Object... typeIdPairs) {
        final List<String> expected = new java.util.ArrayList<>();
        for (int i = 0; i < typeIdPairs.length; i += 2) {
            expected.add(typeIdPairs[i] + ":" + typeIdPairs[i + 1]);
        }
        final List<String> actual = this.applicationEvents
                .stream(EntityPrivilegeChangeEvent.class)
                .map(e -> e.entityType + ":" + e.entityId)
                .collect(Collectors.toList());
        assertEquals(expected, actual);
    }

    private static Map<String, String> byUser(final Collection<EntityPrivilege> privileges) {
        return privileges.stream().collect(Collectors.toMap(p -> p.userUUID, p -> p.privileges));
    }

    private static Map<Long, String> byId(final Collection<EntityPrivilege> privileges) {
        return privileges.stream().collect(Collectors.toMap(p -> p.id, p -> p.privileges));
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<EntityPrivilege> privileges) {
        return privileges.stream().map(p -> p.id).collect(Collectors.toSet());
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
