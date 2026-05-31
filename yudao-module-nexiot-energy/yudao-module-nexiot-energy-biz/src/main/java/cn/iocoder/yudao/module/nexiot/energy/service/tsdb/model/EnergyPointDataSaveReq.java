package cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 保存能源测点数据的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnergyPointDataSaveReq {

    private String storagePolicy;
    private Long tenantId;
    private Long siteId;
    private Long meterId;
    private Long pointId;
    private Long configId;
    private String productKey;
    private String deviceId;
    private String propertyCode;
    private String metricCode;
    private LocalDateTime sampleTime;
    private LocalDateTime sampleTimeUtc;
    private Integer utcOffsetMinutes;
    private BigDecimal rawValue;
    private BigDecimal normalizedValue;
    private Integer qualityStatus;
    private String sourceType;
    private String sourceTraceId;
    private String extraJson;
}
