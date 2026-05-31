package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源测点 Response VO")
@Data
public class EnergyMeterPointRespVO {

    @Schema(description = "测点编号", example = "1")
    private Long id;

    @Schema(description = "表计编号", example = "1")
    private Long meterId;

    @Schema(description = "Nexiot 配置编号", example = "1")
    private Long configId;

    @Schema(description = "产品 Key", example = "energy-meter")
    private String productKey;

    @Schema(description = "设备 ID", example = "meter-001")
    private String deviceId;

    @Schema(description = "属性编码", example = "active_energy")
    private String propertyCode;

    @Schema(description = "指标编码", example = "TOTAL_ENERGY")
    private String metricCode;

    @Schema(description = "指标名称", example = "总电量")
    private String metricName;

    @Schema(description = "源单位", example = "Wh")
    private String sourceUnit;

    @Schema(description = "目标单位", example = "kWh")
    private String targetUnit;

    @Schema(description = "换算系数", example = "0.001")
    private BigDecimal coefficient;

    @Schema(description = "表达式", example = "x * 0.001")
    private String expression;

    @Schema(description = "测点角色", example = "totalizer")
    private String pointRole;

    @Schema(description = "是否累计量", example = "true")
    private Boolean isTotalizer;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "总进线累计电量")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
