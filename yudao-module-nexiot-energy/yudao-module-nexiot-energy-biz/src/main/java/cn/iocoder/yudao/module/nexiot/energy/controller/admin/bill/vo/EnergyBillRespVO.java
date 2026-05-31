package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单 Response VO")
@Data
public class EnergyBillRespVO {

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
    private LocalDateTime createTime;
}
