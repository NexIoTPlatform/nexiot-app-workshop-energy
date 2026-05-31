package cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 查询能源测点数据的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnergyPointDataQueryReq {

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
    private String sourceType;
    private String keyword;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer limit;
    private Integer pageNo;
    private Integer pageSize;
    private Boolean desc;
}
