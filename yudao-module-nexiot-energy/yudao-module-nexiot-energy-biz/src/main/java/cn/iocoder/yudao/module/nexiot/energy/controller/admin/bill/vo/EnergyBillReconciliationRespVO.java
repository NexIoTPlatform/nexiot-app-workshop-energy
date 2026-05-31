package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单核对 Response VO")
@Data
public class EnergyBillReconciliationRespVO {

    @Schema(description = "账单编号", example = "1")
    private Long billId;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    @Schema(description = "账单月份")
    private LocalDate billMonth;

    @Schema(description = "账单状态 draft/confirmed")
    private String billStatus;

    @Schema(description = "来源行数，空间月聚合 + 分摊结果")
    private Long sourceLineCount;

    @Schema(description = "账单保留的人工费用行数")
    private Long adjustmentLineCount;

    @Schema(description = "质量告警行数")
    private Long warningLineCount;

    @Schema(description = "来源用量")
    private BigDecimal sourceUsageValue;

    @Schema(description = "来源费用")
    private BigDecimal sourceCostValue;

    @Schema(description = "来源碳排")
    private BigDecimal sourceCarbonValue;

    @Schema(description = "人工调整用量")
    private BigDecimal adjustmentUsageValue;

    @Schema(description = "人工调整费用")
    private BigDecimal adjustmentCostValue;

    @Schema(description = "人工调整碳排")
    private BigDecimal adjustmentCarbonValue;

    @Schema(description = "按当前来源重算后的预计用量")
    private BigDecimal expectedUsageValue;

    @Schema(description = "按当前来源重算后的预计费用")
    private BigDecimal expectedCostValue;

    @Schema(description = "按当前来源重算后的预计碳排")
    private BigDecimal expectedCarbonValue;

    @Schema(description = "已有账单用量")
    private BigDecimal billUsageValue;

    @Schema(description = "已有账单费用")
    private BigDecimal billCostValue;

    @Schema(description = "已有账单碳排")
    private BigDecimal billCarbonValue;

    @Schema(description = "已有账单与预计用量差额")
    private BigDecimal usageDiffValue;

    @Schema(description = "已有账单与预计费用差额")
    private BigDecimal costDiffValue;

    @Schema(description = "已有账单与预计碳排差额")
    private BigDecimal carbonDiffValue;

    @Schema(description = "是否可以生成账单")
    private Boolean canGenerate;

    @Schema(description = "是否建议复核后再确认")
    private Boolean needReview;

    @Schema(description = "核对问题数量")
    private Long issueCount;

    @Schema(description = "核对问题列表")
    private List<Issue> issues;

    @Schema(description = "核对问题")
    @Data
    public static class Issue {

        @Schema(description = "级别 info/warn/error", example = "warn")
        private String level;

        @Schema(description = "问题编码", example = "SOURCE_WARN")
        private String code;

        @Schema(description = "问题说明")
        private String message;

        @Schema(description = "关联行数")
        private Long count;

        @Schema(description = "关联金额")
        private BigDecimal amount;
    }
}
