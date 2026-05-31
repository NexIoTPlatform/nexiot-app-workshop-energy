package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源虚拟表公式计算 Request VO")
@Data
public class EnergyMeterFormulaReqVO {

    @Schema(description = "虚拟表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "虚拟表不能为空")
    private Long meterId;

    @Schema(description = "统计粒度 day/month", requiredMode = Schema.RequiredMode.REQUIRED, example = "day")
    @NotBlank(message = "统计粒度不能为空")
    private String statGranularity;

    @Schema(description = "开始日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-04-01")
    @NotNull(message = "开始日期不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate startDate;

    @Schema(description = "结束日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-04-30")
    @NotNull(message = "结束日期不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate endDate;
}
