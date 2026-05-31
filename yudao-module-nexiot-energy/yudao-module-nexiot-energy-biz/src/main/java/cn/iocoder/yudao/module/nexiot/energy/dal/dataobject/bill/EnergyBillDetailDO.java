package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源账单明细 DO。
 */
@TableName("nexiot_energy_bill_detail")
@KeySequence("nexiot_energy_bill_detail_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyBillDetailDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long billId;
    private Long siteId;
    private String energyType;
    private LocalDate billMonth;
    private Long spaceId;
    private String lineType;
    private String sourceType;
    private Long sourceId;
    private BigDecimal usageValue;
    private BigDecimal costValue;
    private BigDecimal carbonValue;
    private Integer qualityStatus;
    private String remark;
}
