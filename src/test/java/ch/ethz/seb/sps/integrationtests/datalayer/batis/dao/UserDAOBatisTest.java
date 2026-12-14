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
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.joda.time.DateTimeZone;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.domain.Domain;
import ch.ethz.seb.sps.domain.api.API;
import ch.ethz.seb.sps.domain.api.APIErrorException;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.user.EntityPrivilege;
import ch.ethz.seb.sps.domain.model.user.ServerUser;
import ch.ethz.seb.sps.domain.model.user.UserInfo;
import ch.ethz.seb.sps.domain.model.user.UserMod;
import ch.ethz.seb.sps.server.datalayer.dao.DuplicateEntityException;
import ch.ethz.seb.sps.server.datalayer.dao.EntityPrivilegeDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.UserDAO;
import ch.ethz.seb.sps.server.datalayer.dao.impl.UserDAOBatis;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link UserDAOBatis}.
 * <p>
 * Before each test the schema is recreated and the test data is applied:
 * <pre>
 *  id | uuid        | name        | surname  | username    | email            | lang | timezone      | roles           | creation | termination | inst
 *   1 | super-admin | super-admin | surname  | super-admin | super-admin@..   | en   | UTC           | ADMIN           | 0        | NULL        | 1     (proctoring-test-data.sql)
 *   2 | user-uuid-2 | Anna        | Muster   | anna        | anna@example.com | de   | Europe/Zurich | PROCTOR,TEACHER | 1000     | NULL        | 1
 *   3 | user-uuid-3 | Bert        | Beispiel | bert        | bert@example.com | en   | UTC           | TEACHER         | 2000     | NULL        | 2
 *   4 | user-uuid-4 | Clara       | Muster   | clara       | NULL             | en   | UTC           | INST_ADMIN      | 3000     | 5000        | 2
 *
 *  passwords: 'password-hash-<id>' (plain placeholders)
 *  entity privileges: USER 2 -> user-uuid-3 (r), EXAM 1 -> user-uuid-3 (w), EXAM 1 -> user-uuid-2 (r)
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:user-test-data.sql" })
public class UserDAOBatisTest extends DAOIntegrationTests {

    private static final Set<Long> ALL_IDS = ids(1L, 2L, 3L, 4L);
    private static final DateTimeZone ZURICH = DateTimeZone.forID("Europe/Zurich");

    @Autowired
    private UserDAO userDAO;
    @Autowired
    private EntityPrivilegeDAO entityPrivilegeDAO;
    @Autowired
    private PasswordEncoder userPasswordEncoder;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testEntityType() {
        assertEquals(EntityType.USER, this.userDAO.entityType());
    }

    @Test
    public void testByPK() {
        final Result<UserInfo> result = this.userDAO.byPK(2L);
        assertNoError(result);

        final UserInfo user = result.get();
        assertEquals(Long.valueOf(2L), user.id);
        assertEquals("user-uuid-2", user.uuid);
        assertEquals("Anna", user.name);
        assertEquals("Muster", user.surname);
        assertEquals("anna", user.username);
        assertEquals("anna@example.com", user.email);
        assertEquals(Locale.GERMAN, user.language);
        assertEquals(ZURICH, user.timeZone);
        assertEquals(new HashSet<>(Arrays.asList("PROCTOR", "TEACHER")), user.roles);
        assertEquals(Long.valueOf(1000L), user.creationTime);
        assertEquals(Long.valueOf(1000L), user.lastUpdateTime);
        assertNull(user.terminationTime);
        assertEquals(Long.valueOf(1L), user.institutionId);
        assertTrue(user.isActive());

        // privileges on the user entity
        assertEquals(1, user.entityPrivileges.size());
        final EntityPrivilege privilege = user.entityPrivileges.iterator().next();
        assertEquals(EntityType.USER, privilege.entityType);
        assertEquals("user-uuid-3", privilege.userUUID);
        assertTrue(this.userDAO.byPK(3L).get().entityPrivileges.isEmpty());
    }

    @Test
    public void testByPKNotFound() {
        assertNotFound(this.userDAO.byPK(9999L));
    }

    @Test
    public void testByModelId() {
        assertEquals(Long.valueOf(3L), this.userDAO.byModelId("user-uuid-3").get().id);
        assertEquals("user-uuid-3", this.userDAO.byModelId("3").get().uuid);
        assertNotFound(this.userDAO.byModelId("unknown-uuid"));
        assertNotFound(this.userDAO.byModelId("9999"));
    }

