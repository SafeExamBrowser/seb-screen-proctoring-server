package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ScreenshotDataLiveCacheRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6662602+01:00", comments="Source Table: screenshot_data_live_cache")
    public static final ScreenshotDataLiveCacheRecord screenshotDataLiveCacheRecord = new ScreenshotDataLiveCacheRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6662602+01:00", comments="Source field: screenshot_data_live_cache.id")
    public static final SqlColumn<Long> id = screenshotDataLiveCacheRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6662602+01:00", comments="Source field: screenshot_data_live_cache.session_uuid")
    public static final SqlColumn<String> sessionUuid = screenshotDataLiveCacheRecord.sessionUuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6662602+01:00", comments="Source field: screenshot_data_live_cache.id_latest_ssd")
    public static final SqlColumn<Long> idLatestSsd = screenshotDataLiveCacheRecord.idLatestSsd;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6662602+01:00", comments="Source Table: screenshot_data_live_cache")
    public static final class ScreenshotDataLiveCacheRecord extends AliasableSqlTable<ScreenshotDataLiveCacheRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<String> sessionUuid = column("session_uuid", JDBCType.VARCHAR).withJavaProperty("sessionUuid");

        public final SqlColumn<Long> idLatestSsd = column("id_latest_ssd", JDBCType.BIGINT).withJavaProperty("idLatestSsd");

        public ScreenshotDataLiveCacheRecord() {
            super("screenshot_data_live_cache", ScreenshotDataLiveCacheRecord::new);
        }
    }
}