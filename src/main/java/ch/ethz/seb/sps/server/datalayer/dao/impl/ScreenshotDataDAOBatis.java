/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao.impl;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isIn;
import static org.mybatis.dynamic.sql.SqlBuilder.isLikeWhenPresent;

import java.sql.Date;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import ch.ethz.seb.sps.domain.model.PageSortOrder;
import ch.ethz.seb.sps.server.datalayer.batis.custommappers.ScreenshotDataMapper;
import ch.ethz.seb.sps.server.datalayer.batis.custommappers.SearchApplicationMapper;
import ch.ethz.seb.sps.domain.model.service.UserListForApplicationSearch;
import org.apache.commons.lang3.StringUtils;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sps.domain.Domain;
import ch.ethz.seb.sps.domain.api.API;
import ch.ethz.seb.sps.domain.api.API.ScreenshotMetadataType;
import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.service.ScreenshotData;
import ch.ethz.seb.sps.domain.model.service.Session.ImageFormat;
import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataRecordMapper;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.SessionRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotDataRecord;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.ScreenshotDataDAO;
import ch.ethz.seb.sps.utils.Constants;
import ch.ethz.seb.sps.utils.Result;

@Service
public class ScreenshotDataDAOBatis implements ScreenshotDataDAO {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotDataDAOBatis.class);

    private final ScreenshotDataRecordMapper screenshotDataRecordMapper;
    private final ScreenshotDataMapper screenshotDataMapper;
    private final SearchApplicationMapper searchApplicationMapper;

    public ScreenshotDataDAOBatis(
            final ScreenshotDataRecordMapper screenshotDataRecordMapper,
            final ScreenshotDataMapper screenshotDataMapper,
            final SearchApplicationMapper searchApplicationMapper) {

        this.screenshotDataRecordMapper = screenshotDataRecordMapper;
        this.screenshotDataMapper = screenshotDataMapper;
        this.searchApplicationMapper = searchApplicationMapper;
    }

    @Override
    public EntityType entityType() {
        return EntityType.SCREENSHOT_DATA;
    }

    @Override
    @Transactional(readOnly = true)
    public Result<ScreenshotData> byPK(final Long id) {
        return Result.tryCatch(() -> this.screenshotDataRecordMapper
                .selectByPrimaryKey(id)
                .orElseThrow(() -> new NoResourceFoundException(EntityType.SCREENSHOT_DATA, "For id: " + id)))
                .map(this::toDomainModel);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ScreenshotData>> allOf(final Set<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyList();
            }

            return this.screenshotDataRecordMapper
                    .select(c -> c.where(ScreenshotDataRecordDynamicSqlSupport.id, isIn(new ArrayList<>(pks))))
                    .stream()
                    .map(this::toDomainModel)
                    .collect(Collectors.toList());
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ScreenshotDataRecord>> allOfSession(final String sessionUUID) {
        return Result.tryCatch(() -> this.screenshotDataRecordMapper
                .select(c -> c.where(ScreenshotDataRecordDynamicSqlSupport.sessionUuid, SqlBuilder.isEqualTo(sessionUUID))));
    }

    @Override
    @Transactional(readOnly = true)
    @Deprecated
    public Result<ScreenshotDataRecord> getLatest(final String sessionUUID) {
        return Result.tryCatch(() -> {
            final ScreenshotDataRecord latestScreenshotDataRec = getLatestScreenshotDataRec(sessionUUID);
            if (latestScreenshotDataRec == null) {
                throw new NoResourceFoundException(EntityType.SCREENSHOT_DATA, sessionUUID);
            }

            return latestScreenshotDataRec;
        });
    }

    @Override
    public Result<Map<String, ScreenshotDataRecord>> allOfMappedToSession(final List<Long> pks) {
        return Result.tryCatch(() -> {

            if (pks == null || pks.isEmpty()) {
                return Collections.emptyMap();
            }

            return screenshotDataRecordMapper
                    .select(c -> c.where(id, isIn(pks)))
                    .stream()
                    .collect(Collectors.toMap(ScreenshotDataRecord::getSessionUuid, Function.identity()));
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ScreenshotData>> allMatching(
            final FilterMap filterMap,
            final Collection<Long> prePredicated) {

        return Result.tryCatch(() -> {

            return this.screenshotDataRecordMapper
                    .select(c -> c.where(
                            ScreenshotDataRecordDynamicSqlSupport.imageFormat,
                            SqlBuilder.isEqualToWhenPresent(
                                    filterMap.getInteger(Domain.SCREENSHOT_DATA.ATTR_IMAGE_FORMAT)))
                    .and(
                            ScreenshotDataRecordDynamicSqlSupport.metaData,
                            isLikeWhenPresent(filterMap.getSQLWildcard(Domain.SCREENSHOT_DATA.ATTR_META_DATA)))
                    .and(
                            ScreenshotDataRecordDynamicSqlSupport.timestamp,
                            SqlBuilder.isGreaterThanOrEqualToWhenPresent(
                                    filterMap.getLong(Domain.SCREENSHOT_DATA.ATTR_TIMESTAMP)))
                    .and(
                            ScreenshotDataRecordDynamicSqlSupport.id,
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
        return Result.of(Collections.emptySet());
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ScreenshotDataRecord>> searchScreenshotData(final FilterMap filterMap) {
        return Result.tryCatch(() -> {

            final String groupPKs = filterMap.getString(Domain.SESSION.ATTR_GROUP_ID);

            final String sessionUUID = filterMap.getString(API.PARAM_SESSION_ID);
            final String sessionUserName = filterMap.getSQLWildcard(Domain.SESSION.ATTR_CLIENT_NAME);
            final String sessionIpAddress = filterMap.getSQLWildcard(Domain.SESSION.ATTR_CLIENT_IP);
            final String machineName = filterMap.getSQLWildcard(Domain.SESSION.ATTR_CLIENT_MACHINE_NAME);
            final String osName = filterMap.getSQLWildcard(Domain.SESSION.ATTR_CLIENT_OS_NAME);
            final String sebVersion = filterMap.getSQLWildcard(Domain.SESSION.ATTR_CLIENT_VERSION);

            final Long fromTime = filterMap.getLong(API.PARAM_FROM_TIME);
            final Long toTime = filterMap.getLong(API.PARAM_TO_TIME);

            // TODO try to do this in two stages without join
            // This should be possible since this is used always with sessionUUID not null (check this)
            // Then first query for the session if no session (to use the data from). Query for all data in this session
            return this.screenshotDataRecordMapper.select(c -> {
                final var queryBuilder = c
                        .join(SessionRecordDynamicSqlSupport.sessionRecord)
                        .on(
                                SessionRecordDynamicSqlSupport.uuid,
                                SqlBuilder.isEqualTo(ScreenshotDataRecordDynamicSqlSupport.sessionUuid))

                        // session constraint
                        .where(SessionRecordDynamicSqlSupport.uuid, SqlBuilder.isEqualToWhenPresent(sessionUUID))

                        // session data constraint
                        .and(SessionRecordDynamicSqlSupport.clientName,
                                SqlBuilder.isLikeWhenPresent(sessionUserName))
                        .and(SessionRecordDynamicSqlSupport.clientIp,
                                SqlBuilder.isLikeWhenPresent(sessionIpAddress))
                        .and(SessionRecordDynamicSqlSupport.clientMachineName,
                                SqlBuilder.isLikeWhenPresent(machineName))
                        .and(SessionRecordDynamicSqlSupport.clientOsName, SqlBuilder.isLikeWhenPresent(osName))
                        .and(SessionRecordDynamicSqlSupport.clientVersion, SqlBuilder.isLikeWhenPresent(sebVersion))

                        // time range constraint
                        .and(
                                ScreenshotDataRecordDynamicSqlSupport.timestamp,
                                SqlBuilder.isGreaterThanOrEqualToWhenPresent(fromTime))
                        .and(
                                ScreenshotDataRecordDynamicSqlSupport.timestamp,
                                SqlBuilder.isLessThanOrEqualToWhenPresent(toTime));

                // group constraint
                if (groupPKs != null) {
                    if (groupPKs.contains(Constants.LIST_SEPARATOR)) {
                        final List<Long> pksAsList = Arrays.stream(StringUtils.split(groupPKs, Constants.LIST_SEPARATOR))
                                .map(Long::parseLong)
                                .collect(Collectors.toList());
                        queryBuilder.and(
                                SessionRecordDynamicSqlSupport.groupId,
                                SqlBuilder.isInWhenPresent(pksAsList));
                    } else {
                        queryBuilder.and(
                                SessionRecordDynamicSqlSupport.groupId,
                                SqlBuilder.isEqualToWhenPresent(Long.parseLong(groupPKs)));
                    }
                }

                // meta data constraint
                final ScreenshotMetadataType[] metaData = API.ScreenshotMetadataType.values();
                for (final ScreenshotMetadataType mc : metaData) {
                    final String sqlWildcard = filterMap.getSQLWildcard(mc.parameterName);
                    if (sqlWildcard == null) {
                        continue;
                    }

                    final String value =
                            Constants.PERCENTAGE_STRING +
                                    Constants.DOUBLE_QUOTE +
                                    mc.parameterName +
                                    Constants.DOUBLE_QUOTE +
                                    sqlWildcard;

                    queryBuilder.and(
                            ScreenshotDataRecordDynamicSqlSupport.metaData,
                            SqlBuilder.isLike(value));
                }

                return queryBuilder;
            });
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<List<Date>> selectMatchingScreenshotDataPerDay(FilterMap filterMap){

        final Long fromTime = filterMap.getLong(API.PARAM_FROM_TIME);
        final Long toTime = filterMap.getLong(API.PARAM_TO_TIME);

        return Result.tryCatch(() -> {
            QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Date>>>.QueryExpressionWhereBuilder queryBuilder =
                    this.screenshotDataMapper
                            .selectTimestampsAsDates()
                            .where(
                                    ScreenshotDataRecordDynamicSqlSupport.timestamp,
                                    SqlBuilder.isGreaterThanOrEqualToWhenPresent(fromTime))
                            .and(
                                    ScreenshotDataRecordDynamicSqlSupport.timestamp,
                                    SqlBuilder.isLessThanOrEqualToWhenPresent(toTime));

            // meta data constraint
            final ScreenshotMetadataType[] metaData = API.ScreenshotMetadataType.values();
            for (final ScreenshotMetadataType mc : metaData) {
                final String sqlWildcard = filterMap.getSQLWildcard(mc.parameterName);
                if (sqlWildcard == null) {
                    continue;
                }

                final String value =
                        Constants.PERCENTAGE_STRING +
                                Constants.DOUBLE_QUOTE +
                                mc.parameterName +
                                Constants.DOUBLE_QUOTE +
                                sqlWildcard;

                queryBuilder = queryBuilder.and(
                        ScreenshotDataRecordDynamicSqlSupport.metaData,
                        SqlBuilder.isLike(value));
            }

            return queryBuilder
                    .build()
                    .execute();
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<Long>> getScreenshotTimestamps(
            final String sessionUUID,
            final Long timestamp,
            final PageSortOrder sortOrder) {

        return Result.tryCatch(() -> {
            final List<Long> result = this.screenshotDataMapper
                    .selectScreenshotTimestamps(sessionUUID, timestamp, sortOrder)
                    .build()
                    .execute();

            if(sortOrder.equals(PageSortOrder.DESCENDING)){
                Collections.reverse(result);
            }

           return result;
        });
    }


    @Override
    @Transactional
    public Result<ScreenshotData> createNew(final ScreenshotData data) {
        return save(data);
    }

    @Override
    @Transactional
    public Result<ScreenshotData> save(final ScreenshotData data) {
        return save(data.sessionUUID, data.timestamp, data.imageFormat, data.metaData)
                .map(pk -> this.screenshotDataRecordMapper
                        .selectByPrimaryKey(pk)
                        .orElseThrow(() -> new NoResourceFoundException(
                                EntityType.SCREENSHOT_DATA,
                                String.valueOf(pk))))
                .map(this::toDomainModel);
    }

    @Override
    @Transactional
    public Result<Long> save(
            final String sessionId,
            final Long timestamp,
            final ImageFormat imageFormat,
            final String metadata) {

        return Result.tryCatch(() -> {

            final ScreenshotDataRecord screenshotData = new ScreenshotDataRecord(
                    null,
                    sessionId,
                    timestamp,
                    (imageFormat != null) ? imageFormat.code : null,
                    metadata);

            this.screenshotDataRecordMapper.insert(screenshotData);
            return screenshotData.getId();
        });
    }

    @Override
    @Transactional
    public Result<Collection<EntityKey>> delete(final Set<EntityKey> all) {
        return Result.tryCatch(() -> {

            final List<Long> ids = extractListOfPKs(all);
            if (ids == null || ids.isEmpty()) {
                return Collections.emptyList();
            }

            // get all client access records for later processing
            final List<ScreenshotDataRecord> records = this.screenshotDataRecordMapper
                    .select(c -> c.where(ScreenshotDataRecordDynamicSqlSupport.id, isIn(ids)));

            // then delete the client access
            this.screenshotDataRecordMapper
                    .delete(c -> c.where(ScreenshotDataRecordDynamicSqlSupport.id, isIn(ids)));

            return records.stream()
                    .map(rec -> new EntityKey(rec.getId(), EntityType.SCREENSHOT_DATA))
                    .collect(Collectors.toList());
        });
    }


    @Override
    @Transactional(readOnly = true)
    public Result<Collection<String>> getDistinctMetadataAppForExam(final List<Long> groupIds) {
        return Result.tryCatch(() -> {

            if (groupIds == null || groupIds.isEmpty()) {
                return Collections.emptyList();
            }

            // TODO try without join
            return this.searchApplicationMapper
                            .selectDistinctMetadataAppForExam()
                            .join(
                                    SessionRecordDynamicSqlSupport.sessionRecord
                            )
                            .on(
                                    ScreenshotDataRecordDynamicSqlSupport.sessionUuid,
                                    SqlBuilder.isEqualTo(SessionRecordDynamicSqlSupport.uuid))
                            .where(
                                    SessionRecordDynamicSqlSupport.groupId,
                                    isIn(groupIds)
                            )
                    .build()
                    .execute()
                    .stream()
                    .filter(Objects::nonNull)
                    .toList();
        });
    }


    @Override
    @Transactional(readOnly = true)
    public Result<Collection<String>> getDistinctMetadataWindowForExam(final String metadataApplication, final List<Long> groupIds) {
        return Result.tryCatch(() -> {

            final String metadataAppValue = createMetadataSearchString(
                    API.SCREENSHOT_META_DATA_APPLICATION, 
                    metadataApplication);

            QueryExpressionDSL<MyBatis3SelectModelAdapter<List<String>>>.QueryExpressionWhereBuilder queryBuilder =
                    this.searchApplicationMapper
                            .selectDistinctWindowTitle()
                            .join(
                                    SessionRecordDynamicSqlSupport.sessionRecord
                            )
                            .on(
                                    ScreenshotDataRecordDynamicSqlSupport.sessionUuid,
                                    SqlBuilder.isEqualTo(SessionRecordDynamicSqlSupport.uuid))
                            .where(
                                    ScreenshotDataRecordDynamicSqlSupport.metaData,
                                    SqlBuilder.isLike(metadataAppValue)
                            )
                            .and(
                                    SessionRecordDynamicSqlSupport.groupId,
                                    isIn(groupIds)
                            );

            return queryBuilder
                    .build()
                    .execute();
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Long> countDistinctMetadataWindowForExam(final String metadataApplication, final List<Long> groupIds) {
        return Result.tryCatch(() -> {

            final String metadataAppValue = createMetadataSearchString(API.SCREENSHOT_META_DATA_APPLICATION, metadataApplication);

            return this.screenshotDataRecordMapper
                    .count(c -> c
                            .join(
                                    SessionRecordDynamicSqlSupport.sessionRecord
                            )
                            .on(
                                    ScreenshotDataRecordDynamicSqlSupport.sessionUuid,
                                    SqlBuilder.isEqualTo(SessionRecordDynamicSqlSupport.uuid))
                            .where(
                                    metaData,
                                    SqlBuilder.isLike(metadataAppValue)
                            ).and(
                                    SessionRecordDynamicSqlSupport.groupId,
                                    isIn(groupIds)
                            ));
        });
    }


    @Override
    @Transactional(readOnly = true)
    public Result<List<UserListForApplicationSearch>> getUserListForApplicationSearch(
            final String metadataApplication, 
            final String metadataWindowTitle, 
            final List<Long> groupIds) {
        
        return Result.tryCatch(() -> {

            final String metadataAppValue = createMetadataSearchString(
                    API.SCREENSHOT_META_DATA_APPLICATION, 
                    metadataApplication);
            final String metadataWindowValue = createMetadataSearchString(
                    API.SCREENSHOT_META_DATA_ACTIVE_WINDOW_TITLE, 
                    metadataWindowTitle);

            QueryExpressionDSL<MyBatis3SelectModelAdapter<List<UserListForApplicationSearch>>>.QueryExpressionWhereBuilder queryBuilder =
                    this.searchApplicationMapper
                            .selectUserListForApplicationSearch()
                            .join(
                                    SessionRecordDynamicSqlSupport.sessionRecord
                            )
                            .on(
                                    sessionUuid,
                                    SqlBuilder.isEqualTo(SessionRecordDynamicSqlSupport.uuid))
                            .where(
                                    metaData,
                                    SqlBuilder.isLike(metadataAppValue)
                            ).and(
                                    metaData,
                                    SqlBuilder.isLike(metadataWindowValue)
                            ).and(
                                    SessionRecordDynamicSqlSupport.groupId,
                                    isIn(groupIds)
                            );

            return queryBuilder
                    .build()
                    .execute();
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Result<List<Long>> getTimestampListForApplicationSearch(
            final String sessionUUID,
            final String metadataApplication, 
            final String metadataWindowTitle) {
        
        return Result.tryCatch(() -> {

            final String metadataAppValue = createMetadataSearchString(
                    API.SCREENSHOT_META_DATA_APPLICATION, 
                    metadataApplication);
            final String metadataWindowValue = createMetadataSearchString(
                    API.SCREENSHOT_META_DATA_ACTIVE_WINDOW_TITLE, 
                    metadataWindowTitle);

            QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>>.QueryExpressionWhereBuilder queryBuilder =
                    this.searchApplicationMapper
                            .selectTimestampListForApplicationSearch()
                            .where(
                                    ScreenshotDataRecordDynamicSqlSupport.sessionUuid,
                                    SqlBuilder.isEqualTo(sessionUUID)
                            )
                            .and(
                                    ScreenshotDataRecordDynamicSqlSupport.metaData,
                                    SqlBuilder.isLike(metadataAppValue)
                            )
                            .and(
                                    ScreenshotDataRecordDynamicSqlSupport.metaData,
                                    SqlBuilder.isLike(metadataWindowValue)
                            );

            return queryBuilder
                    .build()
                    .execute();
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Long getNumberOfEntriesForSession(final String sessionUUID) {
        try {

            return screenshotDataRecordMapper
                    .count(c -> c.where(ScreenshotDataRecordDynamicSqlSupport.sessionUuid, SqlBuilder.isEqualTo(sessionUUID)));

        } catch (Exception e) {
            log.error("Failed to getNumberOfEntriesForSession: {}", e.getMessage());
            return null;
        }
    }

    @Override
    public Result<ScreenshotDataRecord> recordByPK(Long pk) {
        return Result.tryCatch(() ->  this.screenshotDataRecordMapper.selectByPrimaryKey(pk).orElse(null));
    }



    private ScreenshotDataRecord getLatestScreenshotDataRec(final String sessionUUID) {
        // the generated selectOne selects the same columns (id, sessionUuid, timestamp, imageFormat, metaData)
        return this.screenshotDataRecordMapper
                .selectOne(c -> c
                        .where(ScreenshotDataRecordDynamicSqlSupport.sessionUuid, SqlBuilder.isEqualTo(sessionUUID))
                        .orderBy(timestamp.descending())
                        .limit(1))
                .orElse(null);
    }

    private ScreenshotData toDomainModel(final ScreenshotDataRecord record) {
        return new ScreenshotData(
                record.getId(),
                record.getSessionUuid(),
                record.getTimestamp(),
                (record.getImageFormat() != null)
                        ? ImageFormat.valueOf(record.getImageFormat())
                        : null,
                record.getMetaData());
    }

    private String createMetadataSearchString(String metadataKey, String metadataValue){
        return  Constants.PERCENTAGE_STRING +
                Constants.DOUBLE_QUOTE +
                metadataKey +
                Constants.DOUBLE_QUOTE +
                Constants.PERCENTAGE_STRING +
                metadataValue +
                Constants.PERCENTAGE_STRING;
    }

}
