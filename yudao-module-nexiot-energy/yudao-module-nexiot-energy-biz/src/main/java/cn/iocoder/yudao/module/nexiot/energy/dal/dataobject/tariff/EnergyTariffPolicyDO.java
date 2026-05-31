package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariff;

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
 * 能源费率策略 DO。
 */
@TableName("nexiot_energy_tariff_policy")
@KeySequence("nexiot_energy_tariff_policy_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyTariffPolicyDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private String energyType;
    private String policyName;
    private String pricingMode;
    private BigDecimal priceValue;
    private String ladderConfigJson;
    private BigDecimal demandPrice;
    private BigDecimal capacityPrice;
    private BigDecimal taxRate;
    private String billingCycle;
    private String currencyCode;
    private LocalDateTime effectiveStartTime;
    private LocalDateTime effectiveEndTime;
    private Integer status;
    private String remark;
}
