package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

import cn.iocoder.yudao.module.nexiot.energy.controller.admin.common.EnergyFlexibleLocalDateTimeDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源表计初始化/修正读数 Request VO")
@Data
public class EnergyMeterReadingCorrectionReqVO {

    @Schema(description = "表计编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表计不能为空")
    private Long meterId;

    @Schema(description = "累计量测点编号。为空时自动选择该表计第一个启用累计量测点", example = "10")
    private Long pointId;

    @Schema(description = "累计量指标编码。pointId 为空时可用它选择测点", example = "total_energy")
    private String metricCode;

    @Schema(description = "人工读数", requiredMode = Schema.RequiredMode.REQUIRED, example = "12345.67000000")
    @NotNull(message = "读数不能为空")
    @DecimalMin(value = "0.0", message = "读数不能小于 0")
    private BigDecimal readingValue;

    @Schema(description = "读数时间。为空默认当前时间", example = "2026-05-29 12:00:00")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    @JsonDeserialize(using = EnergyFlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime sampleTime;

    @Schema(description = "操作类型 initialize/correction", example = "initialize")
    private String correctionType;

    @Schema(description = "备注", example = "现场抄表初始化")
    private String remark;
}
