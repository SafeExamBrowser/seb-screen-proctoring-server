package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.ExamRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.ExamRecord;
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
public interface ExamRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6490921+01:00", comments="Source Table: exam")
    BasicColumn[] selectList = BasicColumn.columnList(id, uuid, name, description, url, type, owner, supporter, creationTime, lastUpdateTime, terminationTime, startTime, endTime, institutionId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source Table: exam")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<ExamRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6480938+01:00", comments="Source Table: exam")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<ExamRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6480938+01:00", comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ExamRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="description", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="url", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="type", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="owner", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="supporter", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="creation_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="termination_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="start_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="end_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ExamRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6480938+01:00", comments="Source Table: exam")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ExamRecordResult")
    Optional<ExamRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6480938+01:00", comments="Source Table: exam")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6480938+01:00", comments="Source Table: exam")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6480938+01:00", comments="Source Table: exam")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6480938+01:00", comments="Source Table: exam")
    default int insert(ExamRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(name)
            .withMappedColumn(description)
            .withMappedColumn(url)
            .withMappedColumn(type)
            .withMappedColumn(owner)
            .withMappedColumn(supporter)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(startTime)
            .withMappedColumn(endTime)
            .withMappedColumn(institutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6490921+01:00", comments="Source Table: exam")
    default int insertMultiple(Collection<ExamRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, examRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(name)
            .withMappedColumn(description)
            .withMappedColumn(url)
            .withMappedColumn(type)
            .withMappedColumn(owner)
            .withMappedColumn(supporter)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(startTime)
            .withMappedColumn(endTime)
            .withMappedColumn(institutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6490921+01:00", comments="Source Table: exam")
    default int insertSelective(ExamRecord row) {
        return MyBatis3Utils.insert(this::insert, row, examRecord, c ->
            c.withMappedColumnWhenPresent(uuid, row::getUuid)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(description, row::getDescription)
            .withMappedColumnWhenPresent(url, row::getUrl)
            .withMappedColumnWhenPresent(type, row::getType)
            .withMappedColumnWhenPresent(owner, row::getOwner)
            .withMappedColumnWhenPresent(supporter, row::getSupporter)
            .withMappedColumnWhenPresent(creationTime, row::getCreationTime)
            .withMappedColumnWhenPresent(lastUpdateTime, row::getLastUpdateTime)
            .withMappedColumnWhenPresent(terminationTime, row::getTerminationTime)
            .withMappedColumnWhenPresent(startTime, row::getStartTime)
            .withMappedColumnWhenPresent(endTime, row::getEndTime)
            .withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6490921+01:00", comments="Source Table: exam")
    default Optional<ExamRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6490921+01:00", comments="Source Table: exam")
    default List<ExamRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6490921+01:00", comments="Source Table: exam")
    default List<ExamRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6490921+01:00", comments="Source Table: exam")
    default Optional<ExamRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.650093+01:00", comments="Source Table: exam")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, examRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.650093+01:00", comments="Source Table: exam")
    static UpdateDSL updateAllColumns(ExamRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(uuid).equalTo(row::getUuid)
                .set(name).equalTo(row::getName)
                .set(description).equalTo(row::getDescription)
                .set(url).equalTo(row::getUrl)
                .set(type).equalTo(row::getType)
                .set(owner).equalTo(row::getOwner)
                .set(supporter).equalTo(row::getSupporter)
                .set(creationTime).equalTo(row::getCreationTime)
                .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
                .set(terminationTime).equalTo(row::getTerminationTime)
                .set(startTime).equalTo(row::getStartTime)
                .set(endTime).equalTo(row::getEndTime)
                .set(institutionId).equalTo(row::getInstitutionId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.650093+01:00", comments="Source Table: exam")
    static UpdateDSL updateSelectiveColumns(ExamRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(uuid).equalToWhenPresent(row::getUuid)
                .set(name).equalToWhenPresent(row::getName)
                .set(description).equalToWhenPresent(row::getDescription)
                .set(url).equalToWhenPresent(row::getUrl)
                .set(type).equalToWhenPresent(row::getType)
                .set(owner).equalToWhenPresent(row::getOwner)
                .set(supporter).equalToWhenPresent(row::getSupporter)
                .set(creationTime).equalToWhenPresent(row::getCreationTime)
                .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
                .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
                .set(startTime).equalToWhenPresent(row::getStartTime)
                .set(endTime).equalToWhenPresent(row::getEndTime)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.650093+01:00", comments="Source Table: exam")
    default int updateByPrimaryKey(ExamRecord row) {
        return update(c ->
            c.set(uuid).equalTo(row::getUuid)
            .set(name).equalTo(row::getName)
            .set(description).equalTo(row::getDescription)
            .set(url).equalTo(row::getUrl)
            .set(type).equalTo(row::getType)
            .set(owner).equalTo(row::getOwner)
            .set(supporter).equalTo(row::getSupporter)
            .set(creationTime).equalTo(row::getCreationTime)
            .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
            .set(terminationTime).equalTo(row::getTerminationTime)
            .set(startTime).equalTo(row::getStartTime)
            .set(endTime).equalTo(row::getEndTime)
            .set(institutionId).equalTo(row::getInstitutionId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.650093+01:00", comments="Source Table: exam")
    default int updateByPrimaryKeySelective(ExamRecord row) {
        return update(c ->
            c.set(uuid).equalToWhenPresent(row::getUuid)
            .set(name).equalToWhenPresent(row::getName)
            .set(description).equalToWhenPresent(row::getDescription)
            .set(url).equalToWhenPresent(row::getUrl)
            .set(type).equalToWhenPresent(row::getType)
            .set(owner).equalToWhenPresent(row::getOwner)
            .set(supporter).equalToWhenPresent(row::getSupporter)
            .set(creationTime).equalToWhenPresent(row::getCreationTime)
            .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
            .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
            .set(startTime).equalToWhenPresent(row::getStartTime)
            .set(endTime).equalToWhenPresent(row::getEndTime)
            .set(institutionId).equalToWhenPresent(row::getInstitutionId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(examRecord);
    }
}