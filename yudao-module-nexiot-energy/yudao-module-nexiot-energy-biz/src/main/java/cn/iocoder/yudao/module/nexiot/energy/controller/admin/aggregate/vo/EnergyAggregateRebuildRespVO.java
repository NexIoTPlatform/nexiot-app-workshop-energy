package cn.iocoder.yudao.module.nexiot.energy.controller.admin.aggregate.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Data;

@Schema(description = "管理后台 - 能源聚合重算 Response VO")
@Data
public class EnergyAggregateRebuildRespVO {

    @Schema(description = "开始日期", example = "2026-04-13")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate startDate;

    @Schema(description = "结束日期", example = "2026-04-19")
    @JsonFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate endDate;

    @Schema(description = "处理表计数", example = "12")
    private Integer metersProcessed;

    @Schema(description = "重算小时数", example = "168")
    private Integer hourRefreshCount;

    @Schema(description = "重算天数", example = "84")
    private Integer dayRefreshCount;

    @Schema(description = "重算表计月条数", example = "12")
    private Integer monthRefreshCount;

    @Schema(description = "重算空间日条数", example = "36")
    private Integer spaceDayRefreshCount;

    @Schema(description = "重算空间月条数", example = "6")
    private Integer spaceMonthRefreshCount;

    @Schema(description = "重算分项日条数", example = "36")
    private Integer itemDayRefreshCount;

    @Schema(description = "重算分项月条数", example = "6")
    private Integer itemMonthRefreshCount;
}
