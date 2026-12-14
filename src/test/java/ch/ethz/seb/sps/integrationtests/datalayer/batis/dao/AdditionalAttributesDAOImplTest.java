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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.EntityType;
import ch.ethz.seb.sps.server.datalayer.batis.model.AdditionalAttributeRecord;
import ch.ethz.seb.sps.server.datalayer.dao.AdditionalAttributesDAO;
import ch.ethz.seb.sps.server.datalayer.dao.NoResourceFoundException;
import ch.ethz.seb.sps.server.datalayer.dao.impl.AdditionalAttributesDAOImpl;
import ch.ethz.seb.sps.utils.Result;

/** Integration tests for {@link AdditionalAttributesDAOImpl}.
 * <p>
 * Before each test the schema is recreated and the additional attribute test data is applied:
 * <pre>
 *  id | entity_type | entity_id | name  | value
 *   1 | EXAM        | 1         | attr1 | value1
 *   2 | EXAM        | 1         | attr2 | value2
 *   3 | EXAM        | 2         | attr1 | value3
 *   4 | SEB_GROUP   | 1         | attr1 | value4
 * </pre> */
@Sql(scripts = {
        "classpath:schema-test.sql",
        "classpath:proctoring-test-data.sql",
        "classpath:additional-attribute-test-data.sql" })
public class AdditionalAttributesDAOImplTest extends DAOIntegrationTests {

    private static final String TRUNCATED_LONG_VALUE = StringUtils.repeat('x', 3997) + "...";

    @Autowired
    private AdditionalAttributesDAO additionalAttributesDAO;

    // ---- read functions ---------------------------------------------------------------------

