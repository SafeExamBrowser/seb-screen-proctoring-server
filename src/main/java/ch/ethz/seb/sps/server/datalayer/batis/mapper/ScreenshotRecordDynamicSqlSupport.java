package ch.ethz.seb.sps.server.datalayer.batis.mapper;

import jakarta.annotation.Generated;
import java.sql.JDBCType;
import org.mybatis.dynamic.sql.AliasableSqlTable;
import org.mybatis.dynamic.sql.SqlColumn;

public final class ScreenshotRecordDynamicSqlSupport {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.669653+01:00", comments="Source Table: screenshot")
    public static final ScreenshotRecord screenshotRecord = new ScreenshotRecord();

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.669653+01:00", comments="Source field: screenshot.id")
    public static final SqlColumn<Long> id = screenshotRecord.id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.669653+01:00", comments="Source field: screenshot.image")
    public static final SqlColumn<byte[]> image = screenshotRecord.image;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.669653+01:00", comments="Source Table: screenshot")
    public static final class ScreenshotRecord extends AliasableSqlTable<ScreenshotRecord> {
        public final SqlColumn<Long> id = column("id", JDBCType.BIGINT).withJavaProperty("id");

        public final SqlColumn<byte[]> image = column("image", JDBCType.BLOB).withJavaProperty("image");

        public ScreenshotRecord() {
            super("screenshot", ScreenshotRecord::new);
        }
    }
}