package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.AuditLogRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.AuditLogRecord;
import jakarta.annotation.Generated;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.InsertProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.SelectProvider;
import org.apache.ibatis.type.JdbcType;
import org.mybatis.dynamic.sql.BasicColumn;
import org.mybatis.dynamic.sql.dsl.CountDSLCompleter;
import org.mybatis.dynamic.sql.dsl.DeleteDSLCompleter;
import org.mybatis.dynamic.sql.dsl.SelectDSLCompleter;
import org.mybatis.dynamic.sql.dsl.UpdateDSL;
import org.mybatis.dynamic.sql.dsl.UpdateDSLCompleter;
import org.mybatis.dynamic.sql.insert.render.InsertStatementProvider;
import org.mybatis.dynamic.sql.select.SelectDSL;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;
import org.mybatis.dynamic.sql.util.SqlProviderAdapter;
import org.mybatis.dynamic.sql.util.mybatis3.CommonCountMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonDeleteMapper;
import org.mybatis.dynamic.sql.util.mybatis3.CommonUpdateMapper;
import org.mybatis.dynamic.sql.util.mybatis3.MyBatis3Utils;

@Mapper
public interface AuditLogRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    BasicColumn[] selectList = BasicColumn.columnList(id, userUuid, timestamp, activityType, entityType, entityId, message);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<AuditLogRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<AuditLogRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="AuditLogRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="user_uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="timestamp", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="activity_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="entity_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="entity_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="message", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<AuditLogRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("AuditLogRecordResult")
    Optional<AuditLogRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, auditLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, auditLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    default int insert(AuditLogRecord row) {
        return MyBatis3Utils.insert(this::insert, row, auditLogRecord, c ->
            c.withMappedColumn(userUuid)
            .withMappedColumn(timestamp)
            .withMappedColumn(activityType)
            .withMappedColumn(entityType)
            .withMappedColumn(entityId)
            .withMappedColumn(message)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    default int insertMultiple(Collection<AuditLogRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, auditLogRecord, c ->
            c.withMappedColumn(userUuid)
            .withMappedColumn(timestamp)
            .withMappedColumn(activityType)
            .withMappedColumn(entityType)
            .withMappedColumn(entityId)
            .withMappedColumn(message)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    default int insertSelective(AuditLogRecord row) {
        return MyBatis3Utils.insert(this::insert, row, auditLogRecord, c ->
            c.withMappedColumnWhenPresent(userUuid, row::getUserUuid)
            .withMappedColumnWhenPresent(timestamp, row::getTimestamp)
            .withMappedColumnWhenPresent(activityType, row::getActivityType)
            .withMappedColumnWhenPresent(entityType, row::getEntityType)
            .withMappedColumnWhenPresent(entityId, row::getEntityId)
            .withMappedColumnWhenPresent(message, row::getMessage)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    default Optional<AuditLogRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, auditLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    default List<AuditLogRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, auditLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    default List<AuditLogRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, auditLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    default Optional<AuditLogRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, auditLogRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    static UpdateDSL updateAllColumns(AuditLogRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(userUuid).equalTo(row::getUserUuid)
                .set(timestamp).equalTo(row::getTimestamp)
                .set(activityType).equalTo(row::getActivityType)
                .set(entityType).equalTo(row::getEntityType)
                .set(entityId).equalTo(row::getEntityId)
                .set(message).equalTo(row::getMessage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    static UpdateDSL updateSelectiveColumns(AuditLogRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(userUuid).equalToWhenPresent(row::getUserUuid)
                .set(timestamp).equalToWhenPresent(row::getTimestamp)
                .set(activityType).equalToWhenPresent(row::getActivityType)
                .set(entityType).equalToWhenPresent(row::getEntityType)
                .set(entityId).equalToWhenPresent(row::getEntityId)
                .set(message).equalToWhenPresent(row::getMessage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    default int updateByPrimaryKey(AuditLogRecord row) {
        return update(c ->
            c.set(userUuid).equalTo(row::getUserUuid)
            .set(timestamp).equalTo(row::getTimestamp)
            .set(activityType).equalTo(row::getActivityType)
            .set(entityType).equalTo(row::getEntityType)
            .set(entityId).equalTo(row::getEntityId)
            .set(message).equalTo(row::getMessage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6812887+01:00", comments="Source Table: audit_log")
    default int updateByPrimaryKeySelective(AuditLogRecord row) {
        return update(c ->
            c.set(userUuid).equalToWhenPresent(row::getUserUuid)
            .set(timestamp).equalToWhenPresent(row::getTimestamp)
            .set(activityType).equalToWhenPresent(row::getActivityType)
            .set(entityType).equalToWhenPresent(row::getEntityType)
            .set(entityId).equalToWhenPresent(row::getEntityId)
            .set(message).equalToWhenPresent(row::getMessage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(auditLogRecord);
    }
}