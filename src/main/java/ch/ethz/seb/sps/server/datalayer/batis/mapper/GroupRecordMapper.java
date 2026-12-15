package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.GroupRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.GroupRecord;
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
public interface GroupRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    BasicColumn[] selectList = BasicColumn.columnList(id, uuid, name, description, owner, creationTime, lastUpdateTime, terminationTime, examId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6526077+01:00", comments="Source Table: seb_group")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<GroupRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6526077+01:00", comments="Source Table: seb_group")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<GroupRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6526077+01:00", comments="Source Table: seb_group")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="GroupRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="description", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="owner", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="creation_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="termination_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="exam_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<GroupRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6526077+01:00", comments="Source Table: seb_group")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("GroupRecordResult")
    Optional<GroupRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6526077+01:00", comments="Source Table: seb_group")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, groupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, groupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default int insert(GroupRecord row) {
        return MyBatis3Utils.insert(this::insert, row, groupRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(name)
            .withMappedColumn(description)
            .withMappedColumn(owner)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(examId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default int insertMultiple(Collection<GroupRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, groupRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(name)
            .withMappedColumn(description)
            .withMappedColumn(owner)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(examId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default int insertSelective(GroupRecord row) {
        return MyBatis3Utils.insert(this::insert, row, groupRecord, c ->
            c.withMappedColumnWhenPresent(uuid, row::getUuid)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(description, row::getDescription)
            .withMappedColumnWhenPresent(owner, row::getOwner)
            .withMappedColumnWhenPresent(creationTime, row::getCreationTime)
            .withMappedColumnWhenPresent(lastUpdateTime, row::getLastUpdateTime)
            .withMappedColumnWhenPresent(terminationTime, row::getTerminationTime)
            .withMappedColumnWhenPresent(examId, row::getExamId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default Optional<GroupRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, groupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default List<GroupRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, groupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default List<GroupRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, groupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6536061+01:00", comments="Source Table: seb_group")
    default Optional<GroupRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.654607+01:00", comments="Source Table: seb_group")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, groupRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.654607+01:00", comments="Source Table: seb_group")
    static UpdateDSL updateAllColumns(GroupRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(uuid).equalTo(row::getUuid)
                .set(name).equalTo(row::getName)
                .set(description).equalTo(row::getDescription)
                .set(owner).equalTo(row::getOwner)
                .set(creationTime).equalTo(row::getCreationTime)
                .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
                .set(terminationTime).equalTo(row::getTerminationTime)
                .set(examId).equalTo(row::getExamId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.654607+01:00", comments="Source Table: seb_group")
    static UpdateDSL updateSelectiveColumns(GroupRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(uuid).equalToWhenPresent(row::getUuid)
                .set(name).equalToWhenPresent(row::getName)
                .set(description).equalToWhenPresent(row::getDescription)
                .set(owner).equalToWhenPresent(row::getOwner)
                .set(creationTime).equalToWhenPresent(row::getCreationTime)
                .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
                .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
                .set(examId).equalToWhenPresent(row::getExamId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.654607+01:00", comments="Source Table: seb_group")
    default int updateByPrimaryKey(GroupRecord row) {
        return update(c ->
            c.set(uuid).equalTo(row::getUuid)
            .set(name).equalTo(row::getName)
            .set(description).equalTo(row::getDescription)
            .set(owner).equalTo(row::getOwner)
            .set(creationTime).equalTo(row::getCreationTime)
            .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
            .set(terminationTime).equalTo(row::getTerminationTime)
            .set(examId).equalTo(row::getExamId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.654607+01:00", comments="Source Table: seb_group")
    default int updateByPrimaryKeySelective(GroupRecord row) {
        return update(c ->
            c.set(uuid).equalToWhenPresent(row::getUuid)
            .set(name).equalToWhenPresent(row::getName)
            .set(description).equalToWhenPresent(row::getDescription)
            .set(owner).equalToWhenPresent(row::getOwner)
            .set(creationTime).equalToWhenPresent(row::getCreationTime)
            .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
            .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
            .set(examId).equalToWhenPresent(row::getExamId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(groupRecord);
    }
}