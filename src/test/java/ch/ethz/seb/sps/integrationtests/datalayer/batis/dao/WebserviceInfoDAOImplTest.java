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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.Test;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.server.datalayer.batis.mapper.WebserviceInfoRecordDynamicSqlSupport;
import ch.ethz.seb.sps.server.datalayer.batis.mapper.WebserviceInfoRecordMapper;
import ch.ethz.seb.sps.server.datalayer.batis.model.WebserviceInfoRecord;
import ch.ethz.seb.sps.server.datalayer.dao.WebserviceInfoDAO;
import ch.ethz.seb.sps.server.datalayer.dao.impl.WebserviceInfoDAOImpl;

/** Integration tests for {@link WebserviceInfoDAOImpl}.
 * <p>
 * Before each test the schema is recreated, so the webservice_server_info table is empty.
 * <p>
 * NOTE: The running test server checks its own master state every 15 seconds (ServiceUpdateTask) with its own uuid.
 * Since the table is recreated, the test server is not registered and can only change the table data if there is
 * an outdated master (older than 30 seconds) or more than one master. To not interfere with it, the test data is
 * created within each test and outdated masters are tested with own DAO instances with a short master delay. */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql" })
public class WebserviceInfoDAOImplTest extends DAOIntegrationTests {

    @Autowired
    private WebserviceInfoDAO webserviceInfoDAO;
    @Autowired
    private WebserviceInfoRecordMapper webserviceInfoRecordMapper;

    @Test
    public void testIsInitialized() {
        assertTrue(this.webserviceInfoDAO.isInitialized());
    }

    // ---- register / unregister --------------------------------------------------------------

    @Test
    public void testRegister() {
        final long before = System.currentTimeMillis();

        assertTrue(this.webserviceInfoDAO.register("service-1", "10.0.0.1"));

        final WebserviceInfoRecord rec = record("service-1");
        assertNotNull(rec.getId());
        assertEquals("10.0.0.1", rec.getServerAddress());
        // a new service is not master
        assertEquals(Integer.valueOf(0), rec.getMaster());
        assertTrue(rec.getCreationTime() >= before);
        assertEquals(rec.getCreationTime(), rec.getLastUpdateTime());
        assertNull(rec.getTerminationTime());
    }

    @Test
    public void testRegisterInvalid() {
        // uuid and address are mandatory
        assertFalse(this.webserviceInfoDAO.register(null, "10.0.0.1"));
        assertFalse(this.webserviceInfoDAO.register("service-1", null));
        assertTrue(all().isEmpty());
    }

    @Test
    public void testUnregister() {
        register("service-1", "service-2");

        assertTrue(this.webserviceInfoDAO.unregister("service-1"));
        assertEquals(Set.of("service-2"), all().keySet());

        // unknown service
        assertTrue(this.webserviceInfoDAO.unregister("unknown"));
        assertEquals(Set.of("service-2"), all().keySet());
    }

    // ---- master election --------------------------------------------------------------------

    @Test
    public void testIsMasterFirstService() {
        register("service-1", "service-2");

        // no master yet: the first service asking becomes master
        assertTrue(this.webserviceInfoDAO.isMaster("service-1"));
        assertEquals(Set.of("service-1"), masters());

        // the other service does not become master while the master is alive
        assertFalse(this.webserviceInfoDAO.isMaster("service-2"));
        assertEquals(Set.of("service-1"), masters());
    }

    @Test
    public void testIsMasterUnregisteredService() {
        register("service-1");

        // a not registered service cannot become master
        assertFalse(this.webserviceInfoDAO.isMaster("unknown"));
        assertTrue(masters().isEmpty());
    }

    @Test
    public void testIsMasterUpdatesMasterTime() {
        register("service-1");
        setMaster("service-1", System.currentTimeMillis() - 10000);
        final long before = System.currentTimeMillis();

        // the master stays master and updates its time to remain master
        assertTrue(this.webserviceInfoDAO.isMaster("service-1"));
        assertEquals(Set.of("service-1"), masters());
        assertTrue(record("service-1").getLastUpdateTime() >= before);
    }

