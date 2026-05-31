package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 能源空间对比 Response VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class EnergyUsageCompareRespVO extends EnergyUsageSummaryRespVO {

    @Schema(description = "空间名称", example = "A栋")
    private String spaceName;

    @Schema(description = "空间类型", example = "BUILDING")
    private String spaceType;
}
