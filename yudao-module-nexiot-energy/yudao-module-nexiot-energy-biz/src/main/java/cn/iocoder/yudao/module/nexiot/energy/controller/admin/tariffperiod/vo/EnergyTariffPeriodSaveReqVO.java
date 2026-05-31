package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源峰平谷时段新增/修改 Request VO")
@Data
public class EnergyTariffPeriodSaveReqVO {

    @Schema(description = "时段编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "时段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "peak")
    @NotBlank(message = "时段类型不能为空")
    private String periodType;

    @Schema(description = "时段名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "早峰")
    @NotBlank(message = "时段名称不能为空")
    private String periodName;

    @Schema(description = "适用日类型 all/workday/weekend/holiday", example = "workday")
    private String dayType;

    @Schema(description = "季节开始月份", example = "6")
    @Min(value = 1, message = "季节开始月份最小为 1")
    @Max(value = 12, message = "季节开始月份最大为 12")
    private Integer seasonStartMonth;

    @Schema(description = "季节结束月份", example = "8")
    @Min(value = 1, message = "季节结束月份最小为 1")
    @Max(value = 12, message = "季节结束月份最大为 12")
    private Integer seasonEndMonth;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "08:00:00")
    @NotNull(message = "开始时间不能为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private LocalTime startTime;

    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "11:00:00")
    @NotNull(message = "结束时间不能为空")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
    private LocalTime endTime;

    @Schema(description = "分时单价", requiredMode = Schema.RequiredMode.REQUIRED, example = "1.25600000")
    @NotNull(message = "分时单价不能为空")
    @DecimalMin(value = "0", inclusive = true, message = "分时单价不能小于 0")
    private BigDecimal priceValue;

    @Schema(description = "币种", example = "CNY")
    private String currencyCode;

    @Schema(description = "生效开始时间", example = "2026-04-19T00:00:00")
    private LocalDateTime effectiveStartTime;

    @Schema(description = "生效结束时间", example = "2026-12-31T23:59:59")
    private LocalDateTime effectiveEndTime;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "工作日峰谷规则")
    private String remark;
}
