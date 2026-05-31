package cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Schema(description = "管理后台 - 能源分摊规则新增/修改 Request VO")
@Data
public class EnergyAllocationRuleSaveReqVO {

    @Schema(description = "规则编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "站点不能为空")
    private Long siteId;

    @Schema(description = "规则编码。为空时系统自动生成", example = "COMMON_POWER")
    private String ruleCode;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "公区电费分摊")
    @NotBlank(message = "规则名称不能为空")
    private String ruleName;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "统计粒度 day/month", requiredMode = Schema.RequiredMode.REQUIRED, example = "month")
    @NotBlank(message = "统计粒度不能为空")
    private String statGranularity;

    @Schema(description = "来源类型 meter/space", requiredMode = Schema.RequiredMode.REQUIRED, example = "meter")
    @NotBlank(message = "来源类型不能为空")
    private String sourceType;

    @Schema(description = "来源编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "来源编号不能为空")
    private Long sourceId;

    @Schema(description = "分摊方式 fixed_ratio/usage_ratio/equal", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "usage_ratio")
    @NotBlank(message = "分摊方式不能为空")
    private String allocationMethod;

    @Schema(description = "目标空间配置 JSON",
            example = "[{\"spaceId\":1,\"ratio\":60},{\"spaceId\":2,\"ratio\":40}]")
    private String targetConfigJson;

    @Schema(description = "生效开始日期", example = "2026-01-01")
    private LocalDate effectiveStartDate;

    @Schema(description = "生效结束日期", example = "2026-12-31")
    private LocalDate effectiveEndDate;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "按空间月用量占比分摊")
    private String remark;
}
