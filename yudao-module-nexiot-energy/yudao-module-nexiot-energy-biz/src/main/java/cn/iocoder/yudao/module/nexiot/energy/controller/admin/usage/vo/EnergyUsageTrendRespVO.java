package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源用量趋势 Response VO")
@Data
public class EnergyUsageTrendRespVO {

    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @Schema(description = "统计日期", example = "2026-05-29")
    private LocalDate statDate;

    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @Schema(description = "统计小时，小时趋势时返回", example = "2026-05-29 08:00:00")
    private LocalDateTime statTime;

    @Schema(description = "统计小时，小时趋势时返回 0-23", example = "8")
    private Integer statHour;

    @Schema(description = "前端展示标签", example = "08:00")
    private String statLabel;

    @Schema(description = "统计粒度 day/hour", example = "hour")
    private String granularity;

    @Schema(description = "用量")
    private BigDecimal usageValue;

    @Schema(description = "用量是否包含多能源类型，true 时 usageValue 不做跨单位汇总", example = "true")
    private Boolean usageValueMixed;

    @Schema(description = "成本")
    private BigDecimal costValue;

    @Schema(description = "碳排")
    private BigDecimal carbonValue;

    @Schema(description = "分能源用量拆分，energyType=all 时返回")
    private List<EnergyUsageBreakdownRespVO> energyBreakdowns;
}
