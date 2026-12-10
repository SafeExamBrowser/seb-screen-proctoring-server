package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.EntityPrivilegeRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.EntityPrivilegeRecord;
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
public interface EntityPrivilegeRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    BasicColumn[] selectList = BasicColumn.columnList(id, entityType, entityId, userUuid, privileges);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<EntityPrivilegeRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<EntityPrivilegeRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="EntityPrivilegeRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="entity_type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="entity_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="user_uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="privileges", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<EntityPrivilegeRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("EntityPrivilegeRecordResult")
    Optional<EntityPrivilegeRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, entityPrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, entityPrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    default int insert(EntityPrivilegeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, entityPrivilegeRecord, c ->
            c.withMappedColumn(entityType)
            .withMappedColumn(entityId)
            .withMappedColumn(userUuid)
            .withMappedColumn(privileges)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6727322+01:00", comments="Source Table: entity_privilege")
    default int insertMultiple(Collection<EntityPrivilegeRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, entityPrivilegeRecord, c ->
            c.withMappedColumn(entityType)
            .withMappedColumn(entityId)
            .withMappedColumn(userUuid)
            .withMappedColumn(privileges)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    default int insertSelective(EntityPrivilegeRecord row) {
        return MyBatis3Utils.insert(this::insert, row, entityPrivilegeRecord, c ->
            c.withMappedColumnWhenPresent(entityType, row::getEntityType)
            .withMappedColumnWhenPresent(entityId, row::getEntityId)
            .withMappedColumnWhenPresent(userUuid, row::getUserUuid)
            .withMappedColumnWhenPresent(privileges, row::getPrivileges)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    default Optional<EntityPrivilegeRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, entityPrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    default List<EntityPrivilegeRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, entityPrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    default List<EntityPrivilegeRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, entityPrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    default Optional<EntityPrivilegeRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, entityPrivilegeRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    static UpdateDSL updateAllColumns(EntityPrivilegeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(entityType).equalTo(row::getEntityType)
                .set(entityId).equalTo(row::getEntityId)
                .set(userUuid).equalTo(row::getUserUuid)
                .set(privileges).equalTo(row::getPrivileges);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6737317+01:00", comments="Source Table: entity_privilege")
    static UpdateDSL updateSelectiveColumns(EntityPrivilegeRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(entityType).equalToWhenPresent(row::getEntityType)
                .set(entityId).equalToWhenPresent(row::getEntityId)
                .set(userUuid).equalToWhenPresent(row::getUserUuid)
                .set(privileges).equalToWhenPresent(row::getPrivileges);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6747797+01:00", comments="Source Table: entity_privilege")
    default int updateByPrimaryKey(EntityPrivilegeRecord row) {
        return update(c ->
            c.set(entityType).equalTo(row::getEntityType)
            .set(entityId).equalTo(row::getEntityId)
            .set(userUuid).equalTo(row::getUserUuid)
            .set(privileges).equalTo(row::getPrivileges)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6747797+01:00", comments="Source Table: entity_privilege")
    default int updateByPrimaryKeySelective(EntityPrivilegeRecord row) {
        return update(c ->
            c.set(entityType).equalToWhenPresent(row::getEntityType)
            .set(entityId).equalToWhenPresent(row::getEntityId)
            .set(userUuid).equalToWhenPresent(row::getUserUuid)
            .set(privileges).equalToWhenPresent(row::getPrivileges)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(entityPrivilegeRecord);
    }
}