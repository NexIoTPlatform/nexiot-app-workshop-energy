package cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;

@Schema(description = "管理后台 - 能源站点新增/修改 Request VO")
@Data
public class EnergySiteSaveReqVO {

    @Schema(description = "站点编号", example = "1")
    private Long id;

    @Schema(description = "站点编码。为空时系统自动生成", example = "SITE_HQ")
    private String code;

    @Schema(description = "站点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "总部园区")
    @NotBlank(message = "站点名称不能为空")
    private String name;

    @Schema(description = "站点类型", example = "PARK")
    private String siteType;

    @Schema(description = "地址", example = "上海市浦东新区")
    private String address;

    @Schema(description = "经度", example = "121.473700")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "31.230400")
    private BigDecimal latitude;

    @Schema(description = "时区", example = "Asia/Shanghai")
    private String timezone;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注", example = "能源管理主站点")
    private String remark;
}
