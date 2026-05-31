package cn.iocoder.yudao.module.nexiot.energy.controller.admin.setup.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 房间装表 Response VO")
@Data
public class EnergyRoomMeterSetupRespVO {

    @Schema(description = "站点编号", example = "1")
    private Long siteId;

    @Schema(description = "园区空间编号", example = "10")
    private Long campusId;

    @Schema(description = "楼栋空间编号", example = "11")
    private Long buildingId;

    @Schema(description = "楼层空间编号", example = "12")
    private Long floorId;

    @Schema(description = "房间空间编号", example = "13")
    private Long roomId;

    @Schema(description = "表计编号", example = "100")
    private Long meterId;

    @Schema(description = "表计编码", example = "METER_ROOM_101")
    private String meterCode;

    @Schema(description = "是否新建表计", example = "true")
    private Boolean meterCreated;

    @Schema(description = "是否更新已有表计", example = "false")
    private Boolean meterUpdated;

    @Schema(description = "本次确认空间数量", example = "3")
    private Integer touchedSpaceCount;

    @Schema(description = "本次新建空间数量", example = "3")
    private Integer createdSpaceCount;

    @Schema(description = "本次新建测点数量", example = "1")
    private Integer createdPointCount;

    @Schema(description = "本次更新测点数量", example = "0")
    private Integer updatedPointCount;

    @Schema(description = "装表结果摘要", example = "已确认空间 3 个，新建表计 1 块，新建测点 1 个")
    private String operationMessage;

    @Schema(description = "后续操作提示", example = "请初始化现场读数，必要时执行重算")
    private String nextActionHint;

    @Schema(description = "测点结果列表")
    private List<PointResult> points;

    @Schema(description = "管理后台 - 房间装表测点结果")
    @Data
    public static class PointResult {

        @Schema(description = "测点编号", example = "1000")
        private Long pointId;

        @Schema(description = "指标编码", example = "TOTAL_ENERGY")
        private String metricCode;

        @Schema(description = "是否新建", example = "true")
        private Boolean created;
    }
}
