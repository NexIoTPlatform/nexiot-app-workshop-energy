package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源虚拟表公式计算 Response VO")
@Data
public class EnergyMeterFormulaRespVO {

    private Long meterId;
    private String meterName;
    private String formulaExpression;
    private String statGranularity;
    private LocalDate startDate;
    private LocalDate endDate;
    private String energyType;
    private String unit;
    private BigDecimal totalUsageValue;
    private BigDecimal totalCostValue;
    private BigDecimal totalCarbonValue;
    private Integer sourceCount;
    private Integer rowCount;
    private Integer missingDataCount;
    private Integer qualityWarnCount;
    private Boolean materialized;
    private Integer materializedCount;
    private List<Source> sources;
    private List<Row> rows;

    @Data
    public static class Source {

        private Long meterId;
        private String meterCode;
        private String meterName;
        private String unit;
    }

    @Data
    public static class Row {

        private LocalDate periodDate;
        private BigDecimal usageValue;
        private BigDecimal costValue;
        private BigDecimal carbonValue;
        private BigDecimal peakValue;
        private BigDecimal flatValue;
        private BigDecimal valleyValue;
        private Integer qualityStatus;
        private Integer missingSourceCount;
        private List<SourceValue> sourceValues;
    }

    @Data
    public static class SourceValue {

        private Long meterId;
        private BigDecimal usageValue;
        private Integer qualityStatus;
        private Boolean missing;
    }
}
