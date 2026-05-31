package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源费率策略新增/修改 Request VO")
@Data
public class EnergyTariffPolicySaveReqVO {

    @Schema(description = "策略编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "策略名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "园区电价")
    @NotBlank(message = "策略名称不能为空")
    private String policyName;

    @Schema(description = "定价模式", requiredMode = Schema.RequiredMode.REQUIRED, example = "single")
    @NotBlank(message = "定价模式不能为空")
    private String pricingMode;

    @Schema(description = "单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "0.75600000")
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0", inclusive = true, message = "单价不能小于 0")
    private BigDecimal priceValue;

    @Schema(description = "阶梯价配置 JSON", example = "[{\"start\":0,\"end\":1000,\"price\":0.6},{\"start\":1000,\"price\":0.8}]")
    private String ladderConfigJson;

    @Schema(description = "需量单价", example = "40.00000000")
    @DecimalMin(value = "0", inclusive = true, message = "需量单价不能小于 0")
    private BigDecimal demandPrice;

    @Schema(description = "容量单价", example = "30.00000000")
    @DecimalMin(value = "0", inclusive = true, message = "容量单价不能小于 0")
    private BigDecimal capacityPrice;

    @Schema(description = "税率，百分比", example = "13.0000")
    @DecimalMin(value = "0", inclusive = true, message = "税率不能小于 0")
    private BigDecimal taxRate;

    @Schema(description = "计费周期 day/month", example = "month")
    private String billingCycle;

    @Schema(description = "币种", example = "CNY")
    private String currencyCode;

    @Schema(description = "生效开始时间", example = "2026-04-19T00:00:00")
    private LocalDateTime effectiveStartTime;

    @Schema(description = "生效结束时间", example = "2026-12-31T23:59:59")
    private LocalDateTime effectiveEndTime;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "站点电价基线")
    private String remark;
}
