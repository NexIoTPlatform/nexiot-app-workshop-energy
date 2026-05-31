package cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Schema(description = "管理后台 - 能源节假日日历 Response VO")
@Data
public class EnergyHolidayRespVO {

    private Long id;
    private Long siteId;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate holidayDate;
    private String dayType;
    private String holidayName;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