    @Test
    public void testModelIdToPK() {
        assertEquals(Long.valueOf(3L), this.userDAO.modelIdToPK("user-uuid-3"));
        assertEquals(Long.valueOf(3L), this.userDAO.modelIdToPK("3"));
        assertNull(this.userDAO.modelIdToPK("unknown-uuid"));
    }

    @Test
    public void testGetUserIdByUUID() {
        assertEquals(Long.valueOf(4L), this.userDAO.getUserIdByUUID("user-uuid-4").get());
        assertEquals(Long.valueOf(1L), this.userDAO.getUserIdByUUID("super-admin").get());
        assertNotFound(this.userDAO.getUserIdByUUID("unknown-uuid"));
    }

    @Test
    public void testIsActive() {
        assertTrue(this.userDAO.isActive("user-uuid-2"));
        assertTrue(this.userDAO.isActive("2"));
        assertFalse(this.userDAO.isActive("user-uuid-4"));
        assertFalse(this.userDAO.isActive("4"));
        assertFalse(this.userDAO.isActive("unknown-uuid"));
        assertFalse(this.userDAO.isActive("9999"));
        assertFalse(this.userDAO.isActive(null));
        assertFalse(this.userDAO.isActive(" "));
    }

    @Test
    public void testByUsername() {
        final Result<ServerUser> result = this.userDAO.byUsername("anna");
        assertNoError(result);

        final ServerUser user = result.get();
        assertEquals(Long.valueOf(2L), user.getId());
        assertEquals("anna", user.getUsername());
        assertEquals("password-hash-2", user.getPassword());
        assertEquals("user-uuid-2", user.getUserInfo().uuid);
    }

    @Test
    public void testByUsernameNotFound() {
        // inactive users are not found by username
        assertNotFound(this.userDAO.byUsername("clara"));
        assertNotFound(this.userDAO.byUsername("unknown"));
        // username is matched exactly
        assertNotFound(this.userDAO.byUsername("ann"));
    }

    @Test
    public void testExistsUserByUsername() {
        // finds active and inactive users
        assertEquals(Long.valueOf(2L), this.userDAO.existsUserByUsername("anna").get().getId());
        assertEquals(Long.valueOf(4L), this.userDAO.existsUserByUsername("clara").get().getId());
        assertNotFound(this.userDAO.existsUserByUsername("unknown"));
        assertNotFound(this.userDAO.existsUserByUsername("ann"));
    }

    @Test
    public void testAllOf() {
        final Result<Collection<UserInfo>> result = this.userDAO.allOf(ids(2L, 4L, 9999L));
        assertNoError(result);
        assertEquals(ids(2L, 4L), ids(result.get()));
    }

