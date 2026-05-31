package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.holiday;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源节假日日历 DO。
 */
@TableName("nexiot_energy_holiday")
@KeySequence("nexiot_energy_holiday_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyHolidayDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private LocalDate holidayDate;
    private String dayType;
    private String holidayName;
    private Integer status;
    private String remark;
}
