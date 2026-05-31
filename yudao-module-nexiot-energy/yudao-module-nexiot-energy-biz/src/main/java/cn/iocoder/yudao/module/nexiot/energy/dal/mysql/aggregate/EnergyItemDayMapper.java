package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyItemDayDO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergyItemDayMapper extends BaseMapperX<EnergyItemDayDO> {

    default List<EnergyItemDayDO> selectListBySiteIdAndStatDate(Long siteId, LocalDate statDate) {
        return selectList(new LambdaQueryWrapperX<EnergyItemDayDO>()
                .eq(EnergyItemDayDO::getSiteId, siteId)
                .eq(EnergyItemDayDO::getStatDate, statDate));
    }

    @Delete("""
            DELETE FROM nexiot_energy_item_day
            WHERE site_id = #{siteId}
              AND stat_date = #{statDate}
            """)
    int deleteForceBySiteIdAndStatDate(@Param("siteId") Long siteId, @Param("statDate") LocalDate statDate);

    @Select("""
            SELECT d.site_id AS siteId,
                   s.name AS siteName,
                   d.item_id AS itemId,
                   i.name AS itemName,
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
            FROM nexiot_energy_item_day d
            LEFT JOIN nexiot_energy_site s ON s.id = d.site_id
                AND s.deleted = b'0'
            LEFT JOIN nexiot_energy_item i ON i.id = d.item_id
                AND i.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND (#{itemId} IS NULL OR d.item_id = #{itemId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
            ORDER BY d.stat_date DESC, d.site_id ASC, d.item_id ASC
            """)
    List<ItemDailyReportDTO> selectItemDailyReport(@Param("siteId") Long siteId,
                                                   @Param("itemId") Long itemId,
                                                   @Param("energyType") String energyType,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    @Data
    class ItemDailyReportDTO {

        private Long siteId;

        private String siteName;

        private Long itemId;

        private String itemName;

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
