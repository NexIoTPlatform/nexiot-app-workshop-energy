package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 能源表计卡片摘要 Response VO")
@Data
public class EnergyMeterCardSummaryRespVO {

    @Schema(description = "筛选后的表计总数", example = "120")
    private Long totalCount;

    @Schema(description = "启用表计数", example = "118")
    private Long enabledCount;

    @Schema(description = "电表数", example = "80")
    private Long electricityCount;

    @Schema(description = "水表数", example = "40")
    private Long waterCount;

    @Schema(description = "已绑定读数映射的表计数", example = "116")
    private Long mappedMeterCount;

    @Schema(description = "有读数的表计数", example = "112")
    private Long readingMeterCount;

    @Schema(description = "绑定设备数，按 productKey + deviceId 去重", example = "116")
    private Long deviceCount;

    @Schema(description = "在线设备数，按 productKey + deviceId 去重", example = "98")
    private Long onlineDeviceCount;
}
