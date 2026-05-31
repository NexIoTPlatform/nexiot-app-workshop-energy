package cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Schema(description = "管理后台 - 能源碳排系数新增/修改 Request VO")
@Data
public class EnergyCarbonFactorSaveReqVO {

    @Schema(description = "系数编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "碳排系数", requiredMode = Schema.RequiredMode.REQUIRED, example = "0.57000000")
    @NotNull(message = "碳排系数不能为空")
    @DecimalMin(value = "0", inclusive = true, message = "碳排系数不能小于 0")
    private BigDecimal factorValue;

    @Schema(description = "系数单位", example = "kgCO2e/kWh")
    private String factorUnit;

    @Schema(description = "生效日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-04-19")
    @NotNull(message = "生效日期不能为空")
    private LocalDate effectiveDate;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "上海区域基线")
    private String remark;
}
