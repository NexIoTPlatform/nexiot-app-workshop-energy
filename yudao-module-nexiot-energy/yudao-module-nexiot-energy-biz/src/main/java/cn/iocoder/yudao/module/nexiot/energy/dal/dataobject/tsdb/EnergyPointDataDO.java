package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tsdb;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源测点原始数据表。
 */
@TableName("nexiot_energy_point_data")
@KeySequence("nexiot_energy_point_data_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyPointDataDO extends TenantBaseDO {

    @TableId
    private Long id;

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
