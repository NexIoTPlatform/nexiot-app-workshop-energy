package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 能源表计新增/修改 Request VO")
@Data
public class EnergyMeterSaveReqVO {

    @Schema(description = "表计编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "站点不能为空")
    private Long siteId;

    @Schema(description = "空间编号", example = "2")
    private Long spaceId;

    @Schema(description = "分项编号", example = "3")
    private Long itemId;

    @Schema(description = "表计编码。为空时系统自动生成", example = "METER_001")
    private String meterCode;

    @Schema(description = "表计名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "1# 总电表")
    @NotBlank(message = "表计名称不能为空")
    private String meterName;

    @Schema(description = "表计类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electric-meter")
    @NotBlank(message = "表计类型不能为空")
    private String meterType;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "品牌", example = "Chint")
    private String brand;

    @Schema(description = "型号", example = "DDS666")
    private String model;

    @Schema(description = "表号。为空时详情接口回退使用 meterCode", example = "SN20260529001")
    private String serialNo;

    @Schema(description = "表计角色 physical/total/sub/virtual", example = "total")
    private String meterRole;

    @Schema(description = "父表计编号，总分表平衡分析使用", example = "10")
    private Long parentMeterId;

    @Schema(description = "虚拟表公式表达式", example = "METER:1 + METER:2 - METER:3")
    private String formulaExpression;

    @Schema(description = "损耗率预警阈值，百分比", example = "5.0000")
    private BigDecimal lossRateWarnThreshold;

    @Schema(description = "采集方式", example = "device")
    private String collectMode;

    @Schema(description = "计算方式", example = "direct")
    private String calcMode;

    @Schema(description = "单位", example = "kWh")
    private String unit;

    @Schema(description = "倍率", example = "1.000000")
    private BigDecimal multiplier;

    @Schema(description = "累计量满量程值", example = "999999.99000000")
    private BigDecimal rolloverMaxValue;

    @Schema(description = "小时用量异常跳变阈值。为空时使用能源类型默认阈值", example = "1000.00000000")
    private BigDecimal hourlyUsageWarnThreshold;

    @Schema(description = "安装时间", example = "2026-04-19 12:00:00")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime installTime;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "园区主进线总表")
    private String remark;
}