    @Test
    public void testAllOfEmptyOrNull() {
        Result<Collection<UserInfo>> result = this.userDAO.allOf(Collections.<Long> emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());

        result = this.userDAO.allOf((Set<Long>) null);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testAllMatchingWithoutFilter() {
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testAllMatchingActive() {
        assertEquals(ids(1L, 2L, 3L), ids(allMatching(filter(API.ACTIVE_FILTER, "true"), null)));
        assertEquals(ids(4L), ids(allMatching(filter(API.ACTIVE_FILTER, "false"), null)));
    }

    @Test
    public void testAllMatchingAttributes() {
        // text attributes are SQL wildcards (%value%)
        assertEquals(ids(2L), ids(allMatching(filter(Domain.USER.ATTR_NAME, "Ann"), null)));
        assertEquals(ids(2L, 4L), ids(allMatching(filter(Domain.USER.ATTR_SURNAME, "Muster"), null)));
        assertEquals(ids(1L, 3L), ids(allMatching(filter(Domain.USER.ATTR_USERNAME, "er"), null)));
        assertEquals(ids(2L, 3L), ids(allMatching(filter(Domain.USER.ATTR_EMAIL, "example.com"), null)));
        assertEquals(ids(2L), ids(allMatching(filter(Domain.USER.ATTR_LANGUAGE, "de"), null)));
    }

    @Test
    public void testAllMatchingCreationTime() {
        // creation time filter is inclusive
        assertEquals(ids(3L, 4L), ids(allMatching(filter(Domain.USER.ATTR_CREATION_TIME, "2000"), null)));
    }

    @Test
    public void testAllMatchingPrePredicated() {
        assertEquals(ids(2L, 3L), ids(allMatching(new FilterMap(), Arrays.asList(2L, 3L))));
        assertEquals(ids(2L), ids(allMatching(filter(Domain.USER.ATTR_SURNAME, "Muster"), Arrays.asList(2L, 3L))));
        // an empty pre predicated collection means no restriction
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), Collections.emptyList())));
    }

    @Test
    public void testGetAllOwnedIds() {
        // a user owns its own account
        final Result<Set<Long>> result = this.userDAO.getAllOwnedIds("user-uuid-2");
        assertNoError(result);
        assertEquals(ids(2L), result.get());
        assertTrue(this.userDAO.getAllOwnedIds("unknown-uuid").get().isEmpty());
    }

    // ---- create -----------------------------------------------------------------------------

    @Test
    public void testCreateNew() {
        final long before = System.currentTimeMillis();
        final UserMod data = new UserMod(
                null, "Dora", "Neu", "dora", "secret", "secret", "dora@example.com",
                Locale.GERMAN, ZURICH, new HashSet<>(Arrays.asList("TEACHER", "UNKNOWN_ROLE")), 3L);

        final Result<UserInfo> result = this.userDAO.createNew(data);
        assertNoError(result);

        final UserInfo created = result.get();
        assertNotNull(created.id);
        assertTrue(created.id > 4L);
        assertNotNull(created.uuid);
        assertEquals("Dora", created.name);
        assertEquals("Neu", created.surname);
        assertEquals("dora", created.username);
        assertEquals("dora@example.com", created.email);
        assertEquals(Locale.GERMAN, created.language);
        assertEquals(ZURICH, created.timeZone);
        // unknown roles are filtered out
        assertEquals(Collections.singleton("TEACHER"), created.roles);
        assertEquals(Long.valueOf(3L), created.institutionId);
        assertTrue(created.creationTime >= before);
        assertEquals(created.creationTime, created.lastUpdateTime);
        assertNull(created.terminationTime);

        // the password is stored encoded
        final String storedPassword = this.userDAO.byUsername("dora").get().getPassword();
        assertNotEquals("secret", storedPassword);
        assertTrue(this.userPasswordEncoder.matches("secret", storedPassword));
    }

    @Test
    public void testCreateNewIgnoresGivenUUID() {
        final UserMod data = new UserMod(
                "given-uuid", "Dora", null, "dora", "secret", "secret", null,
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null);

        final UserInfo created = this.userDAO.createNew(data).get();
        // a new uuid is always generated
        assertNotEquals("given-uuid", created.uuid);
        assertNull(created.email);
    }

    @Test
    public void testCreateNewPasswordMismatch() {
        UserMod data = new UserMod(
                null, "Dora", null, "dora", "secret", "other", null,
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null);
        Result<UserInfo> result = this.userDAO.createNew(data);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof APIErrorException);

        // no password at all
        data = new UserMod(
                null, "Dora", null, "dora", null, null, null,
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null);
        result = this.userDAO.createNew(data);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof APIErrorException);

        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testCreateNewDuplicates() {
        // same username as an active user
        assertDuplicate(this.userDAO.createNew(newUser("anna", null)));
        // same username as an inactive user
        assertDuplicate(this.userDAO.createNew(newUser("clara", null)));
        // same email
        assertDuplicate(this.userDAO.createNew(newUser("dora", "anna@example.com")));

        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    // ---- save -------------------------------------------------------------------------------

    @Test
    public void testSave() {
        final long before = System.currentTimeMillis();
        final UserInfo data = new UserInfo(
                9L, "user-uuid-2", "Anna2", "Muster2", "anna2", "anna2@example.com",
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("ADMIN"), 9L, 9L, 9L, 2L);

        final Result<UserInfo> result = this.userDAO.save(data);
        assertNoError(result);

        final UserInfo saved = result.get();
        assertEquals(Long.valueOf(2L), saved.id);
        assertEquals("Anna2", saved.name);
        assertEquals("Muster2", saved.surname);
        assertEquals("anna2", saved.username);
        assertEquals("anna2@example.com", saved.email);
        assertEquals(Locale.ENGLISH, saved.language);
        assertEquals(DateTimeZone.UTC, saved.timeZone);
        assertEquals(Collections.singleton("ADMIN"), saved.roles);
        assertEquals(Long.valueOf(2L), saved.institutionId);
        assertTrue(saved.lastUpdateTime >= before);
        // uuid, creation and termination time and password are not changed by save
        assertEquals("user-uuid-2", saved.uuid);
        assertEquals(Long.valueOf(1000L), saved.creationTime);
        assertNull(saved.terminationTime);
        assertEquals("password-hash-2", this.userDAO.byUsername("anna2").get().getPassword());

        assertEquals("Bert", this.userDAO.byPK(3L).get().name);
    }

    @Test
    public void testSaveKeepsOwnUsernameAndEmail() {
        final UserInfo data = new UserInfo(
                null, "user-uuid-3", "Bert2", "Beispiel", "bert", "bert@example.com",
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null, null, null, 2L);

        final Result<UserInfo> result = this.userDAO.save(data);
        assertNoError(result);
        assertEquals("Bert2", result.get().name);
    }

    @Test
    public void testSaveWithoutEmail() {
        final UserInfo data = new UserInfo(
                null, "user-uuid-3", "Bert", "Beispiel", "bert", null,
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null, null, null, 2L);

        final UserInfo saved = this.userDAO.save(data).get();
        // a missing email is stored as empty string
        assertEquals("", saved.email);
    }

    @Test
    public void testSaveDuplicates() {
        assertDuplicate(this.userDAO.save(new UserInfo(
                null, "user-uuid-3", "Bert", null, "anna", null,
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null, null, null, 2L)));
        assertDuplicate(this.userDAO.save(new UserInfo(
                null, "user-uuid-3", "Bert", null, "bert", "anna@example.com",
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null, null, null, 2L)));

        final UserInfo user = this.userDAO.byPK(3L).get();
        assertEquals("bert", user.username);
        assertEquals("bert@example.com", user.email);
    }

    @Test
    public void testSaveUnknown() {
        assertNotFound(this.userDAO.save(new UserInfo(
                null, "unknown-uuid", "Name", null, "name", null,
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null, null, null, null)));
    }

    // ---- password ---------------------------------------------------------------------------

    @Test
    public void testChangePassword() {
        final long before = System.currentTimeMillis();

        final Result<UserInfo> result = this.userDAO.changePassword("user-uuid-3", "new-secret");
        assertNoError(result);
        assertTrue(result.get().lastUpdateTime >= before);

        final ServerUser user = this.userDAO.byUsername("bert").get();
        assertTrue(this.userPasswordEncoder.matches("new-secret", user.getPassword()));
        // nothing else changed
        assertEquals("Bert", user.getUserInfo().name);
        assertEquals("bert@example.com", user.getUserInfo().email);
        assertEquals(Collections.singleton("TEACHER"), user.getUserInfo().roles);
        assertEquals("password-hash-2", this.userDAO.byUsername("anna").get().getPassword());
    }

    @Test
    public void testChangePasswordByPK() {
        assertNoError(this.userDAO.changePassword("3", "new-secret"));
        assertTrue(this.userPasswordEncoder.matches(
                "new-secret",
                this.userDAO.byUsername("bert").get().getPassword()));
    }

    @Test
    public void testChangePasswordUnknown() {
        assertNotFound(this.userDAO.changePassword("unknown-uuid", "new-secret"));
        assertNotFound(this.userDAO.changePassword("9999", "new-secret"));
    }

    // ---- synchronization --------------------------------------------------------------------

    @Test
    public void testSynchronizeUserAccountNewUser() {
        final UserMod data = new UserMod(
                "sync-uuid", "Emil", "Sync", "emil", "synced-password-hash", "synced-password-hash",
                "emil@example.com", Locale.GERMAN, ZURICH, Collections.singleton("PROCTOR"), 5L);

        final Result<UserInfo> result = this.userDAO.synchronizeUserAccount(data);
        assertNoError(result);

        final UserInfo user = result.get();
        // the given uuid is used
        assertEquals("sync-uuid", user.uuid);
        assertEquals("Emil", user.name);
        assertEquals("Sync", user.surname);
        assertEquals("emil", user.username);
        assertEquals("emil@example.com", user.email);
        assertEquals(Locale.GERMAN, user.language);
        assertEquals(ZURICH, user.timeZone);
        assertEquals(Collections.singleton("PROCTOR"), user.roles);
        assertEquals(Long.valueOf(5L), user.institutionId);
        assertNull(user.terminationTime);

        // the password is taken as given (already encoded by the synchronizing service)
        assertEquals("synced-password-hash", this.userDAO.byUsername("emil").get().getPassword());
    }

    @Test
    public void testSynchronizeUserAccountExistingByUUID() {
        final long before = System.currentTimeMillis();
        final UserMod data = new UserMod(
                "user-uuid-3", "Bert2", "Beispiel2", "bert2", "synced-password-hash", "synced-password-hash",
                "bert2@example.com", Locale.GERMAN, ZURICH, Collections.singleton("PROCTOR"), 5L);

        final Result<UserInfo> result = this.userDAO.synchronizeUserAccount(data);
        assertNoError(result);

        final UserInfo user = result.get();
        assertEquals(Long.valueOf(3L), user.id);
        assertEquals("user-uuid-3", user.uuid);
        assertEquals("Bert2", user.name);
        assertEquals("Beispiel2", user.surname);
        assertEquals("bert2", user.username);
        assertEquals("bert2@example.com", user.email);
        assertEquals(Locale.GERMAN, user.language);
        assertEquals(ZURICH, user.timeZone);
        assertEquals(Collections.singleton("PROCTOR"), user.roles);
        assertEquals(Long.valueOf(5L), user.institutionId);
        assertEquals(Long.valueOf(2000L), user.creationTime);
        assertTrue(user.lastUpdateTime >= before);
        assertEquals("synced-password-hash", this.userDAO.byUsername("bert2").get().getPassword());
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testSynchronizeUserAccountExistingByUsername() {
        // unknown uuid but existing active username: the existing user is updated and keeps its uuid
        final UserMod data = new UserMod(
                "other-uuid", "Anna2", "Muster", "anna", "synced-password-hash", "synced-password-hash",
                "anna@example.com", Locale.GERMAN, ZURICH, Collections.singleton("TEACHER"), 1L);

        final Result<UserInfo> result = this.userDAO.synchronizeUserAccount(data);
        assertNoError(result);
        assertEquals(Long.valueOf(2L), result.get().id);
        assertEquals("user-uuid-2", result.get().uuid);
        assertEquals("Anna2", result.get().name);
        assertNotFound(this.userDAO.getUserIdByUUID("other-uuid"));
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testSynchronizeUserAccountExistingInactiveByUsername() {
        // unknown uuid but username of an inactive user: the inactive user is updated and stays inactive
        final UserMod data = new UserMod(
                "other-uuid", "Clara2", "Muster", "clara", "synced-password-hash", "synced-password-hash",
                null, Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), 2L);

        final Result<UserInfo> result = this.userDAO.synchronizeUserAccount(data);
        assertNoError(result);
        assertEquals(Long.valueOf(4L), result.get().id);
        assertEquals("user-uuid-4", result.get().uuid);
        assertEquals("Clara2", result.get().name);
        assertEquals(Collections.singleton("TEACHER"), result.get().roles);
        assertEquals(Long.valueOf(5000L), result.get().terminationTime);
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testSynchronizeUserAccountExistingWithoutPassword() {
        // without password the existing password is kept
        final UserMod data = new UserMod(
                "user-uuid-3", "Bert2", "Beispiel", "bert", null, null,
                "bert@example.com", Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), 2L);

        final Result<UserInfo> result = this.userDAO.synchronizeUserAccount(data);
        assertNoError(result);
        assertEquals("Bert2", result.get().name);
        assertEquals("password-hash-3", this.userDAO.byUsername("bert").get().getPassword());
    }

    @Test
    public void testSynchronizeUserAccountNewUserWithoutPassword() {
        final UserMod data = new UserMod(
                "sync-uuid", "Emil", "Sync", "emil", null, null,
                null, Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("PROCTOR"), null);

        final Result<UserInfo> result = this.userDAO.synchronizeUserAccount(data);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    @Test
    public void testSynchronizeUserAccountExistingDuplicates() {
        // existing user 3 shall not get the username or email of user 2
        assertDuplicate(this.userDAO.synchronizeUserAccount(new UserMod(
                "user-uuid-3", "Bert", "Beispiel", "anna", "synced-password-hash", "synced-password-hash",
                "bert@example.com", Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), 2L)));
        assertDuplicate(this.userDAO.synchronizeUserAccount(new UserMod(
                "user-uuid-3", "Bert", "Beispiel", "bert", "synced-password-hash", "synced-password-hash",
                "anna@example.com", Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), 2L)));

        final UserInfo user = this.userDAO.byPK(3L).get();
        assertEquals("bert", user.username);
        assertEquals("bert@example.com", user.email);
        assertEquals("password-hash-3", this.userDAO.byUsername("bert").get().getPassword());
    }

    // ---- activation -------------------------------------------------------------------------

    @Test
    public void testSetActive() {
        final long before = System.currentTimeMillis();
        final EntityKey key = new EntityKey("user-uuid-2", EntityType.USER);

        Result<EntityKey> result = this.userDAO.setActive(key, false);
        assertNoError(result);
        assertEquals(key, result.get());

        UserInfo user = this.userDAO.byPK(2L).get();
        assertTrue(user.terminationTime >= before);
        assertTrue(user.lastUpdateTime >= before);
        assertFalse(this.userDAO.isActive("user-uuid-2"));
        // inactive users cannot be found by username anymore
        assertNotFound(this.userDAO.byUsername("anna"));
        assertNull(this.userDAO.byPK(3L).get().terminationTime);

        result = this.userDAO.setActive(key, true);
        assertNoError(result);
        user = this.userDAO.byPK(2L).get();
        assertNull(user.terminationTime);
        assertNoError(this.userDAO.byUsername("anna"));
    }

    @Test
    public void testSetActiveEntity() {
        final UserInfo inactive = this.userDAO.byPK(4L).get();
        final Result<UserInfo> result = this.userDAO.setActive(inactive, true);
        assertNoError(result);
        assertNull(result.get().terminationTime);
        assertTrue(this.userDAO.isActive("user-uuid-4"));
    }

    @Test
    public void testSetActiveUnknown() {
        assertNotFound(this.userDAO.setActive(new EntityKey("unknown-uuid", EntityType.USER), false));
    }

    // ---- delete -----------------------------------------------------------------------------

    @Test
    public void testDelete() {
        final Set<EntityKey> keys = new HashSet<>(Arrays.asList(
                new EntityKey(2L, EntityType.USER),
                new EntityKey("user-uuid-3", EntityType.USER),
                new EntityKey(9999L, EntityType.USER),
                new EntityKey(1L, EntityType.EXAM)));

        final Result<Collection<EntityKey>> result = this.userDAO.delete(keys);
        assertNoError(result);
        // the keys of the deleted users are returned with the uuid as model id
        assertEquals(
                new HashSet<>(Arrays.asList(
                        new EntityKey("user-uuid-2", EntityType.USER),
                        new EntityKey("user-uuid-3", EntityType.USER))),
                new HashSet<>(result.get()));

        assertEquals(ids(1L, 4L), ids(allMatching(new FilterMap(), null)));
        // all privileges of the deleted users are deleted too
        assertTrue(this.entityPrivilegeDAO.getEntityPrivilegesForUser("user-uuid-2").get().isEmpty());
        assertTrue(this.entityPrivilegeDAO.getEntityPrivilegesForUser("user-uuid-3").get().isEmpty());
        assertTrue(this.entityPrivilegeDAO.getEntityPrivileges(EntityType.EXAM, 1L).get().isEmpty());
    }

    @Test
    public void testDeleteEmpty() {
        final Result<Collection<EntityKey>> result = this.userDAO.delete(Collections.emptySet());
        assertNoError(result);
        assertTrue(result.get().isEmpty());
        assertEquals(ALL_IDS, ids(allMatching(new FilterMap(), null)));
    }

    // ---- helper -----------------------------------------------------------------------------

    private UserMod newUser(final String username, final String email) {
        return new UserMod(
                null, "Name", null, username, "secret", "secret", email,
                Locale.ENGLISH, DateTimeZone.UTC, Collections.singleton("TEACHER"), null);
    }

    private Collection<UserInfo> allMatching(final FilterMap filterMap, final Collection<Long> prePredicated) {
        final Result<Collection<UserInfo>> result = this.userDAO.allMatching(filterMap, prePredicated);
        assertNoError(result);
        return result.get();
    }

    private static FilterMap filter(final String name, final String value) {
        return new FilterMap.Builder().put(name, value).create();
    }

    private static Set<Long> ids(final Long... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private static Set<Long> ids(final Collection<UserInfo> users) {
        return users.stream().map(u -> u.id).collect(Collectors.toSet());
    }

    private static void assertDuplicate(final Result<?> result) {
        assertTrue("Expected an error result", result.hasError());
        assertTrue(
                "Expected DuplicateEntityException but was: " + result.getError(),
                result.getError() instanceof DuplicateEntityException);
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
