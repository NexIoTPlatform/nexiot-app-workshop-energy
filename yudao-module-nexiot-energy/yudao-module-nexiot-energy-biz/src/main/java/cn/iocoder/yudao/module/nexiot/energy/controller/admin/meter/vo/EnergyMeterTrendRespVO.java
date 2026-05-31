package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源表计趋势 Response VO")
@Data
public class EnergyMeterTrendRespVO {

    @Schema(description = "表计编号", example = "1")
    private Long meterId;

    @Schema(description = "表计名称", example = "1# 总电表")
    private String meterName;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "单位", example = "kWh")
    private String unit;

    @Schema(description = "范围", example = "last7")
    private String range;

    @Schema(description = "统计粒度 hour/day/month", example = "day")
    private String statGranularity;

    @Schema(description = "起始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;

    @Schema(description = "趋势明细")
    private List<Row> rows;

    @Data
    public static class Row {

        @Schema(description = "前端展示周期", example = "2026-05-29")
        private String period;

        @Schema(description = "小时粒度周期")
        private LocalDateTime periodTime;

        @Schema(description = "日/月粒度周期")
        private LocalDate periodDate;

        @Schema(description = "用量", example = "12.30000000")
        private BigDecimal usageValue;

        @Schema(description = "费用", example = "8.61000000")
        private BigDecimal costValue;

        @Schema(description = "碳排", example = "6.20000000")
        private BigDecimal carbonValue;

        @Schema(description = "小时开始读数", example = "100.00000000")
        private BigDecimal startValue;

        @Schema(description = "小时结束读数", example = "112.30000000")
        private BigDecimal endValue;

        @Schema(description = "质量状态，0 正常", example = "0")
        private Integer qualityStatus;
    }
}
