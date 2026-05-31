package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源表计初始化/修正读数 Response VO")
@Data
public class EnergyMeterReadingCorrectionRespVO {

    @Schema(description = "写入的原始读数编号", example = "100")
    private Long pointDataId;

    @Schema(description = "表计编号", example = "1")
    private Long meterId;

    @Schema(description = "累计量测点编号", example = "10")
    private Long pointId;

    @Schema(description = "指标编码", example = "total_energy")
    private String metricCode;

    @Schema(description = "读数", example = "12345.67000000")
    private BigDecimal readingValue;

    @Schema(description = "读数时间")
    private LocalDateTime sampleTime;

    @Schema(description = "UTC 读数时间")
    private LocalDateTime sampleTimeUtc;

    @Schema(description = "UTC 偏移分钟", example = "480")
    private Integer utcOffsetMinutes;

    @Schema(description = "来源类型", example = "manual_initialize")
    private String sourceType;

    @Schema(description = "是否已触发聚合刷新", example = "true")
    private Boolean aggregationRefreshed;

    @Schema(description = "聚合刷新提示", example = "已刷新该表计小时、日、月及空间/分项聚合")
    private String aggregationRefreshHint;
}
