/*
 * Copyright (c) 2025 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao.impl;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataLiveCacheRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataLiveCacheRecordMapper;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataRecordMapper;
import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotDataLiveCacheRecord;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.ScreenshotDataLiveCacheDAO;
import ch.ethz.seb.sps.utils.Result;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.dsl.SelectDSLCompleter;
import org.mybatis.dynamic.sql.select.SelectDSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataRecordDynamicSqlSupport.sessionUuid;

@Service
public class ScreenshotDataLiveCacheDAOBatis implements ScreenshotDataLiveCacheDAO {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotDataLiveCacheDAOBatis.class);

    private final ScreenshotDataLiveCacheRecordMapper screenshotDataLiveCacheRecordMapper;
    private final ScreenshotDataRecordMapper screenshotDataRecordMapper;

    public ScreenshotDataLiveCacheDAOBatis(
            final ScreenshotDataLiveCacheRecordMapper screenshotDataLiveCacheRecordMapper,
            final ScreenshotDataRecordMapper screenshotDataRecordMapper) {

        this.screenshotDataLiveCacheRecordMapper = screenshotDataLiveCacheRecordMapper;
        this.screenshotDataRecordMapper = screenshotDataRecordMapper;
    }

    @Override
    @Transactional
    public Result<ScreenshotDataLiveCacheRecord> createCacheEntry(String sessionUUID) {
        return Result
            .tryCatch(() -> {
                Long slotId = createSlot(sessionUUID);
                if (slotId == null) {
                    throw new RuntimeException("Failed to get or create live cache slot for session: " + sessionUUID);
                } else if (slotId == -1L) {
                    throw new NoResourceFoundException(EntityType.SCREENSHOT_DATA, sessionUUID);
                }
                return screenshotDataLiveCacheRecordMapper
                        .selectByPrimaryKey(slotId)
                        .orElse(null);
            })
            .onError(error -> {
                if (!(error instanceof NoResourceFoundException)) {
                    TransactionHandler.rollback(error);
                }
            });
    }

    @Override
    @Transactional
    public Result<String> deleteCacheEntry(String sessionUUID) {
        return Result.tryCatch(() -> {
            screenshotDataLiveCacheRecordMapper
                    .delete(c -> c.where(
                            ScreenshotDataLiveCacheRecordDynamicSqlSupport.sessionUuid,
                            SqlBuilder.isEqualTo(sessionUUID)));
            
            return sessionUUID;
        }).
            onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional
    public Result<List<String>> deleteAll(List<String> sessionUUIDs) {
        return Result.tryCatch(() -> {

            if (sessionUUIDs.isEmpty()) {
               return sessionUUIDs;
            }
            
            screenshotDataLiveCacheRecordMapper
                    .delete(c -> c.where(
                            ScreenshotDataLiveCacheRecordDynamicSqlSupport.sessionUuid,
                            SqlBuilder.isIn(sessionUUIDs)));

            return sessionUUIDs;
        }).
                onError(TransactionHandler::rollback);
    }

    @Override
    @Transactional(readOnly = true)
    public Result<Collection<ScreenshotDataLiveCacheRecord>> getAll() {
        return Result.tryCatch(() -> {
            return screenshotDataLiveCacheRecordMapper
                    .select(SelectDSLCompleter.allRows());
        });
    }

    private synchronized Long createSlot(String sessionUUID) {
        List<ScreenshotDataLiveCacheRecord> existing = screenshotDataLiveCacheRecordMapper
                .select(c -> c.where(
                        ScreenshotDataLiveCacheRecordDynamicSqlSupport.sessionUuid,
                        SqlBuilder.isEqualTo(sessionUUID)));

        if (existing != null && !existing.isEmpty()) {
            // we have already an entry, we can use that
            if (existing.size() > 1) {
                log.warn("Expected one cache entry for session: {} but found: {}", sessionUUID, existing.size());
            }

            final ScreenshotDataLiveCacheRecord rec = existing.getFirst();
            if (rec.getIdLatestSsd() != null) {
                return rec.getId();
            } else {
                // get value, update with value and return PK
                Long lastScreenshotEntryId = getLastScreenshotEntryId(sessionUUID);
                if (lastScreenshotEntryId != null) {
                    screenshotDataLiveCacheRecordMapper.updateByPrimaryKey(new ScreenshotDataLiveCacheRecord(
                            rec.getId(),
                            rec.getSessionUuid(),
                            lastScreenshotEntryId
                    ));
                    return rec.getId();
                } else {
                    return null;
                }
            }
        } else {
            // get value create slot with value and return PK
            Long lastScreenshotEntryId = getLastScreenshotEntryId(sessionUUID);
            if (lastScreenshotEntryId != null) {
                ScreenshotDataLiveCacheRecord rec = new ScreenshotDataLiveCacheRecord(
                        null,
                        sessionUUID,
                        lastScreenshotEntryId
                );

                if (log.isDebugEnabled()) {
                    log.debug("Create DB cache slot for active session: {}", sessionUUID);
                }

                screenshotDataLiveCacheRecordMapper.insert(rec);
                return rec.getId();
            } else {
                // there seems not to exist a first/last image for the session yet
                return -1L;
            }
        }
    }

    private Long getLastScreenshotEntryId(String sessionUUID) {
        try {

            // NOTE: select max(id) instead of all ids of the session. This uses the session_uuid index
            //       and returns only one row (with null when there is no screenshot for the session yet)
            final List<Long> maxId = SelectDSL
                    .select(
                            selectModel -> MyBatis3SelectModelAdapter.of(selectModel, screenshotDataRecordMapper::selectIds),
                            SqlBuilder.max(ScreenshotDataRecordDynamicSqlSupport.id).as("id"))
                    .from(ScreenshotDataRecordDynamicSqlSupport.screenshotDataRecord)
                    .where(sessionUuid, SqlBuilder.isEqualTo(sessionUUID))
                    .build()
                    .execute();

            if (maxId != null && !maxId.isEmpty() && maxId.getFirst() != null) {
                return maxId.getFirst();
            }

            if (log.isDebugEnabled()) {
                log.debug("No screenshot entry found for session: {}", sessionUUID);
            }
            return null;
        } catch (Exception e) {
            log.error("Failed to get last screenshot entry for session: {} error: {}", sessionUUID, e.getMessage());
            return null;
        }
    }
}
