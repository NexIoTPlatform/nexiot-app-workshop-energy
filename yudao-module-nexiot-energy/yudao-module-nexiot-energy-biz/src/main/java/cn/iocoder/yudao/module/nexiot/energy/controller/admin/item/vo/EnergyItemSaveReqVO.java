package cn.iocoder.yudao.module.nexiot.energy.controller.admin.item.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 能源分项新增/修改 Request VO")
@Data
public class EnergyItemSaveReqVO {

    @Schema(description = "分项编号", example = "1")
    private Long id;

    @Schema(description = "父分项编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "父分项不能为空")
    private Long parentId;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "分项编码。为空时系统自动生成", example = "LIGHTING")
    private String code;

    @Schema(description = "分项名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "照明")
    @NotBlank(message = "分项名称不能为空")
    private String name;

    @Schema(description = "排序", example = "10")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "照明用能")
    private String remark;
}
