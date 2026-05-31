package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space;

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
 * 能源空间 DO。
 */
@TableName("nexiot_energy_space")
@KeySequence("nexiot_energy_space_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergySpaceDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private Long parentId;
    private String spaceType;
    private String code;
    private String name;
    private String path;
    private Integer sort;
    private Integer status;
    private String remark;
}
