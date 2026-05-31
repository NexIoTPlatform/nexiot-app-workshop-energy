package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源用量空间树 Response VO")
@Data
public class EnergyUsageSpaceTreeRespVO {

    @Schema(description = "空间编号", example = "1")
    private Long id;

    @Schema(description = "节点 Key", example = "SPACE:1")
    private String nodeKey;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "父空间编号", example = "0")
    private Long parentId;

    @Schema(description = "空间类型 CAMPUS/BUILDING/FLOOR/ROOM/AREA", example = "BUILDING")
    private String spaceType;

    @Schema(description = "空间编码", example = "BUILDING_A")
    private String code;

    @Schema(description = "空间名称", example = "A栋")
    private String name;

    @Schema(description = "空间路径", example = "/1/2")
    private String path;

    @Schema(description = "排序", example = "10")
    private Integer sort;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "直属表计数", example = "3")
    private Long meterCount;

    @Schema(description = "子节点")
    private List<EnergyUsageSpaceTreeRespVO> children = new ArrayList<>();
}
