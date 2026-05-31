package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源表计趋势 Request VO")
@Data
public class EnergyMeterTrendReqVO {

    @Schema(description = "表计编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "表计不能为空")
    private Long meterId;

    @Schema(description = "范围 today/yesterday/last7/last30/thisMonth/thisYear/day", requiredMode = Schema.RequiredMode.REQUIRED, example = "last7")
    @NotBlank(message = "趋势范围不能为空")
    private String range;

    @Schema(description = "指定日期，range=day 时使用；为空默认今天", example = "2026-05-29")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate date;
}
