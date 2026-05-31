package cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site;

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
 * 能源站点 DO。
 */
@TableName("nexiot_energy_site")
@KeySequence("nexiot_energy_site_seq")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class EnergySiteDO extends TenantBaseDO {

    @TableId
    private Long id;

    private String code;
    private String name;
    private String siteType;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String timezone;
    private Integer status;
    private String remark;
}
