package cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 能源节假日日历新增/修改 Request VO")
@Data
public class EnergyHolidaySaveReqVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "站点编号，为空表示全局默认", example = "1")
    private Long siteId;

    @Schema(description = "节假日日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-10-01")
    @NotNull(message = "节假日日期不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate holidayDate;

    @Schema(description = "日类型 holiday/workday", requiredMode = Schema.RequiredMode.REQUIRED, example = "holiday")
    @NotBlank(message = "日类型不能为空")
    private String dayType;

    @Schema(description = "节假日名称", example = "国庆节")
    private String holidayName;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "国庆放假安排")
    private String remark;
}
