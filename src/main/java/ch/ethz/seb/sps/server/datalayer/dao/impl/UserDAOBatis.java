/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao.impl;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.UserRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.*;

import java.util.*;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTimeZone;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sps.domain.Domain;
import ch.ethz.seb.sps.domain.api.API;
import ch.ethz.seb.sps.domain.api.API.UserRole;
import ch.ethz.seb.sps.domain.api.APIError.APIErrorType;
import ch.ethz.seb.sps.domain.api.APIErrorException;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.user.EntityPrivilege;
import ch.ethz.seb.sps.domain.model.user.ServerUser;
import ch.ethz.seb.sps.domain.model.user.UserAccount;
import ch.ethz.seb.sps.domain.model.user.UserInfo;
import ch.ethz.seb.sps.domain.model.user.UserMod;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.UserRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.UserRecordMapper;
import ch.ethz.seb.sps.server.datalayer.batis.model.UserRecord;
import ch.ethz.seb.sps.server.datalayer.dao.DuplicateEntityException;
import ch.ethz.seb.sps.server.datalayer.dao.EntityPrivilegeDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.UserDAO;
import ch.ethz.seb.sps.utils.Constants;
import ch.ethz.seb.sps.utils.Result;
import ch.ethz.seb.sps.utils.Utils;

@Service
public class UserDAOBatis implements UserDAO {

    private static final Logger log = LoggerFactory.getLogger(UserDAOBatis.class);

    private final UserRecordMapper userRecordMapper;
    private final PasswordEncoder userPasswordEncoder;
    private final EntityPrivilegeDAO entityPrivilegeDAO;

    public UserDAOBatis(
            final UserRecordMapper userRecordMapper,
            final PasswordEncoder userPasswordEncoder,
            final EntityPrivilegeDAO entityPrivilegeDAO) {

        super();
        this.userRecordMapper = userRecordMapper;
        this.userPasswordEncoder = userPasswordEncoder;
        this.entityPrivilegeDAO = entityPrivilegeDAO;
    }

