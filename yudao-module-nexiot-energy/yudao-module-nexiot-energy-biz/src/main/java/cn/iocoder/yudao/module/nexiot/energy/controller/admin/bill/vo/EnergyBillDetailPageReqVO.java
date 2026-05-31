package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 能源账单明细分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergyBillDetailPageReqVO extends PageParam {

    @Schema(description = "账单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "账单编号不能为空")
    private Long billId;

    @Schema(description = "空间编号", example = "10")
    private Long spaceId;

    @Schema(description = "行类型 base/allocation", example = "allocation")
    private String lineType;
}
