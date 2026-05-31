package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterMonthDO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergyMeterMonthMapper extends BaseMapperX<EnergyMeterMonthDO> {

    default EnergyMeterMonthDO selectByMeterIdAndStatMonth(Long meterId, LocalDate statMonth) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterMonthDO>()
                .eq(EnergyMeterMonthDO::getMeterId, meterId)
                .eq(EnergyMeterMonthDO::getStatMonth, statMonth));
    }

    @Delete("""
            DELETE FROM nexiot_energy_meter_month
            WHERE meter_id = #{meterId}
              AND stat_month = #{statMonth}
            """)
    int deleteByMeterIdAndStatMonth(@Param("meterId") Long meterId, @Param("statMonth") LocalDate statMonth);

    default List<EnergyMeterMonthDO> selectListByMeterIdAndMonthRange(Long meterId, LocalDate startMonth,
                                                                      LocalDate endMonth) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterMonthDO>()
                .eq(EnergyMeterMonthDO::getMeterId, meterId)
                .ge(EnergyMeterMonthDO::getStatMonth, startMonth)
                .le(EnergyMeterMonthDO::getStatMonth, endMonth)
                .orderByAsc(EnergyMeterMonthDO::getStatMonth));
    }

    @Select("""
            SELECT d.meter_id AS meterId,
                   m.meter_name AS meterName,
                   m.site_id AS siteId,
                   s.name AS siteName,
                   d.stat_month AS statMonth,
                   d.energy_type AS energyType,
                   m.unit AS unit,
                   d.usage_value AS usageValue,
                   d.cost_value AS costValue,
                   d.carbon_value AS carbonValue,
                   d.peak_value AS peakValue,
                   d.flat_value AS flatValue,
                   d.valley_value AS valleyValue,
                   d.quality_status AS qualityStatus
            FROM nexiot_energy_meter_month d
            JOIN nexiot_energy_meter m ON m.id = d.meter_id
                AND m.deleted = b'0'
            LEFT JOIN nexiot_energy_site s ON s.id = m.site_id
                AND s.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND (#{meterId} IS NULL OR d.meter_id = #{meterId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_month BETWEEN #{startMonth} AND #{endMonth}
            ORDER BY d.stat_month DESC, d.meter_id ASC
            """)
    List<MeterMonthlyReportDTO> selectMeterMonthlyReport(@Param("siteId") Long siteId,
                                                         @Param("meterId") Long meterId,
                                                         @Param("energyType") String energyType,
                                                         @Param("startMonth") LocalDate startMonth,
                                                         @Param("endMonth") LocalDate endMonth);

    @Select("""
            SELECT d.tenant_id AS tenantId,
                   m.site_id AS siteId,
                   m.space_id AS spaceId,
                   m.item_id AS itemId,
                   d.stat_month AS statMonth,
                   d.energy_type AS energyType,
                   m.unit AS unit,
                   d.usage_value AS usageValue,
                   d.cost_value AS costValue,
                   d.carbon_value AS carbonValue,
                   d.peak_value AS peakValue,
                   d.flat_value AS flatValue,
                   d.valley_value AS valleyValue,
                   d.quality_status AS qualityStatus
            FROM nexiot_energy_meter_month d
            JOIN nexiot_energy_meter m ON m.id = d.meter_id
                AND m.deleted = b'0'
            WHERE d.deleted = b'0'
              AND m.site_id = #{siteId}
              AND d.stat_month = #{statMonth}
            ORDER BY d.meter_id ASC
            """)
    List<AggregateSourceDTO> selectAggregateSourceBySiteIdAndStatMonth(@Param("siteId") Long siteId,
                                                                       @Param("statMonth") LocalDate statMonth);

    @Data
    class MeterMonthlyReportDTO {

        private Long meterId;

        private String meterName;

        private Long siteId;

        private String siteName;

        private LocalDate statMonth;

        private String energyType;

        private String unit;

        private BigDecimal usageValue;

        private BigDecimal costValue;

        private BigDecimal carbonValue;

        private BigDecimal peakValue;

        private BigDecimal flatValue;

        private BigDecimal valleyValue;

        private Integer qualityStatus;
    }

    @Data
    class AggregateSourceDTO {

        private Long tenantId;

        private Long siteId;

        private Long spaceId;

        private Long itemId;

        private LocalDate statMonth;

        private String energyType;

        private String unit;

        private BigDecimal usageValue;

        private BigDecimal costValue;

        private BigDecimal carbonValue;

        private BigDecimal peakValue;

        private BigDecimal flatValue;

        private BigDecimal valleyValue;

        private Integer qualityStatus;
    }
}
