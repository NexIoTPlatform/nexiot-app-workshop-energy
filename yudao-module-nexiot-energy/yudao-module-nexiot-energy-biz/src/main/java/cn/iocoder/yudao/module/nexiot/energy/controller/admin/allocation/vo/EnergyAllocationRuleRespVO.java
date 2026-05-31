package cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源分摊规则 Response VO")
@Data
public class EnergyAllocationRuleRespVO {

    private Long id;
    private Long siteId;
    private String ruleCode;
    private String ruleName;
    private String energyType;
    private String statGranularity;
    private String sourceType;
    private Long sourceId;
    private String allocationMethod;
    private String targetConfigJson;
    private LocalDate effectiveStartDate;
    private LocalDate effectiveEndDate;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
