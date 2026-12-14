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
import ch.ethz.seb.sps.domain.model.user.ClientAccess;
import ch.ethz.seb.sps.domain.model.user.EntityPrivilege;
import ch.ethz.seb.sps.server.datalayer.dao.ClientAccessDAO;
import ch.ethz.seb.sps.server.datalayer.dao.DuplicateEntityException;
import ch.ethz.seb.sps.server.datalayer.dao.EntityPrivilegeDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.impl.ClientAccessDAOBatis;
import ch.ethz.seb.sps.server.servicelayer.ClientCredentialService;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link ClientAccessDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  id | uuid   | name     | client_name | client_secret | owner       | creation_time | termination_time
 *   1 | test   | test     | test        | (bcrypt hash) | super-admin | 0             | NULL   (proctoring-test-data.sql)
 *   2 | uuid-2 | client-a | client-id-a | secret-a      | owner-1     | 1000          | NULL
 *   3 | uuid-3 | client-b | client-id-b | secret-b      | owner-1     | 2000          | NULL
 *   4 | uuid-4 | other-c  | client-id-c | secret-c      | owner-2     | 3000          | 5000   (inactive)
 *
 *  entity privileges: CLIENT_ACCESS 2 -> user-1 (r), CLIENT_ACCESS 3 -> user-2 (w), EXAM 2 -> user-1 (r)
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:client-access-test-data.sql" })
public class ClientAccessDAOBatisTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = new HashSet<>(Arrays.asList(1L, 2L, 3L, 4L));

    @Autowired
    private ClientAccessDAO clientAccessDAO;
    @Autowired
    private EntityPrivilegeDAO entityPrivilegeDAO;
    @Autowired
    private ClientCredentialService clientCredentialService;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.CLIENT_ACCESS, this.clientAccessDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<ClientAccess> result = this.clientAccessDAO.byPK(2L);
        assertNoError(result);

        final ClientAccess clientAccess = result.get();
        assertEquals(Long.valueOf(2L), clientAccess.id);
        assertEquals("uuid-2", clientAccess.uuid);
        assertEquals("client-a", clientAccess.name);
        assertEquals("description a", clientAccess.description);
        assertEquals("client-id-a", clientAccess.clientId);
        // not encrypted in test data, so the raw value is used
        assertEquals("secret-a", clientAccess.clientSecret);
        assertEquals("owner-1", clientAccess.owner);
        assertEquals(Long.valueOf(1000L), clientAccess.creationTime);
        assertEquals(Long.valueOf(1000L), clientAccess.lastUpdateTime);
        assertNull(clientAccess.terminationTime);
        assertTrue(clientAccess.isActive());
    }

    @Test
    public void testByPKWithEntityPrivileges() {
        final ClientAccess clientAccess = this.clientAccessDAO.byPK(3L).get();
        assertEquals(1, clientAccess.entityPrivileges.size());

        final EntityPrivilege privilege = clientAccess.entityPrivileges.iterator().next();
        assertEquals(EntityType.CLIENT_ACCESS, privilege.entityType);
        assertEquals(Long.valueOf(3L), privilege.entityId);
        assertEquals("user-2", privilege.userUUID);
        assertEquals("w", privilege.privileges);

        assertTrue(this.clientAccessDAO.byPK(4L).get().entityPrivileges.isEmpty());
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.clientAccessDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        final Result<ClientAccess> result = this.clientAccessDAO.byModelId("uuid-3");
        assertNoError(result);
        assertEquals(Long.valueOf(3L), result.get().id);

        // the PK as model id works too
        assertEquals("uuid-3", this.clientAccessDAO.byModelId("3").get().uuid);
    }

    @Test
    public void testModelIdToPK() {
        assertEquals(Long.valueOf(2L), this.clientAccessDAO.modelIdToPK("uuid-2"));
        assertEquals(Long.valueOf(2L), this.clientAccessDAO.modelIdToPK("2"));
    }

    @Test
    public void testModelIdToPKUnknownUUID() {
        // unknown uuid is logged and null is returned
        assertNull(this.clientAccessDAO.modelIdToPK("unknown-uuid"));
    }

    @Test
    public void testIsActive() {
        assertTrue(this.clientAccessDAO.isActive("uuid-2"));
        assertTrue(this.clientAccessDAO.isActive("2"));
        assertFalse(this.clientAccessDAO.isActive("uuid-4"));
        assertFalse(this.clientAccessDAO.isActive("4"));
        assertFalse(this.clientAccessDAO.isActive("9999"));
        assertFalse(this.clientAccessDAO.isActive("unknown-uuid"));
        assertFalse(this.clientAccessDAO.isActive(null));
        assertFalse(this.clientAccessDAO.isActive(" "));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<ClientAccess>> result =
                this.clientAccessDAO.allOf(new HashSet<>(Arrays.asList(2L, 4L, 9999L)));
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(2L, 4L)), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<ClientAccess>> result = this.clientAccessDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.clientAccessDAO.allOf((Set<Long>) null);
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
        assertEquals(new HashSet<>(Arrays.asList(1L, 2L, 3L)), ids(allMatching(active, null)));

        final FilterMap inactive = new FilterMap.Builder().put(API.ACTIVE_FILTER, "false").create();
        assertEquals(Collections.singleton(4L), ids(allMatching(inactive, null)));
    }

    @Test
    public void testAllMatchingName() {
        // name filter is a SQL wildcard (%name%)
        final FilterMap filterMap = new FilterMap.Builder().put(Domain.CLIENT_ACCESS.ATTR_NAME, "client").create();
        assertEquals(new HashSet<>(Arrays.asList(2L, 3L)), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingDescription() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.CLIENT_ACCESS.ATTR_DESCRIPTION, "other")
                .create();
        assertEquals(Collections.singleton(4L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingClientName() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.CLIENT_ACCESS.ATTR_CLIENT_NAME, "id-b")
                .create();
        assertEquals(Collections.singleton(3L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingCreationTime() {
        // creation time filter is inclusive
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.CLIENT_ACCESS.ATTR_CREATION_TIME, "2000")
                .create();
        assertEquals(new HashSet<>(Arrays.asList(3L, 4L)), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testAllMatchingPrePredicated() {
        assertEquals(
                new HashSet<>(Arrays.asList(1L, 3L)),
                ids(allMatching(new FilterMap(), Arrays.asList(1L, 3L))));

        // an empty pre predicated collection means no restriction
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), Collections.emptyList())));
    }

    @Test
    public void testAllMatchingCombined() {
        final FilterMap filterMap = new FilterMap.Builder()
                .put(Domain.CLIENT_ACCESS.ATTR_NAME, "client")
                .put(Domain.CLIENT_ACCESS.ATTR_CREATION_TIME, "1500")
                .create();
        assertEquals(Collections.singleton(3L), ids(allMatching(filterMap, null)));
    }

    @Test
    public void testGetAllOwnedIds() {
        final Result<Set<Long>> result = this.clientAccessDAO.getAllOwnedIds("owner-1");
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(2L, 3L)), result.get());

        assertTrue(this.clientAccessDAO.getAllOwnedIds("unknown-owner").get().isEmpty());
    }

    @Test
    public void testGetAllOwnedEntityPKs() {
        final Result<Set<Long>> result = ((ClientAccessDAOBatis) this.clientAccessDAO)
                .getAllOwnedEntityPKs("owner-2");
        assertNoError(result);
        assertEquals(Collections.singleton(4L), result.get());
    }

    // ---- client password --------------------------------------------------------------------

    @Test
    public void testGetEncodedClientPWD() {
        final Result<CharSequence> result = this.clientAccessDAO.getEncodedClientPWD("client-id-a", true);
        assertNoError(result);
        assertEquals("secret-a", result.get().toString());
    }

    @Test
    public void testGetEncodedClientPWDInactive() {
        // without active check the password of an inactive client access is returned
        final Result<CharSequence> result = this.clientAccessDAO.getEncodedClientPWD("client-id-c", false);
        assertNoError(result);
        assertEquals("secret-c", result.get().toString());

        final Result<CharSequence> checked = this.clientAccessDAO.getEncodedClientPWD("client-id-c", true);
        assertTrue(checked.hasError());
        assertTrue(checked.getError() instanceof IllegalStateException);
    }

    @Test
    public void testGetEncodedClientPWDUnknownClient() {
        assertNotFound(this.clientAccessDAO.getEncodedClientPWD("unknown-client", false));
    }

    // ---- write functions --------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final long before = System.currentTimeMillis();
        final ClientAccess data = new ClientAccess(
                null, null, "new-client", "new description", null, null, "owner-3", null, null, null);

        final Result<ClientAccess> result = this.clientAccessDAO.createNew(data);
        assertNoError(result);

        final ClientAccess created = result.get();
        assertNotNull(created.id);
        assertTrue(created.id > 4L);
        assertNotNull(created.uuid);
        assertEquals("new-client", created.name);
        assertEquals("new description", created.description);
        assertEquals("owner-3", created.owner);
        assertTrue(created.creationTime >= before);
        assertEquals(created.creationTime, created.lastUpdateTime);
        assertNull(created.terminationTime);
        assertTrue(created.entityPrivileges.isEmpty());

        // client credentials are generated
        assertNotNull(created.clientId);
        assertNotNull(created.clientSecret);

        // the secret is stored encrypted and decrypted in the domain model
        final CharSequence encoded = this.clientAccessDAO.getEncodedClientPWD(created.clientId, true).get();
        assertNotEquals(created.clientSecret, encoded.toString());
        assertEquals(
                created.clientSecret,
                this.clientCredentialService.decrypt(encoded).get().toString());

        // stored record is equal to the returned one
        final ClientAccess stored = this.clientAccessDAO.byPK(created.id).get();
        assertEquals(created.uuid, stored.uuid);
        assertEquals(created.clientId, stored.clientId);
        assertEquals(created.clientSecret, stored.clientSecret);
        assertEquals(Collections.singleton(created.id), this.clientAccessDAO.getAllOwnedIds("owner-3").get());
    }

    @Test
    public void testCreateNewWithGivenUUID() {
        final ClientAccess data = new ClientAccess(
                null, "given-uuid", "new-client", null, null, null, "owner-3", null, null, null);

        final Result<ClientAccess> result = this.clientAccessDAO.createNew(data);
        assertNoError(result);
        assertEquals("given-uuid", result.get().uuid);
        assertEquals(result.get().id, this.clientAccessDAO.modelIdToPK("given-uuid"));
    }

    @Test
    public void testCreateNewDuplicateName() {
        final ClientAccess data = new ClientAccess(
                null, null, "client-a", null, null, null, "owner-3", null, null, null);

        final Result<ClientAccess> result = this.clientAccessDAO.createNew(data);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof DuplicateEntityException);
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testSave() {
        final long before = System.currentTimeMillis();
        final ClientAccess data = new ClientAccess(
                2L, "ignored", "client-a-renamed", "new description", "ignored", "ignored", "ignored",
                9L, 9L, 9L);

        final Result<ClientAccess> result = this.clientAccessDAO.save(data);
        assertNoError(result);

        final ClientAccess saved = result.get();
        assertEquals(Long.valueOf(2L), saved.id);
        // only name and description are changed
        assertEquals("client-a-renamed", saved.name);
        assertEquals("new description", saved.description);
        assertTrue(saved.lastUpdateTime >= before);
        // all other attributes are untouched
        assertEquals("uuid-2", saved.uuid);
        assertEquals("client-id-a", saved.clientId);
        assertEquals("secret-a", saved.clientSecret);
        assertEquals("owner-1", saved.owner);
        assertEquals(Long.valueOf(1000L), saved.creationTime);
        assertNull(saved.terminationTime);

        assertEquals("client-a-renamed", this.clientAccessDAO.byPK(2L).get().name);
    }

    @Test
    public void testSaveSameName() {
        final ClientAccess data = new ClientAccess(
                2L, null, "client-a", "changed", null, null, null, null, null, null);

        final Result<ClientAccess> result = this.clientAccessDAO.save(data);
        assertNoError(result);
        assertEquals("changed", result.get().description);
    }

    @Test
    public void testSaveDuplicateName() {
        final ClientAccess data = new ClientAccess(
                2L, null, "client-b", null, null, null, null, null, null, null);

        final Result<ClientAccess> result = this.clientAccessDAO.save(data);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof DuplicateEntityException);
        assertEquals("client-a", this.clientAccessDAO.byPK(2L).get().name);
    }

    @Test
    public void testSaveNotExisting() {
        final ClientAccess data = new ClientAccess(
                9999L, null, "new-name", null, null, null, null, null, null, null);
        assertNotFound(this.clientAccessDAO.save(data));
    }

    @Test
    public void testSetActive() {
        final long before = System.currentTimeMillis();

        final EntityKey key = new EntityKey("uuid-2", EntityType.CLIENT_ACCESS);
        Result<EntityKey> result = this.clientAccessDAO.setActive(key, false);
        assertNoError(result);
        assertEquals(key, result.get());

        ClientAccess clientAccess = this.clientAccessDAO.byPK(2L).get();
        assertNotNull(clientAccess.terminationTime);
        assertTrue(clientAccess.terminationTime >= before);
        assertTrue(clientAccess.lastUpdateTime >= before);
        assertFalse(this.clientAccessDAO.isActive("uuid-2"));

        result = this.clientAccessDAO.setActive(key, true);
        assertNoError(result);

        clientAccess = this.clientAccessDAO.byPK(2L).get();
        assertNull(clientAccess.terminationTime);
        assertTrue(this.clientAccessDAO.isActive("uuid-2"));
    }

    @Test
    public void testSetActiveEntity() {
        final ClientAccess inactive = this.clientAccessDAO.byPK(4L).get();

        final Result<ClientAccess> result = this.clientAccessDAO.setActive(inactive, true);
        assertNoError(result);
        assertNull(result.get().terminationTime);
        assertTrue(this.clientAccessDAO.isActive("uuid-4"));
    }

    @Test
    public void testSetActiveUnknown() {
        assertNotFound(this.clientAccessDAO.setActive(
                new EntityKey("unknown-uuid", EntityType.CLIENT_ACCESS),
                false));
    }

    @Test
    public void testDelete() {
        final Set<EntityKey> keys = new HashSet<>(Arrays.asList(
                new EntityKey(2L, EntityType.CLIENT_ACCESS),
                new EntityKey(3L, EntityType.CLIENT_ACCESS),
                new EntityKey(9999L, EntityType.CLIENT_ACCESS)));

        final Result<Collection<EntityKey>> result = this.clientAccessDAO.delete(keys);
        assertNoError(result);
        // only existing entities are reported as deleted
        assertEquals(
                new HashSet<>(Arrays.asList(
                        new EntityKey(2L, EntityType.CLIENT_ACCESS),
                        new EntityKey(3L, EntityType.CLIENT_ACCESS))),
                new HashSet<>(result.get()));

        assertEquals(new HashSet<>(Arrays.asList(1L, 4L)), ids(allMatching(new FilterMap(), null)));

        // entity privileges of the deleted client access are deleted too, others are untouched
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.CLIENT_ACCESS, 2L).get().isEmpty());
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.CLIENT_ACCESS, 3L).get().isEmpty());
        assertEquals(1, this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 2L).get().size());
    }

    @Test
    public void testDeleteIgnoresOtherEntityTypes() {
        final Set<EntityKey> keys = new HashSet<>(Arrays.asList(
                new EntityKey(2L, EntityType.EXAM),
                new EntityKey(3L, EntityType.CLIENT_ACCESS)));

        final Result<Collection<EntityKey>> result = this.clientAccessDAO.delete(keys);
        assertNoError(result);
        assertEquals(Collections.singletonList(new EntityKey(3L, EntityType.CLIENT_ACCESS)), result.get());
        assertEquals(new HashSet<>(Arrays.asList(1L, 2L, 4L)), ids(allMatching(new FilterMap(), null)));
        assertEquals(1, this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 2L).get().size());
    }

    @Test
    public void testDeleteEmpty() {
        final Result<Collection<EntityKey>> result = this.clientAccessDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<ClientAccess> allMatching(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<ClientAccess>> result = this.clientAccessDAO.allMatching(filterMap, prePredicated);
        assertNoError(result);
        return result.get();
    }

    private static Set<Long> ids(final Collection<ClientAccess> clientAccesses) {
        return clientAccesses.stream().map(ca -> ca.id).collect(Collectors.toSet());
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
