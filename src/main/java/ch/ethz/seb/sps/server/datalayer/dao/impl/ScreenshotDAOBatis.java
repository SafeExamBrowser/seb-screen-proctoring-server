/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.servicelayer.SessionCipherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sps.server.ServiceInit;
import ch.ethz.seb.sps.server.ServiceInitEvent;
import ch.ethz.seb.sps.server.datalayer.batis.custommappers.ScreenshotMapper;
import ch.ethz.seb.sps.server.datalayer.batis.custommappers.ScreenshotMapper.BlobContent;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotRecordMapper;
import ch.ethz.seb.sps.server.datalayer.dao.ScreenshotDAO;
import ch.ethz.seb.sps.utils.Result;

import static org.mybatis.dynamic.sql.SqlBuilder.isIn;

@Service
@ConditionalOnExpression("'${sps.data.store.adapter}'.equals('FULL_RDBMS')")
public class ScreenshotDAOBatis implements ScreenshotDAO {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotDAOBatis.class);

    private final ScreenshotMapper screenshotMapper;
    private final ScreenshotRecordMapper screenshotRecordMapper;
    private SessionCipherService sessionCipherService = null;

    private final byte[] NULL_BYTE_ARRAY;

    public ScreenshotDAOBatis(
            final ScreenshotMapper screenshotMapper,
            final ScreenshotRecordMapper screenshotRecordMapper) {

        this.screenshotMapper = screenshotMapper;
        this.screenshotRecordMapper = screenshotRecordMapper;

        NULL_BYTE_ARRAY = new byte[10000];
        Arrays.fill(NULL_BYTE_ARRAY, (byte) 0);
    }

    @EventListener(ServiceInitEvent.class)
    public void init(final ServiceInitEvent event) {
        final ApplicationContext applicationContext = event.serviceInit.getApplicationContext();
        try {
            sessionCipherService = applicationContext.getBean(SessionCipherService.class);
        } catch (Exception e) {
            log.error("Failed to initialize SessionCipherService: cause: ", e);
            throw new RuntimeException("Failed to initialize SessionCipherService");
        }

        ServiceInit.INIT_LOGGER.info("----> Screenshot FULL_RDBMS Store: initialized");
    }

    @Override
    @Transactional(readOnly = true)
    public Result<InputStream> getImage(
            final Long pk,
            final String sessionUUID) {
        
        return Result.tryCatch(() -> {
            BlobContent blobContent = this.screenshotMapper.selectScreenshotByPK(pk);
            if (blobContent == null) {
                log.warn("No screenshot with id: {} found on session {}", pk, sessionUUID);
                return InputStream.nullInputStream();
            }
            return sessionCipherService.getDecryptionStream(blobContent.getImage(), sessionUUID);
        });
    }

    @Override
    @Transactional
    public Result<List<Long>> deleteAllForSession(
            final String sessionUUID,
            final List<Long> screenShotPKs,
            final boolean wipe) {

        return Result.tryCatch(() -> {

            if (screenShotPKs == null || screenShotPKs.isEmpty()) {
                return screenShotPKs;
            }

            if (wipe) {

                // one by one --> overwrite and then delete
                final List<Long> deleted = screenShotPKs
                        .stream()
                        .map(pk -> {

                            try {
                                ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(NULL_BYTE_ARRAY);
                                final BlobContent blobContent = new BlobContent(pk, byteArrayInputStream);
                                this.screenshotMapper.update(blobContent);
                            } catch (Exception e) {
                                log.warn("Failed to overwrite Image for session: {} cause: {}", sessionUUID, e.getMessage());
                            }

                            int i = this.screenshotRecordMapper.deleteByPrimaryKey(pk);
                            if (i <= 0) {
                                return null;
                            }

                            return pk;

                        })
                        .filter(Objects::nonNull)
                        .toList();

                if (deleted.size() < screenShotPKs.size() - 10) {
                    throw new RuntimeException("Batch screenshot deletion reports more then 10 errors. Skip entire session deletion");
                }

                return deleted;

            } else {

                // assume they are encrypted anyway so just delete it
                Integer execute = this.screenshotRecordMapper
                        .deleteByExample()
                        .where(ScreenshotRecordDynamicSqlSupport.id, isIn(new ArrayList<>(screenShotPKs)))
                        .build()
                        .execute();

                if (execute == null || execute < screenShotPKs.size() - 10) {
                    throw new RuntimeException("Batch screenshot deletion reports more then 10 errors. Skip entire session deletion");
                }

                return screenShotPKs;
            }
        });
    }

}