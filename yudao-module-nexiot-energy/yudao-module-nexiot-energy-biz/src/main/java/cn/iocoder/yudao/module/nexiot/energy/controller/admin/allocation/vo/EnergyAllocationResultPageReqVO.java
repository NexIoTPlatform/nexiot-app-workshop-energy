package cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "管理后台 - 能源分摊结果分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergyAllocationResultPageReqVO extends PageParam {

    @Schema(description = "规则编号", example = "1")
    private Long ruleId;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "目标空间编号", example = "10")
    private Long targetSpaceId;

    @Schema(description = "周期范围")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY)
    private LocalDate[] periodDate;
}
