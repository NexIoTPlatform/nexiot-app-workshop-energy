package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 能源峰平谷模板生成 Response VO")
@Data
public class EnergyTariffPeriodTemplateRespVO {

    @Schema(description = "站点编号，为空表示全局默认", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "模板编码", example = "commercial_24h_default")
    private String templateCode;

    @Schema(description = "模板规则总数", example = "6")
    private Integer totalCount;

    @Schema(description = "删除旧规则数", example = "0")
    private Integer deletedCount;

    @Schema(description = "新增规则数", example = "6")
    private Integer createdCount;
}