    @Test
    public void testIsMasterTakeOverOutdatedMaster() {
        register("service-1", "service-2");
        setMaster("service-1", System.currentTimeMillis() - 1000);

        // with the default master delay of 30 seconds, the master is still alive
        assertFalse(this.webserviceInfoDAO.isMaster("service-2"));
        assertEquals(Set.of("service-1"), masters());

        // with a master delay of 500 milliseconds the master is outdated and the other service takes over
        final WebserviceInfoDAO shortDelayDAO = new WebserviceInfoDAOImpl(this.webserviceInfoRecordMapper, false, 500);
        assertTrue(shortDelayDAO.isMaster("service-2"));
        assertEquals(Set.of("service-2"), masters());
    }

    @Test
    public void testIsMasterForceMaster() {
        register("service-1", "service-2");
        setMaster("service-1", System.currentTimeMillis());

        // a service with forceMaster takes over an alive master
        final WebserviceInfoDAO forceMasterDAO = new WebserviceInfoDAOImpl(this.webserviceInfoRecordMapper, true, 30000);
        assertTrue(forceMasterDAO.isMaster("service-2"));
        assertEquals(Set.of("service-2"), masters());
    }

    @Test
    public void testIsMasterMoreThanOneMaster() {
        register("service-1", "service-2", "service-3");
        final long now = System.currentTimeMillis();
        setMaster("service-1", now);
        setMaster("service-2", now);

        // all masters are reset and the asking service becomes the only master
        assertTrue(this.webserviceInfoDAO.isMaster("service-3"));
        assertEquals(Set.of("service-3"), masters());
    }

    @Test
    public void testIsMasterOutdatedMasterAndUnregisteredService() {
        register("service-1");
        setMaster("service-1", System.currentTimeMillis() - 1000);

        // a not registered service cannot take over an outdated master and the master shall remain
        final WebserviceInfoDAO shortDelayDAO = new WebserviceInfoDAOImpl(this.webserviceInfoRecordMapper, false, 500);
        assertFalse(shortDelayDAO.isMaster("unknown"));
        assertEquals(Set.of("service-1"), masters());
    }

    @Test
    public void testIsMasterMoreThanOneMasterAndUnregisteredService() {
        register("service-1", "service-2");
        final long now = System.currentTimeMillis();
        setMaster("service-1", now);
        setMaster("service-2", now);

        // a not registered service cannot become master and the masters are not reset
        assertFalse(this.webserviceInfoDAO.isMaster("unknown"));
        assertEquals(Set.of("service-1", "service-2"), masters());
    }

    // ---- helper -----------------------------------------------------------------------------

    private void register(final String... uuids) {
        Arrays.stream(uuids).forEach(uuid -> assertTrue(this.webserviceInfoDAO.register(uuid, "127.0.0.1")));
    }

    /** Sets the given service as master with the given last update time */
    private void setMaster(final String uuid, final long lastUpdateTime) {
        this.webserviceInfoRecordMapper.update(c -> c
                .set(WebserviceInfoRecordDynamicSqlSupport.master).equalTo(1)
                .set(WebserviceInfoRecordDynamicSqlSupport.lastUpdateTime).equalTo(lastUpdateTime)
                .where(WebserviceInfoRecordDynamicSqlSupport.uuid, SqlBuilder.isEqualTo(uuid)));
    }

    private WebserviceInfoRecord record(final String uuid) {
        final WebserviceInfoRecord rec = all().get(uuid);
        assertNotNull("No webservice registered with uuid: " + uuid, rec);
        return rec;
    }

    private Set<String> masters() {
        return all().values().stream()
                .filter(rec -> rec.getMaster() != null && rec.getMaster() != 0)
                .map(WebserviceInfoRecord::getUuid)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private Map<String, WebserviceInfoRecord> all() {
        final List<WebserviceInfoRecord> all = this.webserviceInfoRecordMapper.select(c -> c);
        return all.stream().collect(Collectors.toMap(WebserviceInfoRecord::getUuid, Function.identity()));
    }
}
