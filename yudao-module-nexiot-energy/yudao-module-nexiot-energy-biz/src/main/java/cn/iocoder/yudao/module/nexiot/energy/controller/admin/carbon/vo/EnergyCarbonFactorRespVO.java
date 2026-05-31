package cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源碳排系数 Response VO")
@Data
public class EnergyCarbonFactorRespVO {

    @Schema(description = "系数编号", example = "1")
    private Long id;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "碳排系数", example = "0.57000000")
    private BigDecimal factorValue;

    @Schema(description = "系数单位", example = "kgCO2e/kWh")
    private String factorUnit;

    @Schema(description = "生效日期", example = "2026-04-19")
    private LocalDate effectiveDate;

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "上海区域基线")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
