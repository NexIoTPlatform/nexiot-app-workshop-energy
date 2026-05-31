package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单应收结算 Response VO")
@Data
public class EnergyBillSettlementRespVO {

    private Long id;
    private Long billId;
    private Long siteId;
    private String settlementNo;
    private String settlementStatus;
    private BigDecimal receivableAmount;
    private BigDecimal paidAmount;
    private BigDecimal outstandingAmount;
    private LocalDateTime settledTime;
    private String invoiceStatus;
    private String invoiceNo;
    private String invoiceTitle;
    private LocalDateTime invoiceTime;
    private String remark;
    private LocalDateTime createTime;
}
