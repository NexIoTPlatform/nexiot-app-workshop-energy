package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Schema(description = "管理后台 - 能源总分表平衡分析 Response VO")
@Data
public class EnergyMeterBalanceRespVO {

    private Long parentMeterId;
    private String parentMeterName;
    private String statGranularity;
    private LocalDate startDate;
    private LocalDate endDate;
    private String energyType;
    private String unit;
    private BigDecimal totalUsage;
    private BigDecimal subUsage;
    private BigDecimal lossValue;
    private BigDecimal lossRate;
    private BigDecimal warnThreshold;
    private Boolean warnStatus;
    private List<Row> rows;

    @Data
    public static class Row {

        private LocalDate periodDate;
        private BigDecimal totalUsage;
        private BigDecimal subUsage;
        private BigDecimal lossValue;
        private BigDecimal lossRate;
        private Boolean warnStatus;
    }
}
