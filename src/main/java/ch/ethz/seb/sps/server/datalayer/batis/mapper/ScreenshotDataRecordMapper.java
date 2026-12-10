package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotDataRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotDataRecord;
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
public interface ScreenshotDataRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    BasicColumn[] selectList = BasicColumn.columnList(id, sessionUuid, timestamp, imageFormat, metaData);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6632603+01:00", comments="Source Table: screenshot_data")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<ScreenshotDataRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6632603+01:00", comments="Source Table: screenshot_data")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<ScreenshotDataRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6632603+01:00", comments="Source Table: screenshot_data")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ScreenshotDataRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="session_uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="timestamp", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="image_format", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="meta_data", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<ScreenshotDataRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ScreenshotDataRecordResult")
    Optional<ScreenshotDataRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, screenshotDataRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, screenshotDataRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    default int insert(ScreenshotDataRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenshotDataRecord, c ->
            c.withMappedColumn(sessionUuid)
            .withMappedColumn(timestamp)
            .withMappedColumn(imageFormat)
            .withMappedColumn(metaData)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    default int insertMultiple(Collection<ScreenshotDataRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, screenshotDataRecord, c ->
            c.withMappedColumn(sessionUuid)
            .withMappedColumn(timestamp)
            .withMappedColumn(imageFormat)
            .withMappedColumn(metaData)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    default int insertSelective(ScreenshotDataRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenshotDataRecord, c ->
            c.withMappedColumnWhenPresent(sessionUuid, row::getSessionUuid)
            .withMappedColumnWhenPresent(timestamp, row::getTimestamp)
            .withMappedColumnWhenPresent(imageFormat, row::getImageFormat)
            .withMappedColumnWhenPresent(metaData, row::getMetaData)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.664261+01:00", comments="Source Table: screenshot_data")
    default Optional<ScreenshotDataRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, screenshotDataRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    default List<ScreenshotDataRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, screenshotDataRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    default List<ScreenshotDataRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, screenshotDataRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    default Optional<ScreenshotDataRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, screenshotDataRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    static UpdateDSL updateAllColumns(ScreenshotDataRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(sessionUuid).equalTo(row::getSessionUuid)
                .set(timestamp).equalTo(row::getTimestamp)
                .set(imageFormat).equalTo(row::getImageFormat)
                .set(metaData).equalTo(row::getMetaData);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    static UpdateDSL updateSelectiveColumns(ScreenshotDataRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(sessionUuid).equalToWhenPresent(row::getSessionUuid)
                .set(timestamp).equalToWhenPresent(row::getTimestamp)
                .set(imageFormat).equalToWhenPresent(row::getImageFormat)
                .set(metaData).equalToWhenPresent(row::getMetaData);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    default int updateByPrimaryKey(ScreenshotDataRecord row) {
        return update(c ->
            c.set(sessionUuid).equalTo(row::getSessionUuid)
            .set(timestamp).equalTo(row::getTimestamp)
            .set(imageFormat).equalTo(row::getImageFormat)
            .set(metaData).equalTo(row::getMetaData)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6652631+01:00", comments="Source Table: screenshot_data")
    default int updateByPrimaryKeySelective(ScreenshotDataRecord row) {
        return update(c ->
            c.set(sessionUuid).equalToWhenPresent(row::getSessionUuid)
            .set(timestamp).equalToWhenPresent(row::getTimestamp)
            .set(imageFormat).equalToWhenPresent(row::getImageFormat)
            .set(metaData).equalToWhenPresent(row::getMetaData)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(screenshotDataRecord);
    }
}