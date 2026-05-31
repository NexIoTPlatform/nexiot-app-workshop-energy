package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tsdb.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源测点原始数据查询 Request VO")
@Data
public class EnergyPointDataQueryReqVO {

    @Schema(description = "存储策略", example = "mysql")
    private String storagePolicy;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "表计编号", example = "1")
    private Long meterId;

    @Schema(description = "测点编号", example = "1")
    private Long pointId;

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

    @Schema(description = "来源类型", example = "manual_correction")
    private String sourceType;

    @Schema(description = "关键字，匹配设备 ID/属性编码/指标编码/来源追踪编号", example = "energy")
    private String keyword;

    @Schema(description = "开始时间", example = "2026-04-18 00:00:00")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime startTime;

    @Schema(description = "结束时间", example = "2026-04-19 23:59:59")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime endTime;

    @Schema(description = "返回条数", example = "200")
    private Integer limit;

    @Schema(description = "页码", example = "1")
    private Integer pageNo;

    @Schema(description = "每页条数", example = "50")
    private Integer pageSize;

    @Schema(description = "是否倒序", example = "true")
    private Boolean desc;
}
