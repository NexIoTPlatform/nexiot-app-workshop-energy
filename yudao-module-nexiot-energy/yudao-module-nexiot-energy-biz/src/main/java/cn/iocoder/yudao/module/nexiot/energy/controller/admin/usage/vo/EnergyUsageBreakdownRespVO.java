package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Schema(description = "管理后台 - 能源用量分能源拆分 Response VO")
@Data
public class EnergyUsageBreakdownRespVO {

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "单位", example = "kWh")
    private String unit;

    @Schema(description = "用量")
    private BigDecimal usageValue;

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
}
