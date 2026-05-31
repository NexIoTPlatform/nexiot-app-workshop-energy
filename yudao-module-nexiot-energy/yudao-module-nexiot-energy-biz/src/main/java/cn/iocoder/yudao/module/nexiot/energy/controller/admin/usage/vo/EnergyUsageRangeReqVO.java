package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源用量范围查询 Request VO")
@Data
public class EnergyUsageRangeReqVO {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "空间编号", example = "2")
    private Long spaceId;

    @Schema(description = "多个空间编号，用于楼栋/楼层/房间组合查看", example = "2")
    private List<Long> spaceIds;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "范围类型 yesterday/day/last7/last30/custom", example = "last7")
    private String rangeType;

    @Schema(description = "基准日期，day/yesterday/last7/last30 使用", example = "2026-05-29")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate date;

    @Schema(description = "开始日期，custom 使用", example = "2026-05-01")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate startDate;

    @Schema(description = "结束日期，custom 使用", example = "2026-05-29")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate endDate;
}
