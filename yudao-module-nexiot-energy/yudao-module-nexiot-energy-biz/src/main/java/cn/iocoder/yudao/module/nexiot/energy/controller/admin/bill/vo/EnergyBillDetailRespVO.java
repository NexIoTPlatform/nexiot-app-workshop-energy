package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源账单明细 Response VO")
@Data
public class EnergyBillDetailRespVO {

    private Long id;
    private Long billId;
    private Long siteId;
    private String energyType;
    private LocalDate billMonth;
    private Long spaceId;
    private String lineType;
    private String sourceType;
    private Long sourceId;
    private BigDecimal usageValue;
    private BigDecimal costValue;
    private BigDecimal carbonValue;
    private Integer qualityStatus;
    private String remark;
    private LocalDateTime createTime;
}
