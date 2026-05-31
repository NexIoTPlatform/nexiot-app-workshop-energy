package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源用量汇总 Response VO")
@Data
public class EnergyUsageSummaryRespVO {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "空间编号", example = "2")
    private Long spaceId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "范围类型", example = "last7")
    private String rangeType;

    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @Schema(description = "开始日期", example = "2026-05-23")
    private LocalDate startDate;

    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @Schema(description = "结束日期", example = "2026-05-29")
    private LocalDate endDate;

    @Schema(description = "单位", example = "kWh")
    private String unit;

    @Schema(description = "用量")
    private BigDecimal usageValue;

    @Schema(description = "用量是否包含多能源类型，true 时 usageValue 不做跨单位汇总", example = "true")
    private Boolean usageValueMixed;

    @Schema(description = "汇总展示模式 single/by_energy_type", example = "by_energy_type")
    private String summaryMode;

    @Schema(description = "成本")
    private BigDecimal costValue;

    @Schema(description = "碳排")
    private BigDecimal carbonValue;

    @Schema(description = "峰时段用量")
    private BigDecimal peakValue;

    @Schema(description = "平时段用量")
    private BigDecimal flatValue;

    @Schema(description = "谷时段用量")
    private BigDecimal valleyValue;

    @Schema(description = "有数据的天数", example = "7")
    private Long dataDayCount;

    @Schema(description = "缺数据的天数", example = "0")
    private Long missingDayCount;

    @Schema(description = "异常数据行数", example = "0")
    private Long warnRowCount;

    @Schema(description = "表计数量", example = "12")
    private Long meterCount;

    @Schema(description = "测点数量", example = "12")
    private Long pointCount;

    @Schema(description = "空间数量", example = "8")
    private Long spaceCount;

    @Schema(description = "日期覆盖率，0-1", example = "0.875")
    private BigDecimal dataCoverageRate;

    @Schema(description = "分能源用量拆分，energyType=all 时返回")
    private List<EnergyUsageBreakdownRespVO> energyBreakdowns;
}
