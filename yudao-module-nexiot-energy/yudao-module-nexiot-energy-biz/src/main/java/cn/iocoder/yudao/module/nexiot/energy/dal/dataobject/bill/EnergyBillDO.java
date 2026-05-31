package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源账单 DO。
 */
@TableName("nexiot_energy_bill")
@KeySequence("nexiot_energy_bill_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyBillDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private String billNo;
    private String billName;
    private String energyType;
    private LocalDate billMonth;
    private String billStatus;
    private BigDecimal baseUsageValue;
    private BigDecimal baseCostValue;
    private BigDecimal baseCarbonValue;
    private BigDecimal allocationUsageValue;
    private BigDecimal allocationCostValue;
    private BigDecimal allocationCarbonValue;
    private BigDecimal adjustmentCostValue;
    private BigDecimal demandCostValue;
    private BigDecimal capacityCostValue;
    private BigDecimal powerFactorCostValue;
    private BigDecimal lossCostValue;
    private BigDecimal totalUsageValue;
    private BigDecimal totalCostValue;
    private BigDecimal totalCarbonValue;
    private Integer detailCount;
    private LocalDateTime confirmedTime;
    private Long confirmedUserId;
    private String confirmedUserName;
    private String remark;
}
