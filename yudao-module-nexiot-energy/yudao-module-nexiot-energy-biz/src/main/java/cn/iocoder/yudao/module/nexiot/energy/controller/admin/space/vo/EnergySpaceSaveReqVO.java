package cn.iocoder.yudao.module.nexiot.energy.controller.admin.space.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 能源空间新增/修改 Request VO")
@Data
public class EnergySpaceSaveReqVO {

    @Schema(description = "空间编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "站点不能为空")
    private Long siteId;

    @Schema(description = "父空间编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "父空间不能为空")
    private Long parentId;

    @Schema(description = "空间类型", example = "BUILDING")
    private String spaceType;

    @Schema(description = "空间编码。为空时系统自动生成", example = "BUILDING_A")
    private String code;

    @Schema(description = "空间名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "A栋")
    @NotBlank(message = "空间名称不能为空")
    private String name;

    @Schema(description = "排序", example = "10")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "总部 A 栋")
    private String remark;
}
