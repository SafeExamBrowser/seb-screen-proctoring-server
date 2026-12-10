package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.WebserviceInfoRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.WebserviceInfoRecord;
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
public interface WebserviceInfoRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    BasicColumn[] selectList = BasicColumn.columnList(id, uuid, serverAddress, master, creationTime, lastUpdateTime, terminationTime);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<WebserviceInfoRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<WebserviceInfoRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="WebserviceInfoRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="server_address", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="master", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="creation_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="termination_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<WebserviceInfoRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("WebserviceInfoRecordResult")
    Optional<WebserviceInfoRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, webserviceInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, webserviceInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default int insert(WebserviceInfoRecord row) {
        return MyBatis3Utils.insert(this::insert, row, webserviceInfoRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(serverAddress)
            .withMappedColumn(master)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default int insertMultiple(Collection<WebserviceInfoRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, webserviceInfoRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(serverAddress)
            .withMappedColumn(master)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default int insertSelective(WebserviceInfoRecord row) {
        return MyBatis3Utils.insert(this::insert, row, webserviceInfoRecord, c ->
            c.withMappedColumnWhenPresent(uuid, row::getUuid)
            .withMappedColumnWhenPresent(serverAddress, row::getServerAddress)
            .withMappedColumnWhenPresent(master, row::getMaster)
            .withMappedColumnWhenPresent(creationTime, row::getCreationTime)
            .withMappedColumnWhenPresent(lastUpdateTime, row::getLastUpdateTime)
            .withMappedColumnWhenPresent(terminationTime, row::getTerminationTime)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default Optional<WebserviceInfoRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, webserviceInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default List<WebserviceInfoRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, webserviceInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default List<WebserviceInfoRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, webserviceInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default Optional<WebserviceInfoRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, webserviceInfoRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6782886+01:00", comments="Source Table: webservice_server_info")
    static UpdateDSL updateAllColumns(WebserviceInfoRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(uuid).equalTo(row::getUuid)
                .set(serverAddress).equalTo(row::getServerAddress)
                .set(master).equalTo(row::getMaster)
                .set(creationTime).equalTo(row::getCreationTime)
                .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
                .set(terminationTime).equalTo(row::getTerminationTime);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6792862+01:00", comments="Source Table: webservice_server_info")
    static UpdateDSL updateSelectiveColumns(WebserviceInfoRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(uuid).equalToWhenPresent(row::getUuid)
                .set(serverAddress).equalToWhenPresent(row::getServerAddress)
                .set(master).equalToWhenPresent(row::getMaster)
                .set(creationTime).equalToWhenPresent(row::getCreationTime)
                .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
                .set(terminationTime).equalToWhenPresent(row::getTerminationTime);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6792862+01:00", comments="Source Table: webservice_server_info")
    default int updateByPrimaryKey(WebserviceInfoRecord row) {
        return update(c ->
            c.set(uuid).equalTo(row::getUuid)
            .set(serverAddress).equalTo(row::getServerAddress)
            .set(master).equalTo(row::getMaster)
            .set(creationTime).equalTo(row::getCreationTime)
            .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
            .set(terminationTime).equalTo(row::getTerminationTime)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6792862+01:00", comments="Source Table: webservice_server_info")
    default int updateByPrimaryKeySelective(WebserviceInfoRecord row) {
        return update(c ->
            c.set(uuid).equalToWhenPresent(row::getUuid)
            .set(serverAddress).equalToWhenPresent(row::getServerAddress)
            .set(master).equalToWhenPresent(row::getMaster)
            .set(creationTime).equalToWhenPresent(row::getCreationTime)
            .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
            .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(webserviceInfoRecord);
    }
}