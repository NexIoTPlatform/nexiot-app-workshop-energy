package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariffperiod;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源峰平谷时段 DO。
 */
@TableName("nexiot_energy_tariff_period")
@KeySequence("nexiot_energy_tariff_period_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyTariffPeriodDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private String energyType;
    private String periodType;
    private String periodName;
    private String dayType;
    private Integer seasonStartMonth;
    private Integer seasonEndMonth;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal priceValue;
    private String currencyCode;
    private LocalDateTime effectiveStartTime;
    private LocalDateTime effectiveEndTime;
    private Integer status;
    private String remark;
}
