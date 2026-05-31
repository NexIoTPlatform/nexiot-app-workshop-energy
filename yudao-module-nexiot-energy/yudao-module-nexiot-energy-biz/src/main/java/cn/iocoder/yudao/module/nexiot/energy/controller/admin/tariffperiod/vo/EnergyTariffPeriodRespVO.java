package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源峰平谷时段 Response VO")
@Data
public class EnergyTariffPeriodRespVO {

    @Schema(description = "时段编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "时段类型", example = "peak")
    private String periodType;

    @Schema(description = "时段名称", example = "早峰")
    private String periodName;

    @Schema(description = "适用日类型", example = "workday")
    private String dayType;

    @Schema(description = "季节开始月份", example = "6")
    private Integer seasonStartMonth;

    @Schema(description = "季节结束月份", example = "8")
    private Integer seasonEndMonth;

    @Schema(description = "开始时间", example = "08:00:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private LocalTime startTime;

    @Schema(description = "结束时间", example = "11:00:00")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private LocalTime endTime;

    @Schema(description = "分时单价", example = "1.25600000")
    private BigDecimal priceValue;

    @Schema(description = "币种", example = "CNY")
    private String currencyCode;

    @Schema(description = "生效开始时间")
    private LocalDateTime effectiveStartTime;

    @Schema(description = "生效结束时间")
    private LocalDateTime effectiveEndTime;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "工作日峰谷规则")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
