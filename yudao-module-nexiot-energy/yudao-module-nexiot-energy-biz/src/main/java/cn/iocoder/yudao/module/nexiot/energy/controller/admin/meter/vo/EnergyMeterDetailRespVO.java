package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源表计卡片/详情 Response VO")
@Data
public class EnergyMeterDetailRespVO {

    @Schema(description = "表计编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "站点名称", example = "一号园区")
    private String siteName;

    @Schema(description = "空间编号", example = "2")
    private Long spaceId;

    @Schema(description = "空间名称", example = "A 栋 101")
    private String spaceName;

    @Schema(description = "空间路径", example = "一号园区 / A 栋 / 101")
    private String spacePath;

    @Schema(description = "分项编号", example = "3")
    private Long itemId;

    @Schema(description = "表计编码", example = "METER_001")
    private String meterCode;

    @Schema(description = "表计名称", example = "1# 总电表")
    private String meterName;

    @Schema(description = "表计类型", example = "electric-meter")
    private String meterType;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "品牌", example = "Chint")
    private String brand;

    @Schema(description = "型号", example = "DDS666")
    private String model;

    @Schema(description = "表号", example = "SN20260529001")
    private String serialNo;

    @Schema(description = "单位", example = "kWh")
    private String unit;

    @Schema(description = "倍率", example = "1.000000")
    private BigDecimal multiplier;

    @Schema(description = "小时用量异常跳变阈值。为空时使用能源类型默认阈值", example = "1000.00000000")
    private BigDecimal hourlyUsageWarnThreshold;

    @Schema(description = "表计角色 physical/total/sub/virtual", example = "physical")
    private String meterRole;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "安装时间")
    private LocalDateTime installTime;

    @Schema(description = "最新读数测点编号", example = "10")
    private Long latestPointId;

    @Schema(description = "最新读数指标编码", example = "total_energy")
    private String latestMetricCode;

    @Schema(description = "最新读数", example = "12345.67000000")
    private BigDecimal latestReading;

    @Schema(description = "最新读数时间")
    private LocalDateTime latestReadingTime;

    @Schema(description = "读数质量描述", example = "normal")
    private String readingQuality;

    @Schema(description = "测点数量", example = "3")
    private Integer pointCount;

    @Schema(description = "启用测点数量", example = "2")
    private Integer activePointCount;

    @Schema(description = "累计量测点数量", example = "1")
    private Integer totalizerPointCount;

    @Schema(description = "设备总数", example = "1")
    private Integer deviceCount;

    @Schema(description = "在线设备数", example = "1")
    private Integer onlineDeviceCount;

    @Schema(description = "离线设备数", example = "0")
    private Integer offlineDeviceCount;

    @Schema(description = "设备状态摘要", example = "online")
    private String deviceStatus;

    @Schema(description = "设备摘要列表")
    private List<DeviceSummary> devices;

    @Schema(description = "初始化/修正读数记录")
    private List<ReadingCorrectionRecord> readingCorrections;

    @Schema(description = "今日用量", example = "12.30000000")
    private BigDecimal todayUsage;

    @Schema(description = "今日费用", example = "8.61000000")
    private BigDecimal todayCost;

    @Schema(description = "昨日用量", example = "31.20000000")
    private BigDecimal yesterdayUsage;

    @Schema(description = "昨日费用", example = "21.84000000")
    private BigDecimal yesterdayCost;

    @Schema(description = "本月用量", example = "423.12000000")
    private BigDecimal monthUsage;

    @Schema(description = "本月费用", example = "296.18000000")
    private BigDecimal monthCost;

    @Schema(description = "本年用量", example = "5021.33000000")
    private BigDecimal yearUsage;

    @Schema(description = "本年费用", example = "3514.93000000")
    private BigDecimal yearCost;

    @Schema(description = "质量状态，0 正常", example = "0")
    private Integer qualityStatus;

    @Schema(description = "接入体检状态 normal/missing/abnormal_jump/no_reading/no_mapping/no_aggregate", example = "normal")
    private String accessHealthStatus;

    @Schema(description = "接入体检摘要", example = "读数正常，聚合已生成")
    private String accessHealthMessage;

    @Schema(description = "最近上报时间")
    private LocalDateTime latestReportTime;

    @Schema(description = "近 7 天样本数", example = "168")
    private Long recentSampleCount;

    @Schema(description = "近 7 天质量预警数", example = "1")
    private Long qualityWarnCount;

    @Schema(description = "是否缺数", example = "false")
    private Boolean missingData;

    @Schema(description = "是否存在异常跳变", example = "false")
    private Boolean abnormalJump;

    @Schema(description = "是否已有聚合", example = "true")
    private Boolean aggregated;

    @Schema(description = "最近聚合小时")
    private LocalDateTime latestAggregateTime;

    @Schema(description = "设备摘要")
    @Data
    public static class DeviceSummary {

        @Schema(description = "Nexiot 设备主键", example = "10")
        private Long id;

        @Schema(description = "产品 Key", example = "energy-meter")
        private String productKey;

        @Schema(description = "设备 ID/设备标号", example = "meter-001")
        private String deviceId;

        @Schema(description = "IoT 唯一标识", example = "iot-001")
        private String iotId;

        @Schema(description = "设备名称", example = "一楼总电表")
        private String deviceName;

        @Schema(description = "在线状态 0 离线 1 在线", example = "1")
        private Integer state;

        @Schema(description = "最后上线时间")
        private LocalDateTime onlineTime;
    }

    @Schema(description = "读数初始化/修正记录")
    @Data
    public static class ReadingCorrectionRecord {

        @Schema(description = "点位数据编号", example = "100")
        private Long id;

        @Schema(description = "测点编号", example = "10")
        private Long pointId;

        @Schema(description = "属性编码", example = "active_energy")
        private String propertyCode;

        @Schema(description = "指标编码", example = "TOTAL_ENERGY")
        private String metricCode;

        @Schema(description = "读数值", example = "123.45000000")
        private BigDecimal readingValue;

        @Schema(description = "采样时间")
        private LocalDateTime sampleTime;

        @Schema(description = "来源类型", example = "manual_correction")
        private String sourceType;

        @Schema(description = "来源追踪编号")
        private String sourceTraceId;

        @Schema(description = "扩展 JSON")
        private String extraJson;
    }
}
