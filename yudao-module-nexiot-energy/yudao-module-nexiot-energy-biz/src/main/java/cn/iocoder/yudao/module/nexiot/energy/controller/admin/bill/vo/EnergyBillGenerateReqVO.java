package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单生成 Request VO")
@Data
public class EnergyBillGenerateReqVO {

    @Schema(description = "站点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "站点编号不能为空")
    private Long siteId;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "账单月份，月粒度使用每月第一天", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "账单月份不能为空")
    private LocalDate billMonth;

    @Schema(description = "账单名称", example = "园区 2026-04 电费账单")
    private String billName;

    @Schema(description = "备注", example = "月度公摊后账单")
    private String remark;
}
