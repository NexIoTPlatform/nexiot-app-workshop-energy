package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter;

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
 * 能源表计 DO。
 */
@TableName("nexiot_energy_meter")
@KeySequence("nexiot_energy_meter_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyMeterDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private Long spaceId;
    private Long itemId;
    private String meterCode;
    private String meterName;
    private String meterType;
    private String energyType;
    private String brand;
    private String model;
    private String serialNo;
    private String meterRole;
    private Long parentMeterId;
    private String formulaExpression;
    private BigDecimal lossRateWarnThreshold;
    private String collectMode;
    private String calcMode;
    private String unit;
    private BigDecimal multiplier;
    private BigDecimal rolloverMaxValue;
    private BigDecimal hourlyUsageWarnThreshold;
    private LocalDateTime installTime;
    private Integer status;
    private String remark;
}
