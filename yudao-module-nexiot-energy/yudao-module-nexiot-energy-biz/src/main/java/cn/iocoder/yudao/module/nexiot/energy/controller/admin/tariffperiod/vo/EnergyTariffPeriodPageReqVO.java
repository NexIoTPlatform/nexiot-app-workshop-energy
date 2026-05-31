package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 能源峰平谷时段分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergyTariffPeriodPageReqVO extends PageParam {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "适用日类型", example = "holiday")
    private String dayType;

    @Schema(description = "状态", example = "1")
    private Integer status;
}
