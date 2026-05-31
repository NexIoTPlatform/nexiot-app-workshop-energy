package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.usage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergyUsageMapper {

    @Select("""
            <script>
            SELECT COALESCE(SUM(d.usage_value), 0) AS usageValue,
                   COALESCE(SUM(d.cost_value), 0) AS costValue,
                   COALESCE(SUM(d.carbon_value), 0) AS carbonValue,
                   COALESCE(SUM(d.peak_value), 0) AS peakValue,
                   COALESCE(SUM(d.flat_value), 0) AS flatValue,
                   COALESCE(SUM(d.valley_value), 0) AS valleyValue,
                   MIN(d.unit) AS unit,
                   COUNT(DISTINCT d.stat_date) AS dataDayCount,
                   COALESCE(SUM(CASE WHEN d.quality_status IS NOT NULL AND d.quality_status != 0 THEN 1 ELSE 0 END), 0) AS warnRowCount
            FROM nexiot_energy_space_day d
            JOIN nexiot_energy_space sp ON sp.id = d.space_id
                AND sp.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
              <if test="spaceId != null">
              AND d.space_id = #{spaceId}
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND d.space_id IN
              <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                  #{spaceIdItem}
              </foreach>
              </if>
              <if test="spaceId == null and (spaceIds == null or spaceIds.size == 0)">
              AND (sp.parent_id IS NULL OR sp.parent_id = 0)
              </if>
            </script>
            """)
    UsageSummaryDTO selectSpaceSummary(@Param("siteId") Long siteId,
                                       @Param("spaceId") Long spaceId,
                                       @Param("spaceIds") List<Long> spaceIds,
                                       @Param("energyType") String energyType,
                                       @Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);

    @Select("""
            <script>
            SELECT d.energy_type AS energyType,
                   COALESCE(SUM(d.usage_value), 0) AS usageValue,
                   COALESCE(SUM(d.cost_value), 0) AS costValue,
                   COALESCE(SUM(d.carbon_value), 0) AS carbonValue,
                   COALESCE(SUM(d.peak_value), 0) AS peakValue,
                   COALESCE(SUM(d.flat_value), 0) AS flatValue,
                   COALESCE(SUM(d.valley_value), 0) AS valleyValue,
                   MIN(d.unit) AS unit,
                   COUNT(DISTINCT d.stat_date) AS dataDayCount,
                   COALESCE(SUM(CASE WHEN d.quality_status IS NOT NULL AND d.quality_status != 0 THEN 1 ELSE 0 END), 0) AS warnRowCount
            FROM nexiot_energy_space_day d
            JOIN nexiot_energy_space sp ON sp.id = d.space_id
                AND sp.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
              <if test="spaceId != null">
              AND d.space_id = #{spaceId}
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND d.space_id IN
              <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                  #{spaceIdItem}
              </foreach>
              </if>
              <if test="spaceId == null and (spaceIds == null or spaceIds.size == 0)">
              AND (sp.parent_id IS NULL OR sp.parent_id = 0)
              </if>
            GROUP BY d.energy_type
            ORDER BY d.energy_type ASC
            </script>
            """)
    List<UsageSummaryDTO> selectSpaceSummaryByEnergyType(@Param("siteId") Long siteId,
                                                         @Param("spaceId") Long spaceId,
                                                         @Param("spaceIds") List<Long> spaceIds,
                                                         @Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

    @Select("""
            <script>
            SELECT d.stat_date AS statDate,
                   COALESCE(SUM(d.usage_value), 0) AS usageValue,
                   COALESCE(SUM(d.cost_value), 0) AS costValue,
                   COALESCE(SUM(d.carbon_value), 0) AS carbonValue
            FROM nexiot_energy_space_day d
            JOIN nexiot_energy_space sp ON sp.id = d.space_id
                AND sp.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
              <if test="spaceId != null">
              AND d.space_id = #{spaceId}
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND d.space_id IN
              <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                  #{spaceIdItem}
              </foreach>
              </if>
              <if test="spaceId == null and (spaceIds == null or spaceIds.size == 0)">
              AND (sp.parent_id IS NULL OR sp.parent_id = 0)
              </if>
            GROUP BY d.stat_date
            ORDER BY d.stat_date ASC
            </script>
            """)
    List<UsageTrendDTO> selectSpaceTrend(@Param("siteId") Long siteId,
                                         @Param("spaceId") Long spaceId,
                                         @Param("spaceIds") List<Long> spaceIds,
                                         @Param("energyType") String energyType,
                                         @Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate);

    @Select("""
            <script>
            SELECT d.stat_date AS statDate,
                   d.energy_type AS energyType,
                   MIN(d.unit) AS unit,
                   COALESCE(SUM(d.usage_value), 0) AS usageValue,
                   COALESCE(SUM(d.cost_value), 0) AS costValue,
                   COALESCE(SUM(d.carbon_value), 0) AS carbonValue,
                   COALESCE(SUM(CASE WHEN d.quality_status IS NOT NULL AND d.quality_status != 0 THEN 1 ELSE 0 END), 0) AS warnRowCount
            FROM nexiot_energy_space_day d
            JOIN nexiot_energy_space sp ON sp.id = d.space_id
                AND sp.deleted = b'0'
            WHERE d.deleted = b'0'
              AND (#{siteId} IS NULL OR d.site_id = #{siteId})
              AND d.stat_date BETWEEN #{startDate} AND #{endDate}
              <if test="spaceId != null">
              AND d.space_id = #{spaceId}
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND d.space_id IN
              <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                  #{spaceIdItem}
              </foreach>
              </if>
              <if test="spaceId == null and (spaceIds == null or spaceIds.size == 0)">
              AND (sp.parent_id IS NULL OR sp.parent_id = 0)
              </if>
            GROUP BY d.stat_date, d.energy_type
            ORDER BY d.stat_date ASC, d.energy_type ASC
            </script>
            """)
    List<UsageTrendDTO> selectSpaceTrendByEnergyType(@Param("siteId") Long siteId,
                                                     @Param("spaceId") Long spaceId,
                                                     @Param("spaceIds") List<Long> spaceIds,
                                                     @Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);

    @Select("""
            <script>
            SELECT h.stat_time AS statTime,
                   COALESCE(SUM(h.usage_value), 0) AS usageValue,
                   COALESCE(SUM(h.cost_value), 0) AS costValue,
                   COALESCE(SUM(h.carbon_value), 0) AS carbonValue
            FROM nexiot_energy_meter_hour h
            JOIN nexiot_energy_meter m ON m.id = h.meter_id
                AND m.deleted = b'0'
            LEFT JOIN nexiot_energy_space msp ON msp.id = m.space_id
                AND msp.deleted = b'0'
            WHERE h.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND (#{energyType} IS NULL OR h.energy_type = #{energyType})
              AND h.stat_time &gt;= #{startTime}
              AND h.stat_time &lt; #{endTime}
              <if test="spaceId != null">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id = #{spaceId}
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id IN
                    <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                        #{spaceIdItem}
                    </foreach>
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
              <if test="spaceId == null and (spaceIds == null or spaceIds.size == 0)">
              AND msp.id IS NOT NULL
              </if>
            GROUP BY h.stat_time
            ORDER BY h.stat_time ASC
            </script>
            """)
    List<UsageHourTrendDTO> selectSpaceHourTrend(@Param("siteId") Long siteId,
                                                 @Param("spaceId") Long spaceId,
                                                 @Param("spaceIds") List<Long> spaceIds,
                                                 @Param("energyType") String energyType,
                                                 @Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);

    @Select("""
            <script>
            SELECT h.stat_time AS statTime,
                   h.energy_type AS energyType,
                   COALESCE(SUM(h.usage_value), 0) AS usageValue,
                   COALESCE(SUM(h.cost_value), 0) AS costValue,
                   COALESCE(SUM(h.carbon_value), 0) AS carbonValue
            FROM nexiot_energy_meter_hour h
            JOIN nexiot_energy_meter m ON m.id = h.meter_id
                AND m.deleted = b'0'
            LEFT JOIN nexiot_energy_space msp ON msp.id = m.space_id
                AND msp.deleted = b'0'
            WHERE h.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND h.stat_time &gt;= #{startTime}
              AND h.stat_time &lt; #{endTime}
              <if test="spaceId != null">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id = #{spaceId}
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id IN
                    <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                        #{spaceIdItem}
                    </foreach>
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
              <if test="spaceId == null and (spaceIds == null or spaceIds.size == 0)">
              AND msp.id IS NOT NULL
              </if>
            GROUP BY h.stat_time, h.energy_type
            ORDER BY h.stat_time ASC, h.energy_type ASC
            </script>
            """)
    List<UsageHourTrendDTO> selectSpaceHourTrendByEnergyType(@Param("siteId") Long siteId,
                                                             @Param("spaceId") Long spaceId,
                                                             @Param("spaceIds") List<Long> spaceIds,
                                                             @Param("startTime") LocalDateTime startTime,
                                                             @Param("endTime") LocalDateTime endTime);

    @Select("""
            SELECT sp.site_id AS siteId,
                   sp.id AS spaceId,
                   sp.parent_id AS parentId,
                   sp.space_type AS spaceType,
                   sp.code AS spaceCode,
                   sp.name AS spaceName,
                   CASE WHEN #{energyType} IS NULL THEN NULL ELSE d.energy_type END AS energyType,
                   MIN(d.unit) AS unit,
                   COALESCE(SUM(d.usage_value), 0) AS usageValue,
                   COALESCE(SUM(d.cost_value), 0) AS costValue,
                   COALESCE(SUM(d.carbon_value), 0) AS carbonValue,
                   COUNT(DISTINCT m.id) AS meterCount,
                   COUNT(DISTINCT d.stat_date) AS dataDayCount,
                   COALESCE(SUM(CASE WHEN d.quality_status IS NOT NULL AND d.quality_status != 0 THEN 1 ELSE 0 END), 0) AS warnRowCount
            FROM nexiot_energy_space sp
            JOIN nexiot_energy_space_day d ON d.space_id = sp.id
                AND d.deleted = b'0'
                AND d.stat_date BETWEEN #{startDate} AND #{endDate}
            LEFT JOIN nexiot_energy_meter m ON m.space_id = sp.id
                AND m.deleted = b'0'
                AND (#{energyType} IS NULL OR m.energy_type = #{energyType})
            WHERE sp.deleted = b'0'
              AND (#{siteId} IS NULL OR sp.site_id = #{siteId})
              AND (#{parentId} IS NULL OR sp.parent_id = #{parentId})
              AND (#{spaceType} IS NULL OR UPPER(sp.space_type) = UPPER(#{spaceType}))
              AND (#{energyType} IS NULL OR d.energy_type = #{energyType})
            GROUP BY sp.site_id, sp.id, sp.parent_id, sp.space_type, sp.code, sp.name,
                     CASE WHEN #{energyType} IS NULL THEN NULL ELSE d.energy_type END
            ORDER BY usageValue DESC, sp.sort ASC, sp.id ASC
            LIMIT #{limit}
            """)
    List<UsageRankingDTO> selectSpaceRanking(@Param("siteId") Long siteId,
                                             @Param("parentId") Long parentId,
                                             @Param("spaceType") String spaceType,
                                             @Param("energyType") String energyType,
                                             @Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate,
                                             @Param("limit") Integer limit);

    @Select("""
            SELECT sp.site_id AS siteId,
                   sp.id AS spaceId,
                   sp.parent_id AS parentId,
                   sp.space_type AS spaceType,
                   sp.code AS spaceCode,
                   sp.name AS spaceName,
                   d.energy_type AS energyType,
                   MIN(d.unit) AS unit,
                   COALESCE(SUM(d.usage_value), 0) AS usageValue,
                   COALESCE(SUM(d.cost_value), 0) AS costValue,
                   COALESCE(SUM(d.carbon_value), 0) AS carbonValue,
                   COUNT(DISTINCT m.id) AS meterCount,
                   COUNT(DISTINCT d.stat_date) AS dataDayCount,
                   COALESCE(SUM(CASE WHEN d.quality_status IS NOT NULL AND d.quality_status != 0 THEN 1 ELSE 0 END), 0) AS warnRowCount
            FROM nexiot_energy_space sp
            JOIN nexiot_energy_space_day d ON d.space_id = sp.id
                AND d.deleted = b'0'
                AND d.stat_date BETWEEN #{startDate} AND #{endDate}
            LEFT JOIN nexiot_energy_meter m ON m.space_id = sp.id
                AND m.deleted = b'0'
                AND m.energy_type = d.energy_type
            WHERE sp.deleted = b'0'
              AND (#{siteId} IS NULL OR sp.site_id = #{siteId})
              AND (#{parentId} IS NULL OR sp.parent_id = #{parentId})
              AND (#{spaceType} IS NULL OR UPPER(sp.space_type) = UPPER(#{spaceType}))
            GROUP BY sp.site_id, sp.id, sp.parent_id, sp.space_type, sp.code, sp.name, d.energy_type
            ORDER BY costValue DESC, sp.sort ASC, sp.id ASC, d.energy_type ASC
            """)
    List<UsageRankingDTO> selectSpaceRankingByEnergyType(@Param("siteId") Long siteId,
                                                         @Param("parentId") Long parentId,
                                                         @Param("spaceType") String spaceType,
                                                         @Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

    @Select("""
            SELECT COUNT(1)
            FROM nexiot_energy_space
            WHERE deleted = b'0'
              AND (#{siteId} IS NULL OR site_id = #{siteId})
            """)
    Long selectSpaceCount(@Param("siteId") Long siteId);

    @Select("""
            <script>
            SELECT COUNT(1)
            FROM nexiot_energy_space room
            WHERE room.deleted = b'0'
              AND UPPER(room.space_type) = 'ROOM'
              AND (#{siteId} IS NULL OR room.site_id = #{siteId})
              <if test="spaceId != null">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id = #{spaceId}
                    AND (room.id = target.id OR room.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id IN
                    <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                        #{spaceIdItem}
                    </foreach>
                    AND (room.id = target.id OR room.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
            </script>
            """)
    Long selectRoomCount(@Param("siteId") Long siteId,
                         @Param("spaceId") Long spaceId,
                         @Param("spaceIds") List<Long> spaceIds);

    @Select("""
            <script>
            SELECT COUNT(1)
            FROM nexiot_energy_meter m
            LEFT JOIN nexiot_energy_space msp ON msp.id = m.space_id
                AND msp.deleted = b'0'
            WHERE m.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND (#{energyType} IS NULL OR m.energy_type = #{energyType})
              <if test="spaceId != null">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id = #{spaceId}
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id IN
                    <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                        #{spaceIdItem}
                    </foreach>
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
            </script>
            """)
    Long selectMeterCount(@Param("siteId") Long siteId,
                          @Param("spaceId") Long spaceId,
                          @Param("spaceIds") List<Long> spaceIds,
                          @Param("energyType") String energyType);

    @Select("""
            <script>
            SELECT COUNT(1)
            FROM nexiot_energy_meter_point p
            JOIN nexiot_energy_meter m ON m.id = p.meter_id
                AND m.deleted = b'0'
            LEFT JOIN nexiot_energy_space msp ON msp.id = m.space_id
                AND msp.deleted = b'0'
            WHERE p.deleted = b'0'
              AND (#{siteId} IS NULL OR m.site_id = #{siteId})
              AND (#{energyType} IS NULL OR m.energy_type = #{energyType})
              <if test="spaceId != null">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id = #{spaceId}
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
              <if test="spaceId == null and spaceIds != null and spaceIds.size > 0">
              AND EXISTS (
                  SELECT 1
                  FROM nexiot_energy_space target
                  WHERE target.deleted = b'0'
                    AND target.id IN
                    <foreach collection="spaceIds" item="spaceIdItem" open="(" separator="," close=")">
                        #{spaceIdItem}
                    </foreach>
                    AND (m.space_id = target.id OR msp.path LIKE CONCAT(target.path, '/%'))
              )
              </if>
            </script>
            """)
    Long selectPointCount(@Param("siteId") Long siteId,
                          @Param("spaceId") Long spaceId,
                          @Param("spaceIds") List<Long> spaceIds,
                          @Param("energyType") String energyType);

    @Select("""
            SELECT space_id AS spaceId,
                   COUNT(1) AS meterCount
            FROM nexiot_energy_meter
            WHERE deleted = b'0'
              AND (#{siteId} IS NULL OR site_id = #{siteId})
              AND space_id IS NOT NULL
            GROUP BY space_id
            """)
    List<SpaceMeterCountDTO> selectSpaceMeterCounts(@Param("siteId") Long siteId);

    @Data
    class UsageSummaryDTO {

        private String energyType;

        private BigDecimal usageValue;

        private BigDecimal costValue;

        private BigDecimal carbonValue;

        private BigDecimal peakValue;

        private BigDecimal flatValue;

        private BigDecimal valleyValue;

        private String unit;

        private Long dataDayCount;

        private Long warnRowCount;
    }

    @Data
    class UsageTrendDTO {

        private LocalDate statDate;

        private String energyType;

        private String unit;

        private BigDecimal usageValue;

        private BigDecimal costValue;

        private BigDecimal carbonValue;

        private Long warnRowCount;
    }

    @Data
    class UsageHourTrendDTO {

        private LocalDateTime statTime;

        private String energyType;

        private BigDecimal usageValue;

        private BigDecimal costValue;

        private BigDecimal carbonValue;
    }

    @Data
    class UsageRankingDTO {

        private Long siteId;

        private Long spaceId;

        private Long parentId;

        private String spaceType;

        private String spaceCode;

        private String spaceName;

        private String energyType;

        private String unit;

        private BigDecimal usageValue;

        private BigDecimal costValue;

        private BigDecimal carbonValue;

        private Long meterCount;

        private Long dataDayCount;

        private Long warnRowCount;
    }

    @Data
    class SpaceMeterCountDTO {

        private Long spaceId;

        private Long meterCount;
    }
}
