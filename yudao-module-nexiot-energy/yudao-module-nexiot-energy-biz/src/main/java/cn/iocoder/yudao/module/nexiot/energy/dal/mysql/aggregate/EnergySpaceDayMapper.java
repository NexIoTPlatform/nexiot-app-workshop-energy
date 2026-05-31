package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceDayDO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergySpaceDayMapper extends BaseMapperX<EnergySpaceDayDO> {

    default List<EnergySpaceDayDO> selectListBySiteIdAndStatDate(Long siteId, LocalDate statDate) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceDayDO>()
                .eq(EnergySpaceDayDO::getSiteId, siteId)
                .eq(EnergySpaceDayDO::getStatDate, statDate));
    }

    default EnergySpaceDayDO selectBySiteIdAndSpaceIdAndEnergyTypeAndStatDate(Long siteId, Long spaceId,
                                                                              String energyType, LocalDate statDate) {
        return selectOne(new LambdaQueryWrapperX<EnergySpaceDayDO>()
                .eq(EnergySpaceDayDO::getSiteId, siteId)
                .eq(EnergySpaceDayDO::getSpaceId, spaceId)
                .eq(EnergySpaceDayDO::getEnergyType, energyType)
                .eq(EnergySpaceDayDO::getStatDate, statDate));
    }

    default List<EnergySpaceDayDO> selectListBySiteIdAndSpaceIdAndEnergyTypeAndDateRange(Long siteId, Long spaceId,
                                                                                         String energyType,
                                                                                         LocalDate startDate,
                                                                                         LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceDayDO>()
                .eq(EnergySpaceDayDO::getSiteId, siteId)
                .eq(EnergySpaceDayDO::getSpaceId, spaceId)
                .eq(EnergySpaceDayDO::getEnergyType, energyType)
                .ge(EnergySpaceDayDO::getStatDate, startDate)
                .le(EnergySpaceDayDO::getStatDate, endDate)
                .orderByAsc(EnergySpaceDayDO::getStatDate));
    }

    @Delete("""
            DELETE FROM nexiot_energy_space_day
            WHERE site_id = #{siteId}
              AND stat_date = #{statDate}
            """)
    int deleteForceBySiteIdAndStatDate(@Param("siteId") Long siteId, @Param("statDate") LocalDate statDate);

    @Select("""
            SELECT d.site_id AS siteId,
                   s.name AS siteName,
                   d.space_id AS spaceId,
                   sp.name AS spaceName,
                   d.stat_date AS statDate,
                   d.energy_type AS energyType,
                   d.unit AS unit,
                   d.usage_value AS usageValue,
                   d.cost_value AS costValue,
                   d.carbon_value AS carbonValue,
                   d.peak_value AS peakValue,
                   d.flat_value AS flatValue,
                   d.valley_value AS valleyValue,
                   d.quality_status AS qualityStatus
            FROM nexiot_energy_space_day d
            LEFT JOIN nexiot_energy_site s ON s.id = d.site_id
                AND s.deleted = b'0'
            LEFT JOIN nexiot_energy_space sp ON sp.id = d.space_id
                AND sp.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND (#{spaceId} IS NULL OR d.space_id = #{spaceId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
            ORDER BY d.stat_date DESC, d.site_id ASC, d.space_id ASC
            """)
    List<SpaceDailyReportDTO> selectSpaceDailyReport(@Param("siteId") Long siteId,
                                                     @Param("spaceId") Long spaceId,
                                                     @Param("energyType") String energyType,
                                                     @Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);

    @Data
    class SpaceDailyReportDTO {

        private Long siteId;

        private String siteName;

        private Long spaceId;

        private String spaceName;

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
