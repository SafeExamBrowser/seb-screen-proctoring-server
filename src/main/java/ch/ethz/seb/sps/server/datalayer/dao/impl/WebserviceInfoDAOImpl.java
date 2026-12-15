/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao.impl;

import java.util.List;

import org.mybatis.dynamic.sql.SqlBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ch.ethz.seb.sps.server.datalayer.batis.mapper.WebserviceInfoRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.WebserviceInfoRecordMapper;
import ch.ethz.seb.sps.server.datalayer.batis.model.WebserviceInfoRecord;
import ch.ethz.seb.sps.server.datalayer.dao.WebserviceInfoDAO;
import ch.ethz.seb.sps.utils.Utils;

@Lazy
@Component
public class WebserviceInfoDAOImpl implements WebserviceInfoDAO {

    private static final Logger log = LoggerFactory.getLogger(WebserviceInfoDAOImpl.class);

    private final WebserviceInfoRecordMapper webserviceInfoRecordMapper;
    private final long masterDelay;
    private final boolean forceMaster;

    public WebserviceInfoDAOImpl(
            final WebserviceInfoRecordMapper webserviceInfoRecordMapper,
            @Value("${sps.webservice.distributed.forceMaster:false}") final boolean forceMaster,
            @Value("${sps.webservice.distributed.masterdelay:30000}") final long masterDelay) {

        this.webserviceInfoRecordMapper = webserviceInfoRecordMapper;
        this.masterDelay = masterDelay;
        this.forceMaster = forceMaster;
    }

    @Override
    @Transactional
    public boolean isInitialized() {
        try {
            this.webserviceInfoRecordMapper
                    .select(c -> c);
            return true;
        } catch (final Exception e) {
            return false;
        }
    }

    @Transactional
    @Override
    public boolean register(final String uuid, final String address) {
        try {
            final long now = Utils.getMillisecondsNow();
            this.webserviceInfoRecordMapper.insert(new WebserviceInfoRecord(
                    null,
                    uuid,
                    address,
                    0,
                    now,
                    now,
                    null));

            return true;
        } catch (final Exception e) {
            log.error("Failed to register webservice: uuid: {}, address: {}", uuid, address, e);
            return false;
        }
    }

    @Transactional
    @Override
    public boolean isMaster(final String uuid) {
        try {
            final List<WebserviceInfoRecord> masters = this.webserviceInfoRecordMapper
                    .select(c -> c.where(WebserviceInfoRecordDynamicSqlSupport.master, SqlBuilder.isNotEqualTo(0)));

            if (masters != null && !masters.isEmpty()) {
                if (masters.size() > 1) {

                    log.error("There are more then one master registered: {}", masters);
                    log.info("Reset masters and set this webservice as new master");

                    // resets all other masters within the same step
                    return this.setMasterTo(uuid);
                }

                final WebserviceInfoRecord masterRec = masters.get(0);
                if (masterRec.getUuid().equals(uuid)) {
                    // This webservice is the master. Update time-stamp to remain being master
                    final long now = Utils.getMillisecondsNow();
                    this.webserviceInfoRecordMapper.updateByPrimaryKeySelective(
                            new WebserviceInfoRecord(masterRec.getId(), null, null, null, null, now, null));

                    if (log.isDebugEnabled()) {
                        log.trace("Update master webservice {} time: {}", uuid, now);
                    }

                    return true;
                } else {
                    // Another webservice is master. Check if still alive...
                    // Force this service to become master if the other master is not alive anymore
                    // Or if this service is forced to be the master service
                    final long now = Utils.getMillisecondsNow();
                    final long lastUpdateSince = now - masterRec.getLastUpdateTime();
                    if (lastUpdateSince > this.masterDelay || this.forceMaster) {
                        return forceMaster(uuid, masterRec.getUuid(), masterRec.getId());
                    }
                }
            } else {
                // We have no master yet so set this as master service
                return setMasterTo(uuid);
            }

            return false;
        } catch (final Exception e) {
            log.error("Failed to check and set master webservice: ", e);
            TransactionHandler.rollback();
            return false;
        }
    }

    private boolean forceMaster(final String uuid, final String otherUUID, final Long otherId) {

        log.info("Change webservice master from uuid: {} (id: {}) to uuid: {}", otherUUID, otherId, uuid);

        // resets the other master within the same step
        return setMasterTo(uuid);
    }

    /** Sets the webservice with the given uuid as the only master.
     * <p>
     * This is done in one step: First it is checked that the webservice is registered. Only then all other masters
     * are reset and the given webservice is set as master. So there is always a master as long as a registered
     * webservice asks for it.
     *
     * @param uuid the uuid of the webservice that shall become master
     * @return true if the webservice has become master */
    private boolean setMasterTo(final String uuid) {

        final long now = Utils.getMillisecondsNow();

        // check if this is registered
        final List<WebserviceInfoRecord> entries = this.webserviceInfoRecordMapper
                .select(c -> c.where(WebserviceInfoRecordDynamicSqlSupport.uuid, SqlBuilder.isEqualTo(uuid)));

        if (entries == null || entries.isEmpty()) {
            log.warn("The webservice with uuid: {} is not registered and cannot become a master", uuid);
            return false;
        }

        // reset all other masters
        this.webserviceInfoRecordMapper.update(c -> c
                .set(WebserviceInfoRecordDynamicSqlSupport.master).equalTo(0)
                .where(WebserviceInfoRecordDynamicSqlSupport.uuid, SqlBuilder.isNotEqualTo(uuid))
                .and(WebserviceInfoRecordDynamicSqlSupport.master, SqlBuilder.isNotEqualTo(0)));

        final WebserviceInfoRecord masterUpdate = new WebserviceInfoRecord(null, null, null, 1, null, now, null);
        final int execute = this.webserviceInfoRecordMapper.update(c -> WebserviceInfoRecordMapper
                .updateSelectiveColumns(masterUpdate, c)
                .where(WebserviceInfoRecordDynamicSqlSupport.uuid, SqlBuilder.isEqualTo(uuid)));
        if (execute <= 0) {
            log.error("Failed to update webservice with uuid: {} to become master", uuid);
            return false;
        }

        log.info("Set webservice {} as master", uuid);

        return true;
    }

    @Transactional
    @Override
    public boolean unregister(final String uuid) {
        try {
            this.webserviceInfoRecordMapper
                    .delete(c -> c.where(WebserviceInfoRecordDynamicSqlSupport.uuid, SqlBuilder.isEqualTo(uuid)));
            return true;
        } catch (final Exception e) {
            log.warn("Failed to unregister webservice: uuid: {}, cause: ", uuid, e);
            return false;
        }
    }

}
