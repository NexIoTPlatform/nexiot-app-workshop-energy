package cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源存储策略 Response VO")
@Data
public class EnergyStorageConfigRespVO {

    @Schema(description = "配置编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "策略编码", example = "mysql")
    private String policyCode;

    @Schema(description = "配置 JSON", example = "{\"table\":\"nexiot_energy_point_data\"}")
    private String configJson;

    @Schema(description = "是否默认", example = "true")
    private Boolean isDefault;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "园区默认走 MySQL")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
