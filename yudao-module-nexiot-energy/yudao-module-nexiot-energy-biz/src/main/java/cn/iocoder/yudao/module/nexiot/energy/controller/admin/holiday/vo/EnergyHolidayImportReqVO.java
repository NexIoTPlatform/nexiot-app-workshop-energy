package cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 能源节假日模板导入 Request VO")
@Data
public class EnergyHolidayImportReqVO {

    @Schema(description = "站点编号，为空表示导入全局默认", example = "1")
    private Long siteId;

    @Schema(description = "年份", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026")
    @NotNull(message = "年份不能为空")
    private Integer year;

    @Schema(description = "是否覆盖已有同日期配置", example = "true")
    private Boolean overwrite;
}