    @Override
    public EntityType entityType() {
        return EntityType.USER;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ServerUser> byUsername(final String username) {
        return recordByUsernameActive(username)
                .map(this::sebServerUserFromRecord);
    }

    @Override
    public Result<ServerUser> existsUserByUsername(String username) {
        return recordByUsername(username)
                .map(this::sebServerUserFromRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<UserInfo> byPK(final Long id) {
        return Result.tryCatch(() -> {
            return this.userRecordMapper
                    .selectByPrimaryKey(id)
                    .orElseThrow(() -> new NoResourceFoundException(EntityType.USER, "For id: " + id));
        })
                .map(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<UserInfo> byModelId(final String id) {
        try {
            return this.byPK(Long.parseLong(id));
        } catch (final Exception e) {
            return getUserIdByUUID(id)
                    .flatMap(this::byPK);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Long modelIdToPK(final String modelId) {
        final Long pk = isPK(modelId);
        if (pk != null) {
            return pk;
        } else {
            return pkByUUID(modelId).getOr(null);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Long> getUserIdByUUID(final String userUUID) {
        return pkByUUID(userUUID);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActive(final String modelId) {
        if (StringUtils.isBlank(modelId)) {
            return false;
        }

        final Long pk = modelIdToPK(modelId);
        if (pk == null) {
            return false;
        }

        return this.userRecordMapper.count(c -> c
                .where(UserRecordDynamicSqlSupport.id, isEqualTo(pk))
                .and(UserRecordDynamicSqlSupport.terminationTime, SqlBuilder.isNull())) > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<UserInfo>> allMatching(
            final FilterMap filterMap,
            final Collection<Long> prePredicated) {

        return Result.tryCatch(() -> {
            final Boolean active = filterMap.getBooleanObject(API.ACTIVE_FILTER);

            return this.userRecordMapper
                    .select(c -> c
                    .where(
                            UserRecordDynamicSqlSupport.terminationTime,
                            (active != null) ? active ? SqlBuilder.isNull() : SqlBuilder.isNotNull()
                                    : SqlBuilder.isEqualToWhenPresent(() -> null))

                    .and(
                            UserRecordDynamicSqlSupport.name,
                            isLikeWhenPresent(filterMap.getSQLWildcard(Domain.USER.ATTR_NAME)))
                    .and(
                            UserRecordDynamicSqlSupport.surname,
                            isLikeWhenPresent(filterMap.getSQLWildcard(Domain.USER.ATTR_SURNAME)))
                    .and(
                            UserRecordDynamicSqlSupport.username,
                            isLikeWhenPresent(filterMap.getSQLWildcard(Domain.USER.ATTR_USERNAME)))
                    .and(
                            UserRecordDynamicSqlSupport.email,
                            isLikeWhenPresent(filterMap.getSQLWildcard(Domain.USER.ATTR_EMAIL)))
                    .and(
                            UserRecordDynamicSqlSupport.language,
                            isLikeWhenPresent(filterMap.getString(Domain.USER.ATTR_LANGUAGE)))
                    .and(
                            UserRecordDynamicSqlSupport.creationTime,
                            SqlBuilder.isGreaterThanOrEqualToWhenPresent(
                                    filterMap.getLong(Domain.USER.ATTR_CREATION_TIME)))
                    .and(
                            UserRecordDynamicSqlSupport.id,
                            SqlBuilder.isInWhenPresent((prePredicated == null)
                                    ? Collections.emptyList()
                                    : prePredicated)))
                    .stream()
                    .map(this::toDomainModel)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Set<Long>> getAllOwnedIds(final String userUUID) {
        return Result.tryCatch(() -> {
            final List<Long> result = this.userRecordMapper
                    .selectIdsByExample()
                    .where(
                            UserRecordDynamicSqlSupport.uuid,
                            SqlBuilder.isEqualTo(userUUID))
                    .build()
                    .execute();

            return Utils.immutableSetOf(result);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<UserInfo>> allOf(final Set<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyList();
            }

            return this.userRecordMapper.select(c -> c
                    .where(UserRecordDynamicSqlSupport.id, isIn(new ArrayList<>(pks))))
                    .stream()
                    .map(this::toDomainModel)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional
    public Result<UserInfo> createNew(final UserMod data) {
        return Result.tryCatch(() -> {

            if (!data.newPasswordMatch()) {
                throw new APIErrorException(APIErrorType.PASSWORD_MISMATCH);
            }

            checkUniqueUsername(data);
            checkUniqueMailAddress(data);

            final long now = Utils.getMillisecondsNow();

            final UserRecord recordToSave = new UserRecord(
                    null,
                    UUID.randomUUID().toString(),
                    data.name,
                    data.surname,
                    data.username,
                    this.userPasswordEncoder.encode(data.getNewPassword()),
                    data.email,
                    data.language.toLanguageTag(),
                    data.timeZone.getID(),
                    fromUserRoles(data.roles),
                    now,
                    now,
                    null,
                    data.institutionId);

            this.userRecordMapper.insert(recordToSave);
            final Long newUserPK = recordToSave.getId();
            return this.userRecordMapper
                    .selectByPrimaryKey(newUserPK)
                    .orElseThrow(() -> new NoResourceFoundException(EntityType.USER, String.valueOf(newUserPK)));
        })
                .map(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<UserInfo> synchronizeUserAccount(final UserMod userData) {
        return Result.tryCatch(() -> {

            final String newPassword = userData.getNewPassword() != null ? userData.getNewPassword().toString() : null;
            // check if user already exists
            final Result<UserRecord> userRecord = this
                    .recordByUUID(userData.uuid)
                    .onErrorDo(error -> this.recordByUsername(userData.username).getOrThrow());

            if (userRecord.hasError() && userRecord.getError() instanceof NoResourceFoundException) {
                // user do not exist yet. create new one with the given attributes
                checkUniqueUsername(userData);
                if (newPassword == null) {
                    throw new IllegalArgumentException("No Password sent for new user: " + userData.username);
                }
                final long now = Utils.getMillisecondsNow();
                final UserRecord recordToSave = new UserRecord(
                        null,
                        (userData.uuid != null) ? userData.uuid : UUID.randomUUID().toString(),
                        userData.name,
                        userData.surname,
                        userData.username,
                        newPassword,
                        userData.email,
                        userData.language.toLanguageTag(),
                        userData.timeZone.getID(),
                        fromUserRoles(userData.roles),
                        now,
                        now,
                        null,
                        userData.institutionId);

                this.userRecordMapper.insert(recordToSave);
                return this.userRecordMapper
                        .selectByPrimaryKey(recordToSave.getId())
                        .orElseThrow(() -> new NoResourceFoundException(
                                EntityType.USER,
                                String.valueOf(recordToSave.getId())));

            } else {


                // user already exists. do sync user data for existing user
                final UserRecord record = userRecord.getOrThrow();
                // check that there is no other user with the same username or email
                // NOTE: exclude the found user by its own uuid, since it might have been found by username
                //       with another uuid than the one given by the synchronization data
                checkUniqueUsername(userData.username, record.getUuid());
                checkUniqueMailAddress(userData.email, record.getUuid());

                final UserRecord newRecord = new UserRecord(
                        record.getId(),
                        null,
                        userData.name,
                        userData.surname,
                        userData.username,
                        newPassword,
                        userData.email,
                        userData.language.toLanguageTag(),
                        userData.timeZone.getID(),
                        fromUserRoles(userData.roles),
                        null,
                        Utils.getMillisecondsNow(),
                        null,
                        userData.institutionId);

                this.userRecordMapper.updateByPrimaryKeySelective(newRecord);
                return this.userRecordMapper
                        .selectByPrimaryKey(record.getId())
                        .orElseThrow(() -> new NoResourceFoundException(
                                EntityType.USER,
                                String.valueOf(record.getId())));
            }
        })
                .map(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<UserInfo> save(final UserInfo data) {
        return recordByUUID(data.uuid)
                .map(record -> {

                    checkUniqueUsername(data);
                    checkUniqueMailAddress(data);

                    final UserRecord newRecord = new UserRecord(
                            record.getId(),
                            null,
                            data.name,
                            data.surname,
                            data.username,
                            null,
                            (data.email == null) ? "" : data.email,
                            data.language.toLanguageTag(),
                            data.timeZone.getID(),
                            fromUserRoles(data.roles),
                            null,
                            Utils.getMillisecondsNow(),
                            null,
                            data.institutionId);

                    this.userRecordMapper.updateByPrimaryKeySelective(newRecord);
                    return this.userRecordMapper
                            .selectByPrimaryKey(record.getId())
                            .orElseThrow(() -> new NoResourceFoundException(
                                    EntityType.USER,
                                    String.valueOf(record.getId())));
                })
                .map(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> delete(final Set<EntityKey> all) {
        return Result.tryCatch(() -> {

            final List<Long> ids = extractListOfPKs(all);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            // get all user records for later processing
            final List<UserRecord> users = this.userRecordMapper.select(c -> c
                    .where(UserRecordDynamicSqlSupport.id, isIn(ids)));

            // delete all involved entity privileges
            users.forEach(user -> this.entityPrivilegeDAO.deleteAllPrivilegesForUser(user.getUuid()));

            // then delete the user account
            this.userRecordMapper.delete(c -> c
                    .where(UserRecordDynamicSqlSupport.id, isIn(ids)));

            return users.stream()
                    .map(rec -> new EntityKey(rec.getUuid(), EntityType.USER))
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional
    public Result<UserInfo> changePassword(final String modelId, final CharSequence newPassword) {
        return byModelId(modelId)
                .map(userInfo -> {
                    final UserRecord newRecord = new UserRecord(
                            userInfo.id,
                            null,
                            null,
                            null,
                            null,
                            this.userPasswordEncoder.encode(newPassword),
                            null,
                            null,
                            null,
                            null,
                            null,
                            Utils.getMillisecondsNow(),
                            null,
                            null);
                    this.userRecordMapper.updateByPrimaryKeySelective(newRecord);
                    return this.userRecordMapper
                            .selectByPrimaryKey(userInfo.id)
                            .orElseThrow(() -> new NoResourceFoundException(
                                    EntityType.USER,
                                    String.valueOf(userInfo.id)));
                })
                .map(this::toDomainModel)
                .onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<EntityKey> setActive(final EntityKey entityKey, final boolean active) {
        return pkByUUID(entityKey.modelId)
                .map(pk -> {

                    final long now = Utils.getMillisecondsNow();

                    this.userRecordMapper.update(c -> c
                            .set(lastUpdateTime).equalTo(now)
                            .set(terminationTime).equalToOrNull(active ? null : now)
                            .where(id, isEqualTo(pk)));

                    return entityKey;
                });
    }

    private Result<Long> pkByUUID(final String userUUID) {

        return Result.tryCatch(() -> {
            final List<Long> execute = this.userRecordMapper
                    .selectIdsByExample()
                    .where(UserRecordDynamicSqlSupport.uuid, SqlBuilder.isEqualTo(userUUID))
                    .build()
                    .execute();

            if (execute == null || execute.isEmpty()) {
                throw new NoResourceFoundException(EntityType.USER, userUUID);
            }

            return execute.getFirst();
        });
    }

    private Result<UserRecord> recordByUsernameActive(final String username) {
        return getSingleResource(
                username,
                this.userRecordMapper
                        .select(c -> c
                                .where(UserRecordDynamicSqlSupport.username, isEqualTo(username))
                                .and(UserRecordDynamicSqlSupport.terminationTime, SqlBuilder.isNull())));
    }

    private Result<UserRecord> recordByUsername(final String username) {
        return getSingleResource(
                username,
                this.userRecordMapper
                        .select(c -> c.where(UserRecordDynamicSqlSupport.username, isEqualTo(username))));
    }

    private Result<UserRecord> recordByUUID(final String uuid) {
        return getSingleResource(
                uuid,
                this.userRecordMapper
                        .select(c -> c
                                .where(UserRecordDynamicSqlSupport.uuid, isEqualTo(uuid))));
    }

    private UserInfo toDomainModel(final UserRecord record) {

        final Set<String> roles = totUserRoles(record);

        return new UserInfo(
                record.getId(),
                record.getUuid(),
                record.getName(),
                record.getSurname(),
                record.getUsername(),
                record.getEmail(),
                Locale.forLanguageTag(record.getLanguage()),
                DateTimeZone.forID(record.getTimezone()),
                roles,
                record.getCreationTime(),
                record.getLastUpdateTime(),
                record.getTerminationTime(),
                getEntityPrivileges(record.getId()),
                record.getInstitutionId());
    }

    private Collection<EntityPrivilege> getEntityPrivileges(final Long id) {
        try {

            if (id == null) {
                return Collections.emptyList();
            }

            return this.entityPrivilegeDAO
                    .getEntityPrivileges(EntityType.USER, id)
                    .getOrThrow();

        } catch (final Exception e) {
            log.error("Failed to get entity privileges for User: {}", id, e);
            return Collections.emptyList();
        }
    }

    private Set<String> totUserRoles(final UserRecord record) {
        return (record.getRoles() != null)
                ? new HashSet<>(Arrays.asList(StringUtils.split(record.getRoles(), Constants.LIST_SEPARATOR)))
                : null;
    }

    private String fromUserRoles(final Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            return null;
        }

        // Filter out unknown roles
        Set<String> known_roles = roles.stream().filter(r -> {
            try {
                UserRole.valueOf(r);
                return true;
            } catch (Exception e) {
                return false;
            }
        }).collect(Collectors.toSet());


        return StringUtils.join(known_roles, Constants.LIST_SEPARATOR);
    }

    private ServerUser sebServerUserFromRecord(final UserRecord record) {
        return new ServerUser(
                record.getId(),
                toDomainModel(record),
                record.getPassword());
    }

    private void checkUniqueUsername(final UserAccount userAccount) {
        checkUniqueUsername(userAccount.getUsername(), userAccount.getModelId());
    }

    /** Checks that no other user than the one with the given uuid has the given username
     * @param username the username to check
     * @param uuidToExclude the uuid of the user that is allowed to have the username (may be null) */
    private void checkUniqueUsername(final String username, final String uuidToExclude) {
        // check same username already exists
        final long otherUsersWithSameName = this.userRecordMapper
                .count(c -> c
                        .where(UserRecordDynamicSqlSupport.username, isEqualTo(username))
                        .and(UserRecordDynamicSqlSupport.uuid, isNotEqualToWhenPresent(uuidToExclude)));

        if (otherUsersWithSameName > 0) {
            throw new DuplicateEntityException(
                    EntityType.USER,
                    Domain.USER.ATTR_USERNAME,
                    "user:username:username.notunique");
        }
    }

    private void checkUniqueMailAddress(final UserAccount userAccount) {
        checkUniqueMailAddress(userAccount.getEmail(), userAccount.getModelId());
    }

    /** Checks that no other user than the one with the given uuid has the given email address
     * @param email the email address to check, blank addresses are not checked
     * @param uuidToExclude the uuid of the user that is allowed to have the email address (may be null) */
    private void checkUniqueMailAddress(final String email, final String uuidToExclude) {
        if (StringUtils.isBlank(email)) {
            return;
        }

        // check same email already exists
        final long otherUsersWithSameName = this.userRecordMapper
                .count(c -> c
                        .where(UserRecordDynamicSqlSupport.email, isEqualTo(email))
                        .and(UserRecordDynamicSqlSupport.uuid, isNotEqualToWhenPresent(uuidToExclude)));

        if (otherUsersWithSameName > 0) {
            throw new DuplicateEntityException(
                    EntityType.USER,
                    Domain.USER.ATTR_EMAIL,
                    "user:email:email.notunique");
        }
    }

}
