package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源账单核对 Request VO")
@Data
public class EnergyBillReconciliationReqVO {

    @Schema(description = "账单编号，已有账单核对时传入", example = "1")
    private Long billId;

    @Schema(description = "站点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "站点编号不能为空")
    private Long siteId;

    @Schema(description = "能源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "electricity")
    @NotBlank(message = "能源类型不能为空")
    private String energyType;

    @Schema(description = "账单月份，月粒度使用每月第一天", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "账单月份不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate billMonth;
}
