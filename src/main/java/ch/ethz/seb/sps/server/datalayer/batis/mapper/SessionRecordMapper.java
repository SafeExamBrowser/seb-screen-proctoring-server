package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.SessionRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.SessionRecord;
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
public interface SessionRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6600293+01:00", comments="Source Table: session")
    BasicColumn[] selectList = BasicColumn.columnList(id, groupId, uuid, imageFormat, clientName, clientIp, clientMachineName, clientOsName, clientVersion, creationTime, lastUpdateTime, terminationTime, encryptionKey, storeEncryptionKey);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source Table: session")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<SessionRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source Table: session")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<SessionRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source Table: session")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="SessionRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="group_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="image_format", javaType=Integer.class, jdbcType=JdbcType.INTEGER)
    @Arg(column="client_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_ip", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_machine_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_os_name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="client_version", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="creation_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="termination_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="encryption_key", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="store_encryption_key", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    List<SessionRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6590249+01:00", comments="Source Table: session")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("SessionRecordResult")
    Optional<SessionRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6590249+01:00", comments="Source Table: session")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, sessionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6590249+01:00", comments="Source Table: session")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, sessionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6590249+01:00", comments="Source Table: session")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6590249+01:00", comments="Source Table: session")
    default int insert(SessionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, sessionRecord, c ->
            c.withMappedColumn(groupId)
            .withMappedColumn(uuid)
            .withMappedColumn(imageFormat)
            .withMappedColumn(clientName)
            .withMappedColumn(clientIp)
            .withMappedColumn(clientMachineName)
            .withMappedColumn(clientOsName)
            .withMappedColumn(clientVersion)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(encryptionKey)
            .withMappedColumn(storeEncryptionKey)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6590249+01:00", comments="Source Table: session")
    default int insertMultiple(Collection<SessionRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, sessionRecord, c ->
            c.withMappedColumn(groupId)
            .withMappedColumn(uuid)
            .withMappedColumn(imageFormat)
            .withMappedColumn(clientName)
            .withMappedColumn(clientIp)
            .withMappedColumn(clientMachineName)
            .withMappedColumn(clientOsName)
            .withMappedColumn(clientVersion)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(encryptionKey)
            .withMappedColumn(storeEncryptionKey)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6590249+01:00", comments="Source Table: session")
    default int insertSelective(SessionRecord row) {
        return MyBatis3Utils.insert(this::insert, row, sessionRecord, c ->
            c.withMappedColumnWhenPresent(groupId, row::getGroupId)
            .withMappedColumnWhenPresent(uuid, row::getUuid)
            .withMappedColumnWhenPresent(imageFormat, row::getImageFormat)
            .withMappedColumnWhenPresent(clientName, row::getClientName)
            .withMappedColumnWhenPresent(clientIp, row::getClientIp)
            .withMappedColumnWhenPresent(clientMachineName, row::getClientMachineName)
            .withMappedColumnWhenPresent(clientOsName, row::getClientOsName)
            .withMappedColumnWhenPresent(clientVersion, row::getClientVersion)
            .withMappedColumnWhenPresent(creationTime, row::getCreationTime)
            .withMappedColumnWhenPresent(lastUpdateTime, row::getLastUpdateTime)
            .withMappedColumnWhenPresent(terminationTime, row::getTerminationTime)
            .withMappedColumnWhenPresent(encryptionKey, row::getEncryptionKey)
            .withMappedColumnWhenPresent(storeEncryptionKey, row::getStoreEncryptionKey)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6600293+01:00", comments="Source Table: session")
    default Optional<SessionRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, sessionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6600293+01:00", comments="Source Table: session")
    default List<SessionRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, sessionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6600293+01:00", comments="Source Table: session")
    default List<SessionRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, sessionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6600293+01:00", comments="Source Table: session")
    default Optional<SessionRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6600293+01:00", comments="Source Table: session")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, sessionRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6600293+01:00", comments="Source Table: session")
    static UpdateDSL updateAllColumns(SessionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(groupId).equalTo(row::getGroupId)
                .set(uuid).equalTo(row::getUuid)
                .set(imageFormat).equalTo(row::getImageFormat)
                .set(clientName).equalTo(row::getClientName)
                .set(clientIp).equalTo(row::getClientIp)
                .set(clientMachineName).equalTo(row::getClientMachineName)
                .set(clientOsName).equalTo(row::getClientOsName)
                .set(clientVersion).equalTo(row::getClientVersion)
                .set(creationTime).equalTo(row::getCreationTime)
                .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
                .set(terminationTime).equalTo(row::getTerminationTime)
                .set(encryptionKey).equalTo(row::getEncryptionKey)
                .set(storeEncryptionKey).equalTo(row::getStoreEncryptionKey);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6610424+01:00", comments="Source Table: session")
    static UpdateDSL updateSelectiveColumns(SessionRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(groupId).equalToWhenPresent(row::getGroupId)
                .set(uuid).equalToWhenPresent(row::getUuid)
                .set(imageFormat).equalToWhenPresent(row::getImageFormat)
                .set(clientName).equalToWhenPresent(row::getClientName)
                .set(clientIp).equalToWhenPresent(row::getClientIp)
                .set(clientMachineName).equalToWhenPresent(row::getClientMachineName)
                .set(clientOsName).equalToWhenPresent(row::getClientOsName)
                .set(clientVersion).equalToWhenPresent(row::getClientVersion)
                .set(creationTime).equalToWhenPresent(row::getCreationTime)
                .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
                .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
                .set(encryptionKey).equalToWhenPresent(row::getEncryptionKey)
                .set(storeEncryptionKey).equalToWhenPresent(row::getStoreEncryptionKey);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6610424+01:00", comments="Source Table: session")
    default int updateByPrimaryKey(SessionRecord row) {
        return update(c ->
            c.set(groupId).equalTo(row::getGroupId)
            .set(uuid).equalTo(row::getUuid)
            .set(imageFormat).equalTo(row::getImageFormat)
            .set(clientName).equalTo(row::getClientName)
            .set(clientIp).equalTo(row::getClientIp)
            .set(clientMachineName).equalTo(row::getClientMachineName)
            .set(clientOsName).equalTo(row::getClientOsName)
            .set(clientVersion).equalTo(row::getClientVersion)
            .set(creationTime).equalTo(row::getCreationTime)
            .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
            .set(terminationTime).equalTo(row::getTerminationTime)
            .set(encryptionKey).equalTo(row::getEncryptionKey)
            .set(storeEncryptionKey).equalTo(row::getStoreEncryptionKey)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6610424+01:00", comments="Source Table: session")
    default int updateByPrimaryKeySelective(SessionRecord row) {
        return update(c ->
            c.set(groupId).equalToWhenPresent(row::getGroupId)
            .set(uuid).equalToWhenPresent(row::getUuid)
            .set(imageFormat).equalToWhenPresent(row::getImageFormat)
            .set(clientName).equalToWhenPresent(row::getClientName)
            .set(clientIp).equalToWhenPresent(row::getClientIp)
            .set(clientMachineName).equalToWhenPresent(row::getClientMachineName)
            .set(clientOsName).equalToWhenPresent(row::getClientOsName)
            .set(clientVersion).equalToWhenPresent(row::getClientVersion)
            .set(creationTime).equalToWhenPresent(row::getCreationTime)
            .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
            .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
            .set(encryptionKey).equalToWhenPresent(row::getEncryptionKey)
            .set(storeEncryptionKey).equalToWhenPresent(row::getStoreEncryptionKey)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ConstructorArgs({@Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)})
    List<Long> selectIds(SelectStatementProvider select);

    default org.mybatis.dynamic.sql.select.QueryExpressionDSL<MyBatis3SelectModelAdapter<List<Long>>> selectIdsByExample() {
        return SelectDSL.selectDistinct(selectModel -> MyBatis3SelectModelAdapter.of(selectModel, this::selectIds), id)
                        .from(sessionRecord);
    }
}