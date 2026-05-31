package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.item;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 能源分项 DO。
 */
@TableName("nexiot_energy_item")
@KeySequence("nexiot_energy_item_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyItemDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long parentId;
    private String energyType;
    private String code;
    private String name;
    private Integer sort;
    private Integer status;
    private String remark;
}
