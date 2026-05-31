package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单应收结算保存 Request VO")
@Data
public class EnergyBillSettlementSaveReqVO {

    @Schema(description = "结算编号，更新时传入", example = "1")
    private Long id;

    @Schema(description = "账单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "账单编号不能为空")
    private Long billId;

    @Schema(description = "结算状态 pending/partial/settled", example = "partial")
    private String settlementStatus;

    @Schema(description = "应收金额，不传默认账单合计费用")
    private BigDecimal receivableAmount;

    @Schema(description = "已收金额")
    private BigDecimal paidAmount;

    @Schema(description = "结清时间")
    private LocalDateTime settledTime;

    @Schema(description = "开票状态 none/pending/issued", example = "issued")
    private String invoiceStatus;

    @Schema(description = "发票号")
    private String invoiceNo;

    @Schema(description = "发票抬头")
    private String invoiceTitle;

    @Schema(description = "开票时间")
    private LocalDateTime invoiceTime;

    @Schema(description = "备注")
    private String remark;
}
