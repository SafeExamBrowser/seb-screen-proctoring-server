package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import static ch.ethz.seb.sps.server.datalayer.batis.mapper.UserRecordDynamicSqlSupport.*;
import static org.mybatis.dynamic.sql.SqlBuilder.isEqualTo;

import ch.ethz.seb.sps.server.datalayer.batis.MyBatis3SelectModelAdapter;
import ch.ethz.seb.sps.server.datalayer.batis.model.UserRecord;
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
public interface UserRecordMapper extends CommonCountMapper, CommonDeleteMapper, CommonUpdateMapper {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5664058+01:00", comments="Source Table: user")
    BasicColumn[] selectList = BasicColumn.columnList(id, uuid, name, surname, username, password, email, language, timezone, roles, creationTime, lastUpdateTime, terminationTime, institutionId);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5463371+01:00", comments="Source Table: user")
    @InsertProvider(type=SqlProviderAdapter.class, method="insert")
    @Options(useGeneratedKeys=true, keyProperty="row.id", keyColumn="id")
    int insert(InsertStatementProvider<UserRecord> insertStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5528686+01:00", comments="Source Table: user")
    @InsertProvider(type=SqlProviderAdapter.class, method="insertMultipleWithGeneratedKeys")
    @Options(useGeneratedKeys=true, keyProperty="records.id", keyColumn="id")
    int insertMultiple(@Param("insertStatement") String insertStatement, @Param("records") List<UserRecord> records);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5538708+01:00", comments="Source Table: user")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @Results(id="UserRecordResult")
    @Arg(column="id", javaType=Long.class, jdbcType=JdbcType.BIGINT, id=true)
    @Arg(column="uuid", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="name", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="surname", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="username", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="password", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="email", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="language", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="timezone", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="roles", javaType=String.class, jdbcType=JdbcType.VARCHAR)
    @Arg(column="creation_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="last_update_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="termination_time", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    @Arg(column="institution_id", javaType=Long.class, jdbcType=JdbcType.BIGINT)
    List<UserRecord> selectMany(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5563792+01:00", comments="Source Table: user")
    @SelectProvider(type=SqlProviderAdapter.class, method="select")
    @ResultMap("UserRecordResult")
    Optional<UserRecord> selectOne(SelectStatementProvider selectStatement);

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5583926+01:00", comments="Source Table: user")
    default long count(CountDSLCompleter completer) {
        return MyBatis3Utils.countFrom(this::count, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.559395+01:00", comments="Source Table: user")
    default int delete(DeleteDSLCompleter completer) {
        return MyBatis3Utils.deleteFrom(this::delete, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.559395+01:00", comments="Source Table: user")
    default int deleteByPrimaryKey(Long id_) {
        return delete(c -> 
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5604094+01:00", comments="Source Table: user")
    default int insert(UserRecord row) {
        return MyBatis3Utils.insert(this::insert, row, userRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(name)
            .withMappedColumn(surname)
            .withMappedColumn(username)
            .withMappedColumn(password)
            .withMappedColumn(email)
            .withMappedColumn(language)
            .withMappedColumn(timezone)
            .withMappedColumn(roles)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(institutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5624055+01:00", comments="Source Table: user")
    default int insertMultiple(Collection<UserRecord> records) {
        return MyBatis3Utils.insertMultipleWithGeneratedKeys(this::insertMultiple, records, userRecord, c ->
            c.withMappedColumn(uuid)
            .withMappedColumn(name)
            .withMappedColumn(surname)
            .withMappedColumn(username)
            .withMappedColumn(password)
            .withMappedColumn(email)
            .withMappedColumn(language)
            .withMappedColumn(timezone)
            .withMappedColumn(roles)
            .withMappedColumn(creationTime)
            .withMappedColumn(lastUpdateTime)
            .withMappedColumn(terminationTime)
            .withMappedColumn(institutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5644022+01:00", comments="Source Table: user")
    default int insertSelective(UserRecord row) {
        return MyBatis3Utils.insert(this::insert, row, userRecord, c ->
            c.withMappedColumnWhenPresent(uuid, row::getUuid)
            .withMappedColumnWhenPresent(name, row::getName)
            .withMappedColumnWhenPresent(surname, row::getSurname)
            .withMappedColumnWhenPresent(username, row::getUsername)
            .withMappedColumnWhenPresent(password, row::getPassword)
            .withMappedColumnWhenPresent(email, row::getEmail)
            .withMappedColumnWhenPresent(language, row::getLanguage)
            .withMappedColumnWhenPresent(timezone, row::getTimezone)
            .withMappedColumnWhenPresent(roles, row::getRoles)
            .withMappedColumnWhenPresent(creationTime, row::getCreationTime)
            .withMappedColumnWhenPresent(lastUpdateTime, row::getLastUpdateTime)
            .withMappedColumnWhenPresent(terminationTime, row::getTerminationTime)
            .withMappedColumnWhenPresent(institutionId, row::getInstitutionId)
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5674044+01:00", comments="Source Table: user")
    default Optional<UserRecord> selectOne(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectOne(this::selectOne, selectList, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5684062+01:00", comments="Source Table: user")
    default List<UserRecord> select(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectList(this::selectMany, selectList, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5694051+01:00", comments="Source Table: user")
    default List<UserRecord> selectDistinct(SelectDSLCompleter completer) {
        return MyBatis3Utils.selectDistinct(this::selectMany, selectList, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5699622+01:00", comments="Source Table: user")
    default Optional<UserRecord> selectByPrimaryKey(Long id_) {
        return selectOne(c ->
            c.where(id, isEqualTo(id_))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5709733+01:00", comments="Source Table: user")
    default int update(UpdateDSLCompleter completer) {
        return MyBatis3Utils.update(this::update, userRecord, completer);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5709733+01:00", comments="Source Table: user")
    static UpdateDSL updateAllColumns(UserRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalTo(row::getId)
                .set(uuid).equalTo(row::getUuid)
                .set(name).equalTo(row::getName)
                .set(surname).equalTo(row::getSurname)
                .set(username).equalTo(row::getUsername)
                .set(password).equalTo(row::getPassword)
                .set(email).equalTo(row::getEmail)
                .set(language).equalTo(row::getLanguage)
                .set(timezone).equalTo(row::getTimezone)
                .set(roles).equalTo(row::getRoles)
                .set(creationTime).equalTo(row::getCreationTime)
                .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
                .set(terminationTime).equalTo(row::getTerminationTime)
                .set(institutionId).equalTo(row::getInstitutionId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5729712+01:00", comments="Source Table: user")
    static UpdateDSL updateSelectiveColumns(UserRecord row, UpdateDSL dsl) {
        return dsl.set(id).equalToWhenPresent(row::getId)
                .set(uuid).equalToWhenPresent(row::getUuid)
                .set(name).equalToWhenPresent(row::getName)
                .set(surname).equalToWhenPresent(row::getSurname)
                .set(username).equalToWhenPresent(row::getUsername)
                .set(password).equalToWhenPresent(row::getPassword)
                .set(email).equalToWhenPresent(row::getEmail)
                .set(language).equalToWhenPresent(row::getLanguage)
                .set(timezone).equalToWhenPresent(row::getTimezone)
                .set(roles).equalToWhenPresent(row::getRoles)
                .set(creationTime).equalToWhenPresent(row::getCreationTime)
                .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
                .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
                .set(institutionId).equalToWhenPresent(row::getInstitutionId);
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.5744822+01:00", comments="Source Table: user")
    default int updateByPrimaryKey(UserRecord row) {
        return update(c ->
            c.set(uuid).equalTo(row::getUuid)
            .set(name).equalTo(row::getName)
            .set(surname).equalTo(row::getSurname)
            .set(username).equalTo(row::getUsername)
            .set(password).equalTo(row::getPassword)
            .set(email).equalTo(row::getEmail)
            .set(language).equalTo(row::getLanguage)
            .set(timezone).equalTo(row::getTimezone)
            .set(roles).equalTo(row::getRoles)
            .set(creationTime).equalTo(row::getCreationTime)
            .set(lastUpdateTime).equalTo(row::getLastUpdateTime)
            .set(terminationTime).equalTo(row::getTerminationTime)
            .set(institutionId).equalTo(row::getInstitutionId)
            .where(id, isEqualTo(row::getId))
        );
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.575493+01:00", comments="Source Table: user")
    default int updateByPrimaryKeySelective(UserRecord row) {
        return update(c ->
            c.set(uuid).equalToWhenPresent(row::getUuid)
            .set(name).equalToWhenPresent(row::getName)
            .set(surname).equalToWhenPresent(row::getSurname)
            .set(username).equalToWhenPresent(row::getUsername)
            .set(password).equalToWhenPresent(row::getPassword)
            .set(email).equalToWhenPresent(row::getEmail)
            .set(language).equalToWhenPresent(row::getLanguage)
            .set(timezone).equalToWhenPresent(row::getTimezone)
            .set(roles).equalToWhenPresent(row::getRoles)
            .set(creationTime).equalToWhenPresent(row::getCreationTime)
            .set(lastUpdateTime).equalToWhenPresent(row::getLastUpdateTime)
            .set(terminationTime).equalToWhenPresent(row::getTerminationTime)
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
                        .from(userRecord);
    }
}