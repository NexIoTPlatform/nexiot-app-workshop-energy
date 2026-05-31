package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源分摊规则 DO。
 */
@TableName("nexiot_energy_allocation_rule")
@KeySequence("nexiot_energy_allocation_rule_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyAllocationRuleDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private String ruleCode;
    private String ruleName;
    private String energyType;
    private String statGranularity;
    private String sourceType;
    private Long sourceId;
    private String allocationMethod;
    private String targetConfigJson;
    private LocalDate effectiveStartDate;
    private LocalDate effectiveEndDate;
    private Integer status;
    private String remark;
}
