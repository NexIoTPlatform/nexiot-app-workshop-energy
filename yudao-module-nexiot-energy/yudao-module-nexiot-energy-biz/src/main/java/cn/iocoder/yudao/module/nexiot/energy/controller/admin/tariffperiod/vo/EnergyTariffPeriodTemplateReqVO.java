package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "管理后台 - 能源峰平谷模板生成 Request VO")
@Data
public class EnergyTariffPeriodTemplateReqVO {

    @Schema(description = "站点编号，为空表示全局默认", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "模板编码", example = "commercial_24h_default")
    private String templateCode;

    @Schema(description = "是否覆盖同范围已有规则", example = "true")
    private Boolean overwrite;
}
