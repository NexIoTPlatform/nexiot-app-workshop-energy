package cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 能源节假日日历分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergyHolidayPageReqVO extends PageParam {

    @Schema(description = "站点编号，为空表示查询全部站点和全局规则", example = "1")
    private Long siteId;

    @Schema(description = "日类型 holiday/workday", example = "holiday")
    private String dayType;

    @Schema(description = "日期", example = "2026-10-01")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate holidayDate;

    @Schema(description = "开始日期", example = "2026-01-01")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate startDate;

    @Schema(description = "结束日期", example = "2026-12-31")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate endDate;

    @Schema(description = "是否只查询全局默认", example = "true")
    private Boolean globalOnly;

    @Schema(description = "状态", example = "1")
    private Integer status;
}
