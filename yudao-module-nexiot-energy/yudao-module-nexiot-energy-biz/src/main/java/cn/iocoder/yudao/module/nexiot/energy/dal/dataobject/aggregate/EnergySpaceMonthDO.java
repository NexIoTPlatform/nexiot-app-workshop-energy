package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源空间月聚合 DO。
 */
@TableName("nexiot_energy_space_month")
@KeySequence("nexiot_energy_space_month_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergySpaceMonthDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private Long spaceId;
    private LocalDate statMonth;
    private String energyType;
    private String unit;
    private BigDecimal usageValue;
    private BigDecimal costValue;
    private BigDecimal carbonValue;
    private BigDecimal peakValue;
    private BigDecimal flatValue;
    private BigDecimal valleyValue;
    private Integer qualityStatus;
}
