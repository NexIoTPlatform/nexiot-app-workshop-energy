package cn.iocoder.yudao.module.nexiot.energy.controller.admin.setup.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 房间装表 Request VO")
@Data
public class EnergyRoomMeterSetupReqVO {

    @Schema(description = "站点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "站点不能为空")
    private Long siteId;

    @Schema(description = "园区空间编号。未传时可用 campusCode/campusName 自动创建", example = "10")
    private Long campusId;

    @Schema(description = "园区编码", example = "CAMPUS_A")
    private String campusCode;

    @Schema(description = "园区名称", example = "总部园区")
    private String campusName;

    @Schema(description = "楼栋空间编号。未传时用 buildingCode/buildingName 自动创建", example = "11")
    private Long buildingId;

    @Schema(description = "楼栋编码", example = "BUILDING_A")
    private String buildingCode;

    @Schema(description = "楼栋名称。已有房间 roomId 场景可不传", example = "A栋")
    private String buildingName;

    @Schema(description = "楼层空间编号。未传时用 floorCode/floorName 自动创建", example = "12")
    private Long floorId;

    @Schema(description = "楼层编码", example = "FLOOR_01")
    private String floorCode;

    @Schema(description = "楼层名称。已有房间 roomId 场景可不传", example = "1层")
    private String floorName;

    @Schema(description = "房间空间编号。未传时用 roomCode/roomName 自动创建", example = "13")
    private Long roomId;

    @Schema(description = "房间编码", example = "ROOM_101")
    private String roomCode;

    @Schema(description = "房间名称。已有房间 roomId 场景可不传", example = "101")
    private String roomName;

    @Schema(description = "表计编号。未传时按 meterCode 幂等创建", example = "100")
    private Long meterId;

    @Schema(description = "表计编码。为空时系统自动生成", example = "METER_ROOM_101")
    private String meterCode;

    @Schema(description = "表计名称", example = "101房电表")
    private String meterName;

    @Schema(description = "表计类型", example = "electric-meter")
    private String meterType;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "表计角色 physical/total/sub/virtual", example = "physical")
    private String meterRole;

    @Schema(description = "父表计编号", example = "10")
    private Long parentMeterId;

    @Schema(description = "采集方式", example = "device")
    private String collectMode;

    @Schema(description = "计算方式 direct/delta/integral", example = "delta")
    private String calcMode;

    @Schema(description = "单位", example = "kWh")
    private String unit;

    @Schema(description = "倍率", example = "1.000000")
    private BigDecimal multiplier;

    @Schema(description = "累计量满量程值", example = "999999.99000000")
    private BigDecimal rolloverMaxValue;

    @Schema(description = "小时用量异常跳变阈值。为空时使用能源类型默认阈值", example = "1000.00000000")
    private BigDecimal hourlyUsageWarnThreshold;

    @Schema(description = "安装时间", example = "2026-05-29 10:00:00")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime installTime;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "用户主线装表")
    private String remark;

    @Valid
    @Schema(description = "测点映射列表")
    private List<PointMapping> points;

    @Schema(description = "管理后台 - 房间装表测点映射")
    @Data
    public static class PointMapping {

        @Schema(description = "测点编号。未传时按 meterId + metricCode 幂等创建", example = "1000")
        private Long pointId;

        @Schema(description = "Nexiot 配置编号", example = "1")
        private Long configId;

        @Schema(description = "产品 Key", requiredMode = Schema.RequiredMode.REQUIRED, example = "energy-meter")
        @NotBlank(message = "产品 Key 不能为空")
        private String productKey;

        @Schema(description = "设备 ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "meter-001")
        @NotBlank(message = "设备 ID 不能为空")
        private String deviceId;

        @Schema(description = "属性编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "active_energy")
        @NotBlank(message = "属性编码不能为空")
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

        @Schema(description = "测点角色 totalizer/instant", example = "totalizer")
        private String pointRole;

        @Schema(description = "是否累计量", example = "true")
        private Boolean isTotalizer;

        @Schema(description = "状态", example = "1")
        private Integer status;

        @Schema(description = "备注", example = "总用量累计值")
        private String remark;
    }
}
