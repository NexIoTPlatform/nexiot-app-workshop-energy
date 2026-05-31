package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单确认 Request VO")
@Data
public class EnergyBillConfirmReqVO {

    @Schema(description = "账单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "账单编号不能为空")
    private Long id;

    @Schema(description = "确认备注", example = "财务已复核")
    private String remark;
}
