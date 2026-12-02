/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao.impl;

import ch.ethz.seb.sps.server.datalayer.dao.ScreenshotDAO;
import ch.ethz.seb.sps.server.servicelayer.SessionCipherService;
import ch.ethz.seb.sps.utils.Constants;
import ch.ethz.seb.sps.utils.Result;
import com.google.common.collect.Lists;
import io.minio.messages.DeleteRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

@Service
@ConditionalOnExpression("'${sps.data.store.adapter}'.equals('S3_RDBMS')")
public class ScreenshotDAOS3 implements ScreenshotDAO {

    private final S3DAO s3DAO;
    private final SessionCipherService sessionCipherService;

    public ScreenshotDAOS3(
            final S3DAO s3DAO,
            final SessionCipherService sessionCipherService) {

        this.s3DAO = s3DAO;
        this.sessionCipherService = sessionCipherService;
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

        return this.s3DAO.deleteItemBatch(createItemListForDeletion(sessionUUID, screenShotPKs));
    }

    private List<DeleteRequest.Object> createItemListForDeletion(
            final String sessionId,
            final Set<Long> screenShotPKs) {

        List<DeleteRequest.Object> objects = new LinkedList<>();

        for (Long screenShotPK : screenShotPKs) {
            objects.add(new DeleteRequest.Object(sessionId + Constants.UNDERLINE + screenShotPK));
        }

        return objects;
    }
}