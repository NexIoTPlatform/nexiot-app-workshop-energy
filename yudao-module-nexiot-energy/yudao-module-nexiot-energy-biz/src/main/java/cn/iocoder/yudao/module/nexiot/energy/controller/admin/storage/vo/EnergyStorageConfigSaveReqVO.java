package cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 能源存储策略新增/修改 Request VO")
@Data
public class EnergyStorageConfigSaveReqVO {

    @Schema(description = "配置编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "策略编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "mysql")
    @NotBlank(message = "策略编码不能为空")
    private String policyCode;

    @Schema(description = "配置 JSON", example = "{\"table\":\"nexiot_energy_point_data\"}")
    private String configJson;

    @Schema(description = "是否默认", example = "true")
    private Boolean isDefault;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "园区默认走 MySQL")
    private String remark;
}
