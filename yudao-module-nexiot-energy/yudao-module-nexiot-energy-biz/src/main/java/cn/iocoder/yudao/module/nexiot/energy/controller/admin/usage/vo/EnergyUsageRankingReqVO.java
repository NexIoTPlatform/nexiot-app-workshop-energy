package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Schema(description = "管理后台 - 能源用量排行 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class EnergyUsageRankingReqVO extends EnergyUsageRangeReqVO {

    @Schema(description = "父空间编号", example = "2")
    private Long parentId;

    @Schema(description = "空间类型 CAMPUS/BUILDING/FLOOR/ROOM/AREA", example = "ROOM")
    private String spaceType;

    @Schema(description = "返回条数", example = "10")
    private Integer limit;
}
