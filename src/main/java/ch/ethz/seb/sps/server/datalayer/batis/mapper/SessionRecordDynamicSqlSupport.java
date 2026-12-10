package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class SessionRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6570144+01:00", comments="Source Table: session")
    public static final SessionRecord sessionRecord = new SessionRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6570144+01:00", comments="Source field: session.id")
    public static final SqlColumn<Long> id = sessionRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6570144+01:00", comments="Source field: session.group_id")
    public static final SqlColumn<Long> groupId = sessionRecord.groupId;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.uuid")
    public static final SqlColumn<String> uuid = sessionRecord.uuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.image_format")
    public static final SqlColumn<Integer> imageFormat = sessionRecord.imageFormat;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.client_name")
    public static final SqlColumn<String> clientName = sessionRecord.clientName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.client_ip")
    public static final SqlColumn<String> clientIp = sessionRecord.clientIp;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.client_machine_name")
    public static final SqlColumn<String> clientMachineName = sessionRecord.clientMachineName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.client_os_name")
    public static final SqlColumn<String> clientOsName = sessionRecord.clientOsName;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.client_version")
    public static final SqlColumn<String> clientVersion = sessionRecord.clientVersion;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.creation_time")
    public static final SqlColumn<Long> creationTime = sessionRecord.creationTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.last_update_time")
    public static final SqlColumn<Long> lastUpdateTime = sessionRecord.lastUpdateTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.termination_time")
    public static final SqlColumn<Long> terminationTime = sessionRecord.terminationTime;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.encryption_key")
    public static final SqlColumn<String> encryptionKey = sessionRecord.encryptionKey;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6580243+01:00", comments="Source field: session.store_encryption_key")
    public static final SqlColumn<String> storeEncryptionKey = sessionRecord.storeEncryptionKey;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6570144+01:00", comments="Source Table: session")
    public static final class SessionRecord extends AliasableSqlTable<SessionRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<Long> groupId = column("group_id", JDBCType.BIGINT).withJavaProperty("groupId");

        public final SqlColumn<String> uuid = column("uuid", JDBCType.VARCHAR).withJavaProperty("uuid");

        public final SqlColumn<Integer> imageFormat = column("image_format", JDBCType.INTEGER).withJavaProperty("imageFormat");

        public final SqlColumn<String> clientName = column("client_name", JDBCType.VARCHAR).withJavaProperty("clientName");

        public final SqlColumn<String> clientIp = column("client_ip", JDBCType.VARCHAR).withJavaProperty("clientIp");

        public final SqlColumn<String> clientMachineName = column("client_machine_name", JDBCType.VARCHAR).withJavaProperty("clientMachineName");

        public final SqlColumn<String> clientOsName = column("client_os_name", JDBCType.VARCHAR).withJavaProperty("clientOsName");

        public final SqlColumn<String> clientVersion = column("client_version", JDBCType.VARCHAR).withJavaProperty("clientVersion");

        public final SqlColumn<Long> creationTime = column("creation_time", JDBCType.BIGINT).withJavaProperty("creationTime");

        public final SqlColumn<Long> lastUpdateTime = column("last_update_time", JDBCType.BIGINT).withJavaProperty("lastUpdateTime");

        public final SqlColumn<Long> terminationTime = column("termination_time", JDBCType.BIGINT).withJavaProperty("terminationTime");

        public final SqlColumn<String> encryptionKey = column("encryption_key", JDBCType.VARCHAR).withJavaProperty("encryptionKey");

        public final SqlColumn<String> storeEncryptionKey = column("store_encryption_key", JDBCType.VARCHAR).withJavaProperty("storeEncryptionKey");

        public SessionRecord() {
            super("session", SessionRecord::new);
        }
    }
}