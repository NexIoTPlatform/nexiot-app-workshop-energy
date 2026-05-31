package cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

@Schema(description = "管理后台 - 能源节假日用户模板导入 Request VO")
@Data
public class EnergyHolidayTemplateImportReqVO {

    @Schema(description = "站点编号，为空表示导入全局默认", example = "1")
    private Long siteId;

    @Schema(description = "页面选择年份", example = "2027")
    private Integer year;

    @Schema(description = "是否覆盖已有同日期配置", example = "true")
    private Boolean overwrite;

    @Valid
    @NotEmpty(message = "导入明细不能为空")
    private List<Row> rows;

    @Schema(description = "用户模板行")
    @Data
    public static class Row {

        @Schema(description = "日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2027-01-01")
        @NotNull(message = "日期不能为空")
        @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
        private LocalDate holidayDate;

        @Schema(description = "日类型 holiday/workday", requiredMode = Schema.RequiredMode.REQUIRED, example = "holiday")
        @NotBlank(message = "日类型不能为空")
        private String dayType;

        @Schema(description = "名称", example = "元旦")
        private String holidayName;

        @Schema(description = "备注", example = "用户导入模板")
        private String remark;
    }
}
