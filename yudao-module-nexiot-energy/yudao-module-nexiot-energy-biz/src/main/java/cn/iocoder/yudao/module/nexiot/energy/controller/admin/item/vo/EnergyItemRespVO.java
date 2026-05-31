package cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源分项 Response VO")
@Data
public class EnergyItemRespVO {

    @Schema(description = "分项编号", example = "1")
    private Long id;

    @Schema(description = "父分项编号", example = "0")
    private Long parentId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "分项编码", example = "LIGHTING")
    private String code;

    @Schema(description = "分项名称", example = "照明")
    private String name;

    @Schema(description = "排序", example = "10")
    private Integer sort;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "照明用能")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "子节点")
    private List<EnergyItemRespVO> children;
}
