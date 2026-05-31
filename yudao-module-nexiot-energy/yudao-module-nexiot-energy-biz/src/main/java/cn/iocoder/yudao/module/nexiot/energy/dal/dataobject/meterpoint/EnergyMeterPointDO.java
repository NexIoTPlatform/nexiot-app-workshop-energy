package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源测点映射 DO。
 */
@TableName("nexiot_energy_meter_point")
@KeySequence("nexiot_energy_meter_point_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyMeterPointDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long meterId;
    private Long configId;
    private String productKey;
    private String deviceId;
    private String propertyCode;
    private String metricCode;
    private String metricName;
    private String sourceUnit;
    private String targetUnit;
    private BigDecimal coefficient;
    private String expression;
    private String pointRole;
    private Boolean isTotalizer;
    private Integer status;
    private String remark;
}
