package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源总分表平衡分析 Request VO")
@Data
public class EnergyMeterBalanceReqVO {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "总表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "总表不能为空")
    private Long parentMeterId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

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
