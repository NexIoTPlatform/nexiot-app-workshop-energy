package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.storage;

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
 * 能源存储策略配置 DO。
 */
@TableName("nexiot_energy_storage_config")
@KeySequence("nexiot_energy_storage_config_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergyStorageConfigDO extends TenantBaseDO {

    @TableId
    private Long id;

    private Long siteId;
    private String policyCode;
    private String configJson;
    private Boolean isDefault;
    private Integer status;
    private String remark;
}
