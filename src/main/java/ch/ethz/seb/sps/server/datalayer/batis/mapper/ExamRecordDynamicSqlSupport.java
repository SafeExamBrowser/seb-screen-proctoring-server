package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ExamRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source Table: exam")
    public static final ExamRecord examRecord = new ExamRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.id")
    public static final SqlColumn<Long> id = examRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.uuid")
    public static final SqlColumn<String> uuid = examRecord.uuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.name")
    public static final SqlColumn<String> name = examRecord.name;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.description")
    public static final SqlColumn<String> description = examRecord.description;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.url")
    public static final SqlColumn<String> url = examRecord.url;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.type")
    public static final SqlColumn<String> type = examRecord.type;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.owner")
    public static final SqlColumn<String> owner = examRecord.owner;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.supporter")
    public static final SqlColumn<String> supporter = examRecord.supporter;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.creation_time")
    public static final SqlColumn<Long> creationTime = examRecord.creationTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.last_update_time")
    public static final SqlColumn<Long> lastUpdateTime = examRecord.lastUpdateTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.termination_time")
    public static final SqlColumn<Long> terminationTime = examRecord.terminationTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.start_time")
    public static final SqlColumn<Long> startTime = examRecord.startTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.end_time")
    public static final SqlColumn<Long> endTime = examRecord.endTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source field: exam.institution_id")
    public static final SqlColumn<Long> institutionId = examRecord.institutionId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6470933+01:00", comments="Source Table: exam")
    public static final class ExamRecord extends AliasableSqlTable<ExamRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> uuid = column("uuid", JDBCType.VARCHAR).withJavaProperty("uuid");

        public final SqlColumn<String> name = column("name", JDBCType.VARCHAR).withJavaProperty("name");

        public final SqlColumn<String> description = column("description", JDBCType.VARCHAR).withJavaProperty("description");

        public final SqlColumn<String> url = column("url", JDBCType.VARCHAR).withJavaProperty("url");

        public final SqlColumn<String> type = column("type", JDBCType.VARCHAR).withJavaProperty("type");

        public final SqlColumn<String> owner = column("owner", JDBCType.VARCHAR).withJavaProperty("owner");

        public final SqlColumn<String> supporter = column("supporter", JDBCType.VARCHAR).withJavaProperty("supporter");

        public final SqlColumn<Long> creationTime = column("creation_time", JDBCType.BIGINT).withJavaProperty("creationTime");

        public final SqlColumn<Long> lastUpdateTime = column("last_update_time", JDBCType.BIGINT).withJavaProperty("lastUpdateTime");

        public final SqlColumn<Long> terminationTime = column("termination_time", JDBCType.BIGINT).withJavaProperty("terminationTime");

        public final SqlColumn<Long> startTime = column("start_time", JDBCType.BIGINT).withJavaProperty("startTime");

        public final SqlColumn<Long> endTime = column("end_time", JDBCType.BIGINT).withJavaProperty("endTime");

        public final SqlColumn<Long> institutionId = column("institution_id", JDBCType.BIGINT).withJavaProperty("institutionId");

        public ExamRecord() {
            super("exam", ExamRecord::new);
        }
    }
}