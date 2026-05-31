package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.Collection;

@Schema(description = "管理后台 - 能源测点分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergyMeterPointPageReqVO extends PageParam {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "表计编号", example = "1")
    private Long meterId;

    @Schema(hidden = true)
    private Collection<Long> meterIds;

    @Schema(description = "Nexiot 配置编号", example = "1")
    private Long configId;

    @Schema(description = "指标编码", example = "TOTAL_ENERGY")
    private String metricCode;

    @Schema(description = "指标名称", example = "总电量")
    private String metricName;

    @Schema(description = "产品 Key", example = "energy-meter")
    private String productKey;

    @Schema(description = "设备 ID", example = "meter-001")
    private String deviceId;

    @Schema(description = "属性编码", example = "active_energy")
    private String propertyCode;

    @Schema(description = "状态", example = "1")
    private Integer status;
}
