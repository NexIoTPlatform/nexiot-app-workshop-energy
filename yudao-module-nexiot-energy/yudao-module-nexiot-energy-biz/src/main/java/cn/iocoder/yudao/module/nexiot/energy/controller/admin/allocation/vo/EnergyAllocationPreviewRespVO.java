package cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源分摊预览 Response VO")
@Data
public class EnergyAllocationPreviewRespVO {

    private Long ruleId;
    private String ruleName;
    private Long siteId;
    private String energyType;
    private String statGranularity;
    private LocalDate startDate;
    private LocalDate endDate;
    private String sourceType;
    private Long sourceId;
    private String sourceName;
    private String allocationMethod;
    private Integer rowCount;
    private Integer targetCount;
    private Integer missingSourceDataCount;
    private Integer weightFallbackCount;
    private BigDecimal totalSourceUsageValue;
    private BigDecimal totalAllocatedUsageValue;
    private BigDecimal totalAllocatedCostValue;
    private BigDecimal totalAllocatedCarbonValue;
    private Boolean executed;
    private Integer resultCount;
    private List<Row> rows;

    @Data
    public static class Row {

        private LocalDate periodDate;
        private BigDecimal sourceUsageValue;
        private BigDecimal sourceCostValue;
        private BigDecimal sourceCarbonValue;
        private Boolean missingSourceData;
        private Boolean weightFallback;
        private BigDecimal allocatedUsageValue;
        private BigDecimal allocatedCostValue;
        private BigDecimal allocatedCarbonValue;
        private Integer qualityStatus;
        private List<Detail> details;
    }

    @Data
    public static class Detail {

        private Long targetSpaceId;
        private String targetSpaceName;
        private BigDecimal allocationRatio;
        private BigDecimal weightValue;
        private BigDecimal allocatedUsageValue;
        private BigDecimal allocatedCostValue;
        private BigDecimal allocatedCarbonValue;
        private Integer qualityStatus;
    }
}
