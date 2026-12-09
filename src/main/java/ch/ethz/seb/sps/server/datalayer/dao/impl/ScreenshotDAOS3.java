/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao.impl;

import ch.ethz.seb.sps.server.ServiceInit;
import ch.ethz.seb.sps.server.ServiceInitEvent;
import ch.ethz.seb.sps.server.datalayer.dao.ScreenshotDAO;
import ch.ethz.seb.sps.server.servicelayer.SessionCipherService;
import ch.ethz.seb.sps.utils.Result;
import io.minio.messages.DeleteRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
@ConditionalOnExpression("'${sps.data.store.adapter}'.equals('S3_RDBMS')")
public class ScreenshotDAOS3 implements ScreenshotDAO {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotDAOS3.class);

    private final S3DAO s3DAO;
    private SessionCipherService sessionCipherService = null;

    public ScreenshotDAOS3(final S3DAO s3DAO) {
        this.s3DAO = s3DAO;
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

        ServiceInit.INIT_LOGGER.info("----> Screenshot S3_RDBMS Store: initialized");
    }

    @Override
    public Result<InputStream> getImage(
            final Long pk,
            final String sessionUUID) {

        return this.s3DAO
                .getItem(sessionUUID, pk)
                .map(in -> sessionCipherService.getDecryptionStream(in, sessionUUID));
    }

    @Override
    public Set<Long> deleteAllForSession(
            final String sessionUUID,
            final Set<Long> screenShotPKs,
            final boolean wipe) {


        if (wipe) {

            final Set<Long> errors = new HashSet<>();
            screenShotPKs.forEach(pk -> {
                final Result<Long> longResult = this.s3DAO.secureDeleteItem(sessionUUID, pk);
                if (longResult.hasError()) {
                    final Exception error = longResult.getError();
                    log.warn(
                            "Failed to wipe and delete screenshot for: {} pk: {} cause: {}",
                            sessionUUID,
                            pk,
                            error != null ? error.getMessage() : "unknown");
                    errors.add(pk);
                }
            });

            return errors;

        } else {
            final List<DeleteRequest.Object> deleteObjects = new LinkedList<>();
            final Map<String, Long> objectsMap = new HashMap<>();

            for (final Long screenShotPK : screenShotPKs) {
                final String screenshotId = S3DAO.getScreenshotId(sessionUUID, screenShotPK);
                deleteObjects.add(new DeleteRequest.Object(screenshotId));
                objectsMap.put(screenshotId, screenShotPK);
            }

            return this.s3DAO.deleteItemBatch(deleteObjects, objectsMap);
        }
    }

}