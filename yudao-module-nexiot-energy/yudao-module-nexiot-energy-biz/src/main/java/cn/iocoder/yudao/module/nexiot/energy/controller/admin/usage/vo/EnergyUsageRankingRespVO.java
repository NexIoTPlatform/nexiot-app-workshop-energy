package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源用量排行 Response VO")
@Data
public class EnergyUsageRankingRespVO {

    @Schema(description = "排名", example = "1")
    private Integer rank;

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "空间编号", example = "2")
    private Long spaceId;

    @Schema(description = "父空间编号", example = "1")
    private Long parentId;

    @Schema(description = "空间类型", example = "ROOM")
    private String spaceType;

    @Schema(description = "空间编码", example = "ROOM_101")
    private String spaceCode;

    @Schema(description = "空间名称", example = "101")
    private String spaceName;

    @Schema(description = "能源类型", example = "electricity")
    private String energyType;

    @Schema(description = "单位", example = "kWh")
    private String unit;

    @Schema(description = "用量")
    private BigDecimal usageValue;

    @Schema(description = "用量是否包含多能源类型，true 时 usageValue 不做跨单位汇总", example = "true")
    private Boolean usageValueMixed;

    @Schema(description = "成本")
    private BigDecimal costValue;

    @Schema(description = "碳排")
    private BigDecimal carbonValue;

    @Schema(description = "表计数量", example = "1")
    private Long meterCount;

    @Schema(description = "有数据的天数", example = "7")
    private Long dataDayCount;

    @Schema(description = "缺数据的天数", example = "0")
    private Long missingDayCount;

    @Schema(description = "异常数据行数", example = "0")
    private Long warnRowCount;

    @Schema(description = "质量状态 0 正常 1 预警", example = "1")
    private Integer qualityStatus;

    @Schema(description = "分能源用量拆分，energyType=all 时返回")
    private List<EnergyUsageBreakdownRespVO> energyBreakdowns;
}
