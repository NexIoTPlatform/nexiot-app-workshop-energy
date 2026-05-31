package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceMonthDO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergySpaceMonthMapper extends BaseMapperX<EnergySpaceMonthDO> {

    default List<EnergySpaceMonthDO> selectListBySiteIdAndStatMonth(Long siteId, LocalDate statMonth) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceMonthDO>()
                .eq(EnergySpaceMonthDO::getSiteId, siteId)
                .eq(EnergySpaceMonthDO::getStatMonth, statMonth));
    }

    default List<EnergySpaceMonthDO> selectListBySiteIdAndEnergyTypeAndStatMonth(Long siteId, String energyType,
                                                                                 LocalDate statMonth) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceMonthDO>()
                .eq(EnergySpaceMonthDO::getSiteId, siteId)
                .eq(EnergySpaceMonthDO::getEnergyType, energyType)
                .eq(EnergySpaceMonthDO::getStatMonth, statMonth)
                .orderByAsc(EnergySpaceMonthDO::getSpaceId));
    }

    default EnergySpaceMonthDO selectBySiteIdAndSpaceIdAndEnergyTypeAndStatMonth(Long siteId, Long spaceId,
                                                                                 String energyType, LocalDate statMonth) {
        return selectOne(new LambdaQueryWrapperX<EnergySpaceMonthDO>()
                .eq(EnergySpaceMonthDO::getSiteId, siteId)
                .eq(EnergySpaceMonthDO::getSpaceId, spaceId)
                .eq(EnergySpaceMonthDO::getEnergyType, energyType)
                .eq(EnergySpaceMonthDO::getStatMonth, statMonth));
    }

    default List<EnergySpaceMonthDO> selectListBySiteIdAndSpaceIdAndEnergyTypeAndMonthRange(Long siteId, Long spaceId,
                                                                                            String energyType,
                                                                                            LocalDate startMonth,
                                                                                            LocalDate endMonth) {
        return selectList(new LambdaQueryWrapperX<EnergySpaceMonthDO>()
                .eq(EnergySpaceMonthDO::getSiteId, siteId)
                .eq(EnergySpaceMonthDO::getSpaceId, spaceId)
                .eq(EnergySpaceMonthDO::getEnergyType, energyType)
                .ge(EnergySpaceMonthDO::getStatMonth, startMonth)
                .le(EnergySpaceMonthDO::getStatMonth, endMonth)
                .orderByAsc(EnergySpaceMonthDO::getStatMonth));
    }

    @Delete("""
            DELETE FROM nexiot_energy_space_month
            WHERE site_id = #{siteId}
              AND stat_month = #{statMonth}
            """)
    int deleteForceBySiteIdAndStatMonth(@Param("siteId") Long siteId, @Param("statMonth") LocalDate statMonth);

    @Select("""
            SELECT d.site_id AS siteId,
                   s.name AS siteName,
                   d.space_id AS spaceId,
                   sp.name AS spaceName,
                   d.stat_month AS statMonth,
                   d.energy_type AS energyType,
                   d.unit AS unit,
                   d.usage_value AS usageValue,
                   d.cost_value AS costValue,
                   d.carbon_value AS carbonValue,
                   d.peak_value AS peakValue,
                   d.flat_value AS flatValue,
                   d.valley_value AS valleyValue,
                   d.quality_status AS qualityStatus
            FROM nexiot_energy_space_month d
            LEFT JOIN nexiot_energy_site s ON s.id = d.site_id
                AND s.deleted = b'0'
            LEFT JOIN nexiot_energy_space sp ON sp.id = d.space_id
                AND sp.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND (#{spaceId} IS NULL OR d.space_id = #{spaceId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_month BETWEEN #{startMonth} AND #{endMonth}
            ORDER BY d.stat_month DESC, d.site_id ASC, d.space_id ASC
            """)
    List<SpaceMonthlyReportDTO> selectSpaceMonthlyReport(@Param("siteId") Long siteId,
                                                         @Param("spaceId") Long spaceId,
                                                         @Param("energyType") String energyType,
                                                         @Param("startMonth") LocalDate startMonth,
                                                         @Param("endMonth") LocalDate endMonth);

    @Data
    class SpaceMonthlyReportDTO {

        private Long siteId;

        private String siteName;

        private Long spaceId;

        private String spaceName;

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
