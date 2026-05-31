package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyItemMonthDO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergyItemMonthMapper extends BaseMapperX<EnergyItemMonthDO> {

    default List<EnergyItemMonthDO> selectListBySiteIdAndStatMonth(Long siteId, LocalDate statMonth) {
        return selectList(new LambdaQueryWrapperX<EnergyItemMonthDO>()
                .eq(EnergyItemMonthDO::getSiteId, siteId)
                .eq(EnergyItemMonthDO::getStatMonth, statMonth));
    }

    @Delete("""
            DELETE FROM nexiot_energy_item_month
            WHERE site_id = #{siteId}
              AND stat_month = #{statMonth}
            """)
    int deleteForceBySiteIdAndStatMonth(@Param("siteId") Long siteId, @Param("statMonth") LocalDate statMonth);

    @Select("""
            SELECT d.site_id AS siteId,
                   s.name AS siteName,
                   d.item_id AS itemId,
                   i.name AS itemName,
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
            FROM nexiot_energy_item_month d
            LEFT JOIN nexiot_energy_site s ON s.id = d.site_id
                AND s.deleted = b'0'
            LEFT JOIN nexiot_energy_item i ON i.id = d.item_id
                AND i.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND (#{itemId} IS NULL OR d.item_id = #{itemId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_month BETWEEN #{startMonth} AND #{endMonth}
            ORDER BY d.stat_month DESC, d.site_id ASC, d.item_id ASC
            """)
    List<ItemMonthlyReportDTO> selectItemMonthlyReport(@Param("siteId") Long siteId,
                                                       @Param("itemId") Long itemId,
                                                       @Param("energyType") String energyType,
                                                       @Param("startMonth") LocalDate startMonth,
                                                       @Param("endMonth") LocalDate endMonth);

    @Data
    class ItemMonthlyReportDTO {

        private Long siteId;

        private String siteName;

        private Long itemId;

        private String itemName;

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
