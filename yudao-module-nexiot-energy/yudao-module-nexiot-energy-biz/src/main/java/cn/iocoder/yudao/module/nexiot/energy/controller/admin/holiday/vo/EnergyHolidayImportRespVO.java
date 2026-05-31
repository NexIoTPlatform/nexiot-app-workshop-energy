package cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 能源节假日模板导入 Response VO")
@Data
public class EnergyHolidayImportRespVO {

    @Schema(description = "站点编号，为空表示全局默认", example = "1")
    private Long siteId;

    @Schema(description = "年份", example = "2026")
    private Integer year;

    @Schema(description = "模板总天数", example = "39")
    private Integer totalCount;

    @Schema(description = "新增天数", example = "39")
    private Integer createdCount;

    @Schema(description = "更新天数", example = "0")
    private Integer updatedCount;

    @Schema(description = "跳过天数", example = "0")
    private Integer skippedCount;

    @Schema(description = "模板来源", example = "国务院办公厅2026年部分节假日安排")
    private String sourceName;
}
