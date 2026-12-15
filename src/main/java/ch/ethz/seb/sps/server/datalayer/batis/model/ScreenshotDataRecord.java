package ch.ethz.seb.sps.server.datalayer.batis.model;

import jakarta.annotation.Generated;

public class ScreenshotDataRecord {
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.id")
    private Long id;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.session_uuid")
    private String sessionUuid;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.timestamp")
    private Long timestamp;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.image_format")
    private Integer imageFormat;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.meta_data")
    private String metaData;

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source Table: screenshot_data")
    public ScreenshotDataRecord(Long id, String sessionUuid, Long timestamp, Integer imageFormat, String metaData) {
        this.id = id;
        this.sessionUuid = sessionUuid;
        this.timestamp = timestamp;
        this.imageFormat = imageFormat;
        this.metaData = metaData;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source Table: screenshot_data")
    public ScreenshotDataRecord() {
        super();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.id")
    public Long getId() {
        return id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.id")
    public void setId(Long id) {
        this.id = id;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.session_uuid")
    public String getSessionUuid() {
        return sessionUuid;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.session_uuid")
    public void setSessionUuid(String sessionUuid) {
        this.sessionUuid = sessionUuid == null ? null : sessionUuid.trim();
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.timestamp")
    public Long getTimestamp() {
        return timestamp;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.timestamp")
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.image_format")
    public Integer getImageFormat() {
        return imageFormat;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.image_format")
    public void setImageFormat(Integer imageFormat) {
        this.imageFormat = imageFormat;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.meta_data")
    public String getMetaData() {
        return metaData;
    }

    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source field: screenshot_data.meta_data")
    public void setMetaData(String metaData) {
        this.metaData = metaData == null ? null : metaData.trim();
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6622529+01:00", comments="Source Table: screenshot_data")
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", sessionUuid=").append(sessionUuid);
        sb.append(", timestamp=").append(timestamp);
        sb.append(", imageFormat=").append(imageFormat);
        sb.append(", metaData=").append(metaData);
        sb.append("]");
        return sb.toString();
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6632603+01:00", comments="Source Table: screenshot_data")
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ScreenshotDataRecord other = (ScreenshotDataRecord) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getSessionUuid() == null ? other.getSessionUuid() == null : this.getSessionUuid().equals(other.getSessionUuid()))
            && (this.getTimestamp() == null ? other.getTimestamp() == null : this.getTimestamp().equals(other.getTimestamp()))
            && (this.getImageFormat() == null ? other.getImageFormat() == null : this.getImageFormat().equals(other.getImageFormat()))
            && (this.getMetaData() == null ? other.getMetaData() == null : this.getMetaData().equals(other.getMetaData()));
    }

    @Override
    @Generated(value="org.mybatis.generator.api.MyBatisGenerator", date="2026-12-10T09:28:09.6632603+01:00", comments="Source Table: screenshot_data")
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getSessionUuid() == null) ? 0 : getSessionUuid().hashCode());
        result = prime * result + ((getTimestamp() == null) ? 0 : getTimestamp().hashCode());
        result = prime * result + ((getImageFormat() == null) ? 0 : getImageFormat().hashCode());
        result = prime * result + ((getMetaData() == null) ? 0 : getMetaData().hashCode());
        return result;
    }
}