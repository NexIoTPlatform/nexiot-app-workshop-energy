package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.carbon;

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
 * 能源碳排系数 DO。
 */
@TableName("nexiot_energy_carbon_factor")
@KeySequence("nexiot_energy_carbon_factor_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyCarbonFactorDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private String energyType;
    private BigDecimal factorValue;
    private String factorUnit;
    private LocalDate effectiveDate;
    private Integer status;
    private String remark;
}
