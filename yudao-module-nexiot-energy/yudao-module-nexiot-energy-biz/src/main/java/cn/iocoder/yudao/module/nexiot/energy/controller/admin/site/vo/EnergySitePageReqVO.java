package cn.iocoder.yudao.module.nexiot.energy.controller.admin.site.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 能源站点分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class EnergySitePageReqVO extends PageParam {

    @Schema(description = "站点编码", example = "SITE_HQ")
    private String code;

    @Schema(description = "站点名称", example = "总部园区")
    private String name;

    @Schema(description = "站点类型", example = "PARK")
    private String siteType;

    @Schema(description = "状态", example = "1")
    private Integer status;
}
