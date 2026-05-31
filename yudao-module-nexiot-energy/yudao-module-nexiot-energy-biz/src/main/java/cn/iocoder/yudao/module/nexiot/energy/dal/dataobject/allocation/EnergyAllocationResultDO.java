package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation;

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
 * 能源分摊结果 DO。
 */
@TableName("nexiot_energy_allocation_result")
@KeySequence("nexiot_energy_allocation_result_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyAllocationResultDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long ruleId;
    private Long siteId;
    private String ruleCode;
    private String ruleName;
    private String energyType;
    private String statGranularity;
    private LocalDate periodDate;
    private String sourceType;
    private Long sourceId;
    private Long targetSpaceId;
    private String allocationMethod;
    private BigDecimal allocationRatio;
    private BigDecimal sourceUsageValue;
    private BigDecimal allocatedUsageValue;
    private BigDecimal allocatedCostValue;
    private BigDecimal allocatedCarbonValue;
    private Integer qualityStatus;
    private String remark;
}
