package cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源站点 Response VO")
@Data
public class EnergySiteRespVO {

    @Schema(description = "站点编号", example = "1")
    private Long id;

    @Schema(description = "站点编码", example = "SITE_HQ")
    private String code;

    @Schema(description = "站点名称", example = "总部园区")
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

    @Schema(description = "状态", example = "1")
    private Integer status;

    @Schema(description = "备注", example = "能源管理主站点")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
