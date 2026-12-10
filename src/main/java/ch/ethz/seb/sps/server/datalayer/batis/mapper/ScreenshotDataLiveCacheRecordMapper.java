package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataLiveCacheRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotDataLiveCacheRecord;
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
public interface ScreenshotDataLiveCacheRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    BasicColumn[] selectList = BasicColumn.columnList(id, sessionUuid, idLatestSsd);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6662602+01:00", comments="Source Table: screenshot_data_live_cache")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<ScreenshotDataLiveCacheRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<ScreenshotDataLiveCacheRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ScreenshotDataLiveCacheRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="session_uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="id_latest_ssd", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<ScreenshotDataLiveCacheRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ScreenshotDataLiveCacheRecordResult")
    Optional<ScreenshotDataLiveCacheRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, screenshotDataLiveCacheRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, screenshotDataLiveCacheRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default int insert(ScreenshotDataLiveCacheRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenshotDataLiveCacheRecord, c ->
            c.withMappedColumn(sessionUuid)
            .withMappedColumn(idLatestSsd)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default int insertMultiple(Collection<ScreenshotDataLiveCacheRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, screenshotDataLiveCacheRecord, c ->
            c.withMappedColumn(sessionUuid)
            .withMappedColumn(idLatestSsd)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default int insertSelective(ScreenshotDataLiveCacheRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenshotDataLiveCacheRecord, c ->
            c.withMappedColumnWhenPresent(sessionUuid, row::getSessionUuid)
            .withMappedColumnWhenPresent(idLatestSsd, row::getIdLatestSsd)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default Optional<ScreenshotDataLiveCacheRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, screenshotDataLiveCacheRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default List<ScreenshotDataLiveCacheRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, screenshotDataLiveCacheRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6672625+01:00", comments="Source Table: screenshot_data_live_cache")
    default List<ScreenshotDataLiveCacheRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, screenshotDataLiveCacheRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6686437+01:00", comments="Source Table: screenshot_data_live_cache")
    default Optional<ScreenshotDataLiveCacheRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6686437+01:00", comments="Source Table: screenshot_data_live_cache")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, screenshotDataLiveCacheRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6686437+01:00", comments="Source Table: screenshot_data_live_cache")
    static UpdateDSL updateAllColumns(ScreenshotDataLiveCacheRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(sessionUuid).equalTo(row::getSessionUuid)
                .set(idLatestSsd).equalTo(row::getIdLatestSsd);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6686437+01:00", comments="Source Table: screenshot_data_live_cache")
    static UpdateDSL updateSelectiveColumns(ScreenshotDataLiveCacheRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(sessionUuid).equalToWhenPresent(row::getSessionUuid)
                .set(idLatestSsd).equalToWhenPresent(row::getIdLatestSsd);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6686437+01:00", comments="Source Table: screenshot_data_live_cache")
    default int updateByPrimaryKey(ScreenshotDataLiveCacheRecord row) {
        return update(c ->
            c.set(sessionUuid).equalTo(row::getSessionUuid)
            .set(idLatestSsd).equalTo(row::getIdLatestSsd)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6686437+01:00", comments="Source Table: screenshot_data_live_cache")
    default int updateByPrimaryKeySelective(ScreenshotDataLiveCacheRecord row) {
        return update(c ->
            c.set(sessionUuid).equalToWhenPresent(row::getSessionUuid)
            .set(idLatestSsd).equalToWhenPresent(row::getIdLatestSsd)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(screenshotDataLiveCacheRecord);
    }
}