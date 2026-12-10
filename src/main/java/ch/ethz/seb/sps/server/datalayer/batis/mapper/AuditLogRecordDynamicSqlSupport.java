package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class AuditLogRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6792862+01:00", comments="Source Table: audit_log")
    public static final AuditLogRecord auditLogRecord = new AuditLogRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source field: audit_log.id")
    public static final SqlColumn<Long> id = auditLogRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source field: audit_log.user_uuid")
    public static final SqlColumn<String> userUuid = auditLogRecord.userUuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source field: audit_log.timestamp")
    public static final SqlColumn<Long> timestamp = auditLogRecord.timestamp;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source field: audit_log.activity_type")
    public static final SqlColumn<String> activityType = auditLogRecord.activityType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source field: audit_log.entity_type")
    public static final SqlColumn<String> entityType = auditLogRecord.entityType;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source field: audit_log.entity_id")
    public static final SqlColumn<Long> entityId = auditLogRecord.entityId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source field: audit_log.message")
    public static final SqlColumn<String> message = auditLogRecord.message;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6802866+01:00", comments="Source Table: audit_log")
    public static final class AuditLogRecord extends AliasableSqlTable<AuditLogRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> userUuid = column("user_uuid", JDBCType.VARCHAR).withJavaProperty("userUuid");

        public final SqlColumn<Long> timestamp = column("timestamp", JDBCType.BIGINT).withJavaProperty("timestamp");

        public final SqlColumn<String> activityType = column("activity_type", JDBCType.VARCHAR).withJavaProperty("activityType");

        public final SqlColumn<String> entityType = column("entity_type", JDBCType.VARCHAR).withJavaProperty("entityType");

        public final SqlColumn<Long> entityId = column("entity_id", JDBCType.BIGINT).withJavaProperty("entityId");

        public final SqlColumn<String> message = column("message", JDBCType.VARCHAR).withJavaProperty("message");

        public AuditLogRecord() {
            super("audit_log", AuditLogRecord::new);
        }
    }
}