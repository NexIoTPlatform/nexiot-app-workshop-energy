package cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源空间 Response VO")
@Data
public class EnergySpaceRespVO {

    @Schema(description = "空间编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "父空间编号", example = "0")
    private Long parentId;

    @Schema(description = "空间类型", example = "BUILDING")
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

    @Schema(description = "备注", example = "总部 A 栋")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "子节点")
    private List<EnergySpaceRespVO> children;
}
