package cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 能源分摊规则分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergyAllocationRulePageReqVO extends PageParam {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "规则编码", example = "COMMON_POWER")
    private String ruleCode;

    @Schema(description = "规则名称", example = "公区电费分摊")
    private String ruleName;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "统计粒度 day/month", example = "month")
    private String statGranularity;

    @Schema(description = "分摊方式 fixed_ratio/usage_ratio/equal", example = "usage_ratio")
    private String allocationMethod;

    @Schema(description = "状态", example = "1")
    private Integer status;
}
