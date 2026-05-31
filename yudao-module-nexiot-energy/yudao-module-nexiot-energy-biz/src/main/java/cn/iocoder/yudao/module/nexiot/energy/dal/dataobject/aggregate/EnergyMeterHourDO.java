package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate;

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
 * 能源表计小时聚合 DO。
 */
@TableName("nexiot_energy_meter_hour")
@KeySequence("nexiot_energy_meter_hour_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyMeterHourDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long meterId;
    private LocalDateTime statTime;
    private String energyType;
    private BigDecimal usageValue;
    private BigDecimal startValue;
    private BigDecimal endValue;
    private BigDecimal avgValue;
    private BigDecimal maxValue;
    private BigDecimal minValue;
    private BigDecimal costValue;
    private BigDecimal carbonValue;
    private Integer qualityStatus;
}
