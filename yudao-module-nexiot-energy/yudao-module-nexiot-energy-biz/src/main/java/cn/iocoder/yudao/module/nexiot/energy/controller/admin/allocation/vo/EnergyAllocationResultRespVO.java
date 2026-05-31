package cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源分摊结果 Response VO")
@Data
public class EnergyAllocationResultRespVO {

    private Long id;
    private Long ruleId;
    private Long siteId;
    private String ruleCode;
    private String ruleName;
    private String energyType;
    private String statGranularity;
    private LocalDate periodDate;
    private String sourceType;
    private Long sourceId;
    private Long targetSpaceId;
    private String allocationMethod;
    private BigDecimal allocationRatio;
    private BigDecimal sourceUsageValue;
    private BigDecimal allocatedUsageValue;
    private BigDecimal allocatedCostValue;
    private BigDecimal allocatedCarbonValue;
    private Integer qualityStatus;
    private String remark;
    private LocalDateTime createTime;
}