    @Test
    public void testGetAdditionalAttributes() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 1L);
        assertNoError(result);

        final Map<String, String> attributes = toMap(result.get());
        assertEquals(2, attributes.size());
        assertEquals("value1", attributes.get("attr1"));
        assertEquals("value2", attributes.get("attr2"));
        for (final AdditionalAttributeRecord rec : result.get()) {
            assertEquals(EntityType.EXAM.name(), rec.getEntityType());
            assertEquals(Long.valueOf(1L), rec.getEntityId());
        }
    }

    @Test
    public void testGetAdditionalAttributesDistinguishesEntityType() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(EntityType.SEB_GROUP, 1L);
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(4L)), ids(result.get()));
    }

    @Test
    public void testGetAdditionalAttributesNone() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(EntityType.EXAM, 9999L);
        assertNoError(result);
        assertTrue(result.get().isEmpty());
    }

    @Test
    public void testGetAdditionalAttributesByEntityKey() {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(new EntityKey(2L, EntityType.EXAM));
        assertNoError(result);
        assertEquals(new HashSet<>(Arrays.asList(3L)), ids(result.get()));
    }

    @Test
    public void testGetAdditionalAttribute() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "attr2");
        assertNoError(result);

        final AdditionalAttributeRecord rec = result.get();
        assertEquals(Long.valueOf(2L), rec.getId());
        assertEquals(EntityType.EXAM.name(), rec.getEntityType());
        assertEquals(Long.valueOf(1L), rec.getEntityId());
        assertEquals("attr2", rec.getName());
        assertEquals("value2", rec.getValue());
    }

    @Test
    public void testGetAdditionalAttributeNotFound() {
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "unknown"));
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 9999L, "attr1"));
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.SEB_GROUP, 1L, "attr2"));
    }

    // ---- save functions ---------------------------------------------------------------------

    @Test
    public void testSaveAdditionalAttributeNew() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 2L, "attr2", "newValue");
        assertNoError(result);

        final AdditionalAttributeRecord rec = result.get();
        assertNotNull(rec.getId());
        assertTrue(rec.getId() > 4L);
        assertEquals(EntityType.EXAM.name(), rec.getEntityType());
        assertEquals(Long.valueOf(2L), rec.getEntityId());
        assertEquals("attr2", rec.getName());
        assertEquals("newValue", rec.getValue());

        assertEquals("newValue", valueOf(EntityType.EXAM, 2L, "attr2"));
        assertEquals(2, attributesOf(EntityType.EXAM, 2L).size());
    }

    @Test
    public void testSaveAdditionalAttributeUpdatesExisting() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 1L, "attr1", "updated");
        assertNoError(result);

        final AdditionalAttributeRecord rec = result.get();
        assertEquals(Long.valueOf(1L), rec.getId());
        assertEquals("updated", rec.getValue());

        // no new record, other records untouched
        final Map<String, String> attributes = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(2, attributes.size());
        assertEquals("updated", attributes.get("attr1"));
        assertEquals("value2", attributes.get("attr2"));
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.SEB_GROUP, 1L, "attr1"));
    }

    @Test
    public void testSaveAdditionalAttributeNullValue() {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 1L, "attr1", null);
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof IllegalArgumentException);

        // existing value is untouched
        assertEquals("value1", valueOf(EntityType.EXAM, 1L, "attr1"));
    }

    @Test
    public void testSaveAdditionalAttributeMaxColumnLength() {
        final String value = StringUtils.repeat('x', 4000);
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.saveAdditionalAttribute(EntityType.EXAM, 1L, "long", value);
        assertNoError(result);
        assertEquals(value, result.get().getValue());
    }

    @Test
    public void testSaveAdditionalAttributeTruncatesLongValue() {
        final Result<AdditionalAttributeRecord> result = this.additionalAttributesDAO
                .saveAdditionalAttribute(EntityType.EXAM, 1L, "long", StringUtils.repeat('x', 5000));
        assertNoError(result);
        // value column is VARCHAR(4000): truncated to 3997 chars plus "..."
        assertEquals(TRUNCATED_LONG_VALUE, result.get().getValue());
        assertEquals(TRUNCATED_LONG_VALUE, valueOf(EntityType.EXAM, 1L, "long"));
    }

    @Test
    public void testSaveAdditionalAttributes() {
        final Map<String, String> attributes = new LinkedHashMap<>();
        attributes.put("attr1", "updated");
        attributes.put("attr3", "value5");

        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.saveAdditionalAttributes(EntityType.EXAM, 1L, attributes);
        assertNoError(result);
        assertEquals(attributes, toMap(result.get()));

        final Map<String, String> stored = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(3, stored.size());
        assertEquals("updated", stored.get("attr1"));
        assertEquals("value2", stored.get("attr2"));
        assertEquals("value5", stored.get("attr3"));
    }

    @Test
    public void testSaveAdditionalAttributesSkipsNullValues() {
        final Map<String, String> attributes = new HashMap<>();
        attributes.put("attr1", null);
        attributes.put("attr3", "value5");

        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.saveAdditionalAttributes(EntityType.EXAM, 1L, attributes);
        assertNoError(result);
        // failing attribute is skipped, the others are saved
        assertEquals(1, result.get().size());

        final Map<String, String> stored = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(3, stored.size());
        assertEquals("value1", stored.get("attr1"));
        assertEquals("value5", stored.get("attr3"));
    }

    @Test
    public void testSaveAdditionalAttributesDeleteNullValues() {
        final Map<String, String> attributes = new HashMap<>();
        attributes.put("attr1", null);
        attributes.put("attr2", "updated");

        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.saveAdditionalAttributes(EntityType.EXAM, 1L, attributes, true);
        assertNoError(result);
        assertEquals(1, result.get().size());

        final Map<String, String> stored = toMap(attributesOf(EntityType.EXAM, 1L));
        assertEquals(1, stored.size());
        assertEquals("updated", stored.get("attr2"));
        // same attribute name of other entities is untouched
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.SEB_GROUP, 1L, "attr1"));
    }

    // ---- init function ----------------------------------------------------------------------

    @Test
    public void testInitAdditionalAttributeNew() {
        assertTrue(this.additionalAttributesDAO.initAdditionalAttribute(EntityType.EXAM, 2L, "attr2", "init"));
        assertEquals("init", valueOf(EntityType.EXAM, 2L, "attr2"));
    }

    @Test
    public void testInitAdditionalAttributeTruncatesLongValue() {
        assertTrue(this.additionalAttributesDAO
                .initAdditionalAttribute(EntityType.EXAM, 2L, "long", StringUtils.repeat('x', 5000)));
        assertEquals(TRUNCATED_LONG_VALUE, valueOf(EntityType.EXAM, 2L, "long"));
    }

    @Test
    public void testInitAdditionalAttributeExisting() {
        assertFalse(this.additionalAttributesDAO.initAdditionalAttribute(EntityType.EXAM, 1L, "attr1", "init"));
        // existing value is not overwritten and no duplicate is created
        assertEquals("value1", valueOf(EntityType.EXAM, 1L, "attr1"));
        assertEquals(2, attributesOf(EntityType.EXAM, 1L).size());
    }

    // ---- delete functions -------------------------------------------------------------------

    @Test
    public void testDeleteById() {
        this.additionalAttributesDAO.delete(2L);

        assertEquals(new HashSet<>(Arrays.asList(1L)), ids(attributesOf(EntityType.EXAM, 1L)));
        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "attr2"));
    }

    @Test
    public void testDeleteByIdUnknown() {
        this.additionalAttributesDAO.delete(9999L);
        assertEquals(2, attributesOf(EntityType.EXAM, 1L).size());
    }

    @Test
    public void testDeleteByName() {
        this.additionalAttributesDAO.delete(EntityType.EXAM, 1L, "attr1");

        assertNotFound(this.additionalAttributesDAO.getAdditionalAttribute(EntityType.EXAM, 1L, "attr1"));
        assertEquals("value2", valueOf(EntityType.EXAM, 1L, "attr2"));
        // same attribute name of other entities is untouched
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.SEB_GROUP, 1L, "attr1"));
    }

    @Test
    public void testDeleteAll() {
        this.additionalAttributesDAO.deleteAll(EntityType.EXAM, 1L);

        assertTrue(attributesOf(EntityType.EXAM, 1L).isEmpty());
        // other entities are untouched
        assertEquals("value3", valueOf(EntityType.EXAM, 2L, "attr1"));
        assertEquals("value4", valueOf(EntityType.SEB_GROUP, 1L, "attr1"));
    }

    // ---- helper -----------------------------------------------------------------------------

    private Collection<AdditionalAttributeRecord> attributesOf(final EntityType type, final Long entityId) {
        final Result<Collection<AdditionalAttributeRecord>> result =
                this.additionalAttributesDAO.getAdditionalAttributes(type, entityId);
        assertNoError(result);
        return result.get();
    }

    private String valueOf(final EntityType type, final Long entityId, final String name) {
        final Result<AdditionalAttributeRecord> result =
                this.additionalAttributesDAO.getAdditionalAttribute(type, entityId, name);
        assertNoError(result);
        return result.get().getValue();
    }

    private static Map<String, String> toMap(final Collection<AdditionalAttributeRecord> records) {
        return records.stream().collect(Collectors.toMap(
                AdditionalAttributeRecord::getName,
                AdditionalAttributeRecord::getValue));
    }

    private static Set<Long> ids(final Collection<AdditionalAttributeRecord> records) {
        return records.stream().map(AdditionalAttributeRecord::getId).collect(Collectors.toSet());
    }

    private static void assertNotFound(final Result<?> result) {
        assertTrue(result.hasError());
        assertTrue(result.getError() instanceof NoResourceFoundException);
    }

    private static void assertNoError(final Result<?> result) {
        if (result.hasError()) {
            throw new AssertionError("Unexpected error result: " + result.getError(), result.getError());
        }
    }
}
