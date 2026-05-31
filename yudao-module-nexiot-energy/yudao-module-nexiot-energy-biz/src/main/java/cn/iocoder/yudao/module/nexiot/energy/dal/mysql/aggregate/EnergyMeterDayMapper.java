package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterDayDO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergyMeterDayMapper extends BaseMapperX<EnergyMeterDayDO> {

    default EnergyMeterDayDO selectByMeterIdAndStatDate(Long meterId, LocalDate statDate) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterDayDO>()
                .eq(EnergyMeterDayDO::getMeterId, meterId)
                .eq(EnergyMeterDayDO::getStatDate, statDate));
    }

    @Delete("""
            DELETE FROM nexiot_energy_meter_day
            WHERE meter_id = #{meterId}
              AND stat_date = #{statDate}
            """)
    int deleteByMeterIdAndStatDate(@Param("meterId") Long meterId, @Param("statDate") LocalDate statDate);

    default List<EnergyMeterDayDO> selectListByMeterIdAndDateRange(Long meterId, LocalDate startDate,
                                                                   LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterDayDO>()
                .eq(EnergyMeterDayDO::getMeterId, meterId)
                .ge(EnergyMeterDayDO::getStatDate, startDate)
                .le(EnergyMeterDayDO::getStatDate, endDate)
                .orderByAsc(EnergyMeterDayDO::getStatDate));
    }

    @Select("""
            SELECT d.stat_date AS statDate,
                   COALESCE(SUM(d.usage_value), 0) AS usageValue
            FROM nexiot_energy_meter_day d
            JOIN nexiot_energy_meter m ON m.id = d.meter_id
                AND m.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND (#{meterId} IS NULL OR d.meter_id = #{meterId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
            GROUP BY d.stat_date
            ORDER BY d.stat_date ASC
            """)
    List<UsageTrendDTO> selectUsageTrend(@Param("siteId") Long siteId,
                                         @Param("meterId") Long meterId,
                                         @Param("energyType") String energyType,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    @Select("""
            SELECT d.meter_id AS meterId,
                   m.meter_name AS meterName,
                   m.site_id AS siteId,
                   s.name AS siteName,
                   d.energy_type AS energyType,
                   m.unit AS unit,
                   COALESCE(SUM(d.usage_value), 0) AS usageValue
            FROM nexiot_energy_meter_day d
            JOIN nexiot_energy_meter m ON m.id = d.meter_id
                AND m.deleted = b'0'
            LEFT JOIN nexiot_energy_site s ON s.id = m.site_id
                AND s.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
            GROUP BY d.meter_id, m.meter_name, m.site_id, s.name, d.energy_type, m.unit
            ORDER BY usageValue DESC, d.meter_id ASC
            LIMIT #{limit}
            """)
    List<MeterRankingDTO> selectMeterRanking(@Param("siteId") Long siteId,
                                             @Param("energyType") String energyType,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate,
                                             @Param("limit") Integer limit);

    @Select("""
            SELECT d.meter_id AS meterId,
                   m.meter_name AS meterName,
                   m.site_id AS siteId,
                   s.name AS siteName,
                   d.stat_date AS statDate,
                   d.energy_type AS energyType,
                   m.unit AS unit,
                   d.usage_value AS usageValue,
                   d.cost_value AS costValue,
                   d.carbon_value AS carbonValue,
                   d.peak_value AS peakValue,
                   d.flat_value AS flatValue,
                   d.valley_value AS valleyValue,
                   d.quality_status AS qualityStatus
            FROM nexiot_energy_meter_day d
            JOIN nexiot_energy_meter m ON m.id = d.meter_id
                AND m.deleted = b'0'
            LEFT JOIN nexiot_energy_site s ON s.id = m.site_id
                AND s.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND (#{meterId} IS NULL OR d.meter_id = #{meterId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
            ORDER BY d.stat_date DESC, d.meter_id ASC
            """)
    List<MeterDailyReportDTO> selectMeterDailyReport(@Param("siteId") Long siteId,
                                                     @Param("meterId") Long meterId,
                                                     @Param("energyType") String energyType,
                                                     @Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);

    @Select("""
            SELECT d.tenant_id AS tenantId,
                   m.site_id AS siteId,
                   m.space_id AS spaceId,
                   m.item_id AS itemId,
                   d.stat_date AS statDate,
                   d.energy_type AS energyType,
                   m.unit AS unit,
                   d.usage_value AS usageValue,
                   d.cost_value AS costValue,
                   d.carbon_value AS carbonValue,
                   d.peak_value AS peakValue,
                   d.flat_value AS flatValue,
                   d.valley_value AS valleyValue,
                   d.quality_status AS qualityStatus
            FROM nexiot_energy_meter_day d
            JOIN nexiot_energy_meter m ON m.id = d.meter_id
                AND m.deleted = b'0'
            WHERE d.deleted = b'0'
              AND m.site_id = #{siteId}
              AND d.stat_date = #{statDate}
            ORDER BY d.meter_id ASC
            """)
    List<AggregateSourceDTO> selectAggregateSourceBySiteIdAndStatDate(@Param("siteId") Long siteId,
                                                                      @Param("statDate") LocalDate statDate);

    @Data
    class UsageTrendDTO {

        private LocalDate statDate;

        private BigDecimal usageValue;
    }

    @Data
    class MeterRankingDTO {

        private Long meterId;

        private String meterName;

        private Long siteId;

        private String siteName;

        private String energyType;

        private String unit;

        private BigDecimal usageValue;
    }

    @Data
    class MeterDailyReportDTO {

        private Long meterId;

        private String meterName;

        private Long siteId;

        private String siteName;

        private LocalDate statDate;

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

        private LocalDate statDate;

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
