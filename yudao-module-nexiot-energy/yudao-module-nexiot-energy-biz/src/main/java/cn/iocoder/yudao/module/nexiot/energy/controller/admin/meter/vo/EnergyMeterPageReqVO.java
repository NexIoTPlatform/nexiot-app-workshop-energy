package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 能源表计分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergyMeterPageReqVO extends PageParam {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "空间编号", example = "2")
    private Long spaceId;

    @Schema(description = "是否包含空间子树，卡片分页默认包含", example = "true")
    private Boolean spaceSubtree;

    @Schema(description = "分项编号", example = "3")
    private Long itemId;

    @Schema(description = "关键字，匹配设备ID/ProductKey/组合标识/表计名称/现场表号/品牌/型号", example = "A1")
    private String keyword;

    @Schema(description = "表计编码", example = "METER_001")
    private String meterCode;

    @Schema(description = "表计名称", example = "1# 总电表")
    private String meterName;

    @Schema(description = "表计类型", example = "electric-meter")
    private String meterType;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "表计角色", example = "total")
    private String meterRole;

    @Schema(description = "父表计编号", example = "10")
    private Long parentMeterId;

    @Schema(description = "现场表号", example = "SN20260529001")
    private String serialNo;

    @Schema(description = "状态", example = "1")
    private Integer status;
}
