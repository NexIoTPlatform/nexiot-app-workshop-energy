package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源费率策略 Response VO")
@Data
public class EnergyTariffPolicyRespVO {

    @Schema(description = "策略编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "策略名称", example = "园区电价")
    private String policyName;

    @Schema(description = "定价模式", example = "single")
    private String pricingMode;

    @Schema(description = "单价", example = "0.75600000")
    private BigDecimal priceValue;

    @Schema(description = "阶梯价配置 JSON")
    private String ladderConfigJson;

    @Schema(description = "需量单价")
    private BigDecimal demandPrice;

    @Schema(description = "容量单价")
    private BigDecimal capacityPrice;

    @Schema(description = "税率，百分比")
    private BigDecimal taxRate;

    @Schema(description = "计费周期 day/month")
    private String billingCycle;

    @Schema(description = "币种", example = "CNY")
    private String currencyCode;

    @Schema(description = "生效开始时间")
    private LocalDateTime effectiveStartTime;

    @Schema(description = "生效结束时间")
    private LocalDateTime effectiveEndTime;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "站点电价基线")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
