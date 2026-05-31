package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单费用项保存 Request VO")
@Data
public class EnergyBillChargeSaveReqVO {

    @Schema(description = "账单明细编号，更新时传入", example = "1")
    private Long id;

    @Schema(description = "账单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "账单编号不能为空")
    private Long billId;

    @Schema(description = "空间编号，账单级费用可为空", example = "10")
    private Long spaceId;

    @Schema(description = "费用类型 adjustment/demand/capacity/power_factor/line_loss", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "费用类型不能为空")
    private String lineType;

    @Schema(description = "计费数量，需量 kW、容量 kVA、线损 kWh 或人工调整用量")
    private BigDecimal quantityValue;

    @Schema(description = "单价，不传则优先使用生效费率策略")
    private BigDecimal priceValue;

    @Schema(description = "调整比例，力调电费用，百分比，可为负数")
    private BigDecimal rateValue;

    @Schema(description = "费用金额；传入时优先使用，可为负数")
    private BigDecimal costValue;

    @Schema(description = "碳排调整量")
    private BigDecimal carbonValue;

    @Schema(description = "线损归因总表编号，line_loss 可传")
    private Long parentMeterId;

    @Schema(description = "备注")
    private String remark;
}
