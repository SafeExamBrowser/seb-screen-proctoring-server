package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.ScreenshotRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotRecord;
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
public interface ScreenshotRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    BasicColumn[] selectList = BasicColumn.columnList(id, image);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.669653+01:00", comments="Source Table: screenshot")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<ScreenshotRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.669653+01:00", comments="Source Table: screenshot")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<ScreenshotRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="ScreenshotRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="image", javaType=byte[].class, jdbcType=JdbcType.BLOB)
    List<ScreenshotRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("ScreenshotRecordResult")
    Optional<ScreenshotRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, screenshotRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, screenshotRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default int insert(ScreenshotRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenshotRecord, c ->
            c.withMappedColumn(image)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default int insertMultiple(Collection<ScreenshotRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, screenshotRecord, c ->
            c.withMappedColumn(image)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default int insertSelective(ScreenshotRecord row) {
        return MyBatis3Utils.insert(this::insert, row, screenshotRecord, c ->
            c.withMappedColumnWhenPresent(image, row::getImage)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default Optional<ScreenshotRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, screenshotRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default List<ScreenshotRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, screenshotRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default List<ScreenshotRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, screenshotRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default Optional<ScreenshotRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, screenshotRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    static UpdateDSL updateAllColumns(ScreenshotRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(image).equalTo(row::getImage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    static UpdateDSL updateSelectiveColumns(ScreenshotRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(image).equalToWhenPresent(row::getImage);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6706543+01:00", comments="Source Table: screenshot")
    default int updateByPrimaryKey(ScreenshotRecord row) {
        return update(c ->
            c.set(image).equalTo(row::getImage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6717222+01:00", comments="Source Table: screenshot")
    default int updateByPrimaryKeySelective(ScreenshotRecord row) {
        return update(c ->
            c.set(image).equalToWhenPresent(row::getImage)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(screenshotRecord);
    }
}