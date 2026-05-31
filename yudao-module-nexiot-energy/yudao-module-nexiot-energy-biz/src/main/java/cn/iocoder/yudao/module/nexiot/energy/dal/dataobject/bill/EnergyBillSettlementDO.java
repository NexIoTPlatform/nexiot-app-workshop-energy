package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源账单应收结算 DO。
 */
@TableName("nexiot_energy_bill_settlement")
@KeySequence("nexiot_energy_bill_settlement_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyBillSettlementDO extends TenantBaseDO {

    @TableId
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
}
