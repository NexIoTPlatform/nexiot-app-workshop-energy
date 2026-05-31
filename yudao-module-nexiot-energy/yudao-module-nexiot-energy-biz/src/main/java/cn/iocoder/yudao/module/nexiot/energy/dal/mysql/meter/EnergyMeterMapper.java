package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.hutool.core.util.StrUtil;
import java.util.Collection;
import java.util.List;
import lombok.Data;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface EnergyMeterMapper extends BaseMapperX<EnergyMeterDO> {

    default PageResult<EnergyMeterDO> selectPage(EnergyMeterPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyMeterDO>()
                .eqIfPresent(EnergyMeterDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyMeterDO::getSpaceId, reqVO.getSpaceId())
                .eqIfPresent(EnergyMeterDO::getItemId, reqVO.getItemId())
                .likeIfPresent(EnergyMeterDO::getSerialNo, reqVO.getSerialNo())
                .likeIfPresent(EnergyMeterDO::getMeterCode, reqVO.getMeterCode())
                .likeIfPresent(EnergyMeterDO::getMeterName, reqVO.getMeterName())
                .eqIfPresent(EnergyMeterDO::getMeterType, reqVO.getMeterType())
                .eqIfPresent(EnergyMeterDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyMeterDO::getMeterRole, reqVO.getMeterRole())
                .eqIfPresent(EnergyMeterDO::getParentMeterId, reqVO.getParentMeterId())
                .eqIfPresent(EnergyMeterDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyMeterDO::getId));
    }

    default PageResult<EnergyMeterDO> selectCardPage(EnergyMeterPageReqVO reqVO, Collection<Long> spaceIds) {
        LambdaQueryWrapperX<EnergyMeterDO> wrapper = new LambdaQueryWrapperX<EnergyMeterDO>()
                .eqIfPresent(EnergyMeterDO::getSiteId, reqVO.getSiteId())
                .eqIfPresent(EnergyMeterDO::getItemId, reqVO.getItemId())
                .eqIfPresent(EnergyMeterDO::getMeterType, reqVO.getMeterType())
                .eqIfPresent(EnergyMeterDO::getEnergyType, reqVO.getEnergyType())
                .eqIfPresent(EnergyMeterDO::getMeterRole, reqVO.getMeterRole())
                .eqIfPresent(EnergyMeterDO::getParentMeterId, reqVO.getParentMeterId())
                .eqIfPresent(EnergyMeterDO::getStatus, reqVO.getStatus())
                .likeIfPresent(EnergyMeterDO::getMeterCode, reqVO.getMeterCode())
                .likeIfPresent(EnergyMeterDO::getMeterName, reqVO.getMeterName())
                .likeIfPresent(EnergyMeterDO::getSerialNo, reqVO.getSerialNo())
                .orderByAsc(EnergyMeterDO::getMeterName)
                .orderByDesc(EnergyMeterDO::getId);
        if (spaceIds != null) {
            if (spaceIds.isEmpty()) {
                wrapper.apply("1 = 0");
            } else {
                wrapper.in(EnergyMeterDO::getSpaceId, spaceIds);
            }
        } else {
            wrapper.eqIfPresent(EnergyMeterDO::getSpaceId, reqVO.getSpaceId());
        }
        if (StrUtil.isNotBlank(reqVO.getKeyword())) {
            String keyword = reqVO.getKeyword();
            wrapper.and(item -> item.like(EnergyMeterDO::getMeterCode, keyword)
                    .or()
                    .like(EnergyMeterDO::getMeterName, keyword)
                    .or()
                    .like(EnergyMeterDO::getSerialNo, keyword)
                    .or()
                    .like(EnergyMeterDO::getBrand, keyword)
                    .or()
                    .like(EnergyMeterDO::getModel, keyword)
                    .or()
                    .exists("""
                            SELECT 1
                            FROM nexiot_energy_meter_point point
                            WHERE point.deleted = b'0'
                              AND point.meter_id = nexiot_energy_meter.id
                              AND (point.status IS NULL OR point.status = 1)
                              AND (
                                  point.device_id LIKE CONCAT('%', {0}, '%')
                                  OR point.product_key LIKE CONCAT('%', {0}, '%')
                                  OR CONCAT(point.product_key, '/', point.device_id) LIKE CONCAT('%', {0}, '%')
                                  OR CONCAT(point.product_key, ':', point.device_id) LIKE CONCAT('%', {0}, '%')
                              )
                            """, keyword));
        }
        return selectPage(reqVO, wrapper);
    }

    @Select("""
            <script>
            SELECT COUNT(DISTINCT m.id) AS totalCount,
                   COUNT(DISTINCT CASE WHEN m.status = 1 THEN m.id END) AS enabledCount,
                   COUNT(DISTINCT CASE WHEN m.energy_type = 'electricity' THEN m.id END) AS electricityCount,
                   COUNT(DISTINCT CASE WHEN m.energy_type = 'water' THEN m.id END) AS waterCount,
                   COUNT(DISTINCT CASE WHEN p.id IS NOT NULL THEN m.id END) AS mappedMeterCount,
                   COUNT(DISTINCT CASE WHEN p.id IS NOT NULL THEN CONCAT(p.product_key, '\n', p.device_id) END) AS deviceCount,
                   COUNT(DISTINCT CASE WHEN d.state = 1 THEN CONCAT(p.product_key, '\n', p.device_id) END) AS onlineDeviceCount,
                   COUNT(DISTINCT CASE WHEN EXISTS (
                       SELECT 1
                       FROM nexiot_energy_point_data data
                       WHERE data.deleted = b'0'
                         AND data.meter_id = m.id
                       LIMIT 1
                   ) THEN m.id END) AS readingMeterCount
            FROM nexiot_energy_meter m
            LEFT JOIN nexiot_energy_meter_point p ON p.meter_id = m.id
                AND p.deleted = b'0'
                AND (p.status IS NULL OR p.status = 1)
                AND p.product_key IS NOT NULL
                AND p.device_id IS NOT NULL
            LEFT JOIN nexiot_device d ON d.product_key = p.product_key
                AND d.device_id = p.device_id
                AND d.deleted = b'0'
            WHERE m.deleted = b'0'
              <if test="reqVO.siteId != null">
              AND m.site_id = #{reqVO.siteId}
              </if>
              <if test="reqVO.itemId != null">
              AND m.item_id = #{reqVO.itemId}
              </if>
              <if test="reqVO.meterType != null and reqVO.meterType != ''">
              AND m.meter_type = #{reqVO.meterType}
              </if>
              <if test="reqVO.energyType != null and reqVO.energyType != ''">
              AND m.energy_type = #{reqVO.energyType}
              </if>
              <if test="reqVO.meterRole != null and reqVO.meterRole != ''">
              AND m.meter_role = #{reqVO.meterRole}
              </if>
              <if test="reqVO.parentMeterId != null">
              AND m.parent_meter_id = #{reqVO.parentMeterId}
              </if>
              <if test="reqVO.status != null">
              AND m.status = #{reqVO.status}
              </if>
              <if test="reqVO.meterCode != null and reqVO.meterCode != ''">
              AND m.meter_code LIKE CONCAT('%', #{reqVO.meterCode}, '%')
              </if>
              <if test="reqVO.meterName != null and reqVO.meterName != ''">
              AND m.meter_name LIKE CONCAT('%', #{reqVO.meterName}, '%')
              </if>
              <if test="reqVO.serialNo != null and reqVO.serialNo != ''">
              AND m.serial_no LIKE CONCAT('%', #{reqVO.serialNo}, '%')
              </if>
              <if test="spaceIds != null">
                <choose>
                  <when test="spaceIds.size > 0">
              AND m.space_id IN
              <foreach collection="spaceIds" item="spaceId" open="(" separator="," close=")">
                  #{spaceId}
              </foreach>
                  </when>
                  <otherwise>
              AND 1 = 0
                  </otherwise>
                </choose>
              </if>
              <if test="spaceIds == null and reqVO.spaceId != null">
              AND m.space_id = #{reqVO.spaceId}
              </if>
              <if test="reqVO.keyword != null and reqVO.keyword != ''">
              AND (
                  m.meter_code LIKE CONCAT('%', #{reqVO.keyword}, '%')
                  OR m.meter_name LIKE CONCAT('%', #{reqVO.keyword}, '%')
                  OR m.serial_no LIKE CONCAT('%', #{reqVO.keyword}, '%')
                  OR m.brand LIKE CONCAT('%', #{reqVO.keyword}, '%')
                  OR m.model LIKE CONCAT('%', #{reqVO.keyword}, '%')
                  OR EXISTS (
                      SELECT 1
                      FROM nexiot_energy_meter_point kp
                      WHERE kp.deleted = b'0'
                        AND kp.meter_id = m.id
                        AND (kp.status IS NULL OR kp.status = 1)
                        AND (
                            kp.device_id LIKE CONCAT('%', #{reqVO.keyword}, '%')
                            OR kp.product_key LIKE CONCAT('%', #{reqVO.keyword}, '%')
                            OR CONCAT(kp.product_key, '/', kp.device_id) LIKE CONCAT('%', #{reqVO.keyword}, '%')
                            OR CONCAT(kp.product_key, ':', kp.device_id) LIKE CONCAT('%', #{reqVO.keyword}, '%')
                        )
                  )
              )
              </if>
            </script>
            """)
    CardSummaryDTO selectCardSummary(@Param("reqVO") EnergyMeterPageReqVO reqVO,
                                     @Param("spaceIds") Collection<Long> spaceIds);

    default List<EnergyMeterDO> selectSimpleList(Long siteId, Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterDO>()
                .eqIfPresent(EnergyMeterDO::getSiteId, siteId)
                .eqIfPresent(EnergyMeterDO::getStatus, status)
                .orderByAsc(EnergyMeterDO::getMeterName)
                .orderByDesc(EnergyMeterDO::getId));
    }

    default List<EnergyMeterDO> selectListByFilter(Long siteId, Long spaceId, String energyType, Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterDO>()
                .eqIfPresent(EnergyMeterDO::getSiteId, siteId)
                .eqIfPresent(EnergyMeterDO::getSpaceId, spaceId)
                .eqIfPresent(EnergyMeterDO::getEnergyType, energyType)
                .eqIfPresent(EnergyMeterDO::getStatus, status)
                .orderByAsc(EnergyMeterDO::getMeterName)
                .orderByDesc(EnergyMeterDO::getId));
    }

    default EnergyMeterDO selectBySiteIdAndMeterCode(Long siteId, String meterCode) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterDO>()
                .eq(EnergyMeterDO::getSiteId, siteId)
                .eq(EnergyMeterDO::getMeterCode, meterCode));
    }

    default Long selectCountBySiteId(Long siteId) {
        return selectCount(EnergyMeterDO::getSiteId, siteId);
    }

    default Long selectCountBySpaceId(Long spaceId) {
        return selectCount(EnergyMeterDO::getSpaceId, spaceId);
    }

    default Long selectCountByItemId(Long itemId) {
        return selectCount(EnergyMeterDO::getItemId, itemId);
    }

    default List<EnergyMeterDO> selectListByParentMeterId(Long parentMeterId, Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterDO>()
                .eq(EnergyMeterDO::getParentMeterId, parentMeterId)
                .eqIfPresent(EnergyMeterDO::getStatus, status)
                .orderByAsc(EnergyMeterDO::getMeterName)
                .orderByAsc(EnergyMeterDO::getId));
    }

    @Select("""
            SELECT energy_type AS energyType, COUNT(*) AS totalCount
            FROM nexiot_energy_meter
            WHERE deleted = b'0'
            GROUP BY energy_type
            ORDER BY totalCount DESC
            """)
    List<EnergyTypeStatDTO> selectEnergyTypeStats();

    @Select("""
            SELECT site_id AS siteId, COUNT(*) AS totalCount
            FROM nexiot_energy_meter
            WHERE deleted = b'0'
            GROUP BY site_id
            ORDER BY totalCount DESC
            LIMIT 10
            """)
    List<SiteMeterStatDTO> selectSiteMeterStats();

    @Data
    class EnergyTypeStatDTO {

        private String energyType;

        private Long totalCount;
    }

    @Data
    class SiteMeterStatDTO {

        private Long siteId;

        private Long totalCount;
    }

    @Data
    class CardSummaryDTO {

        private Long totalCount;

        private Long enabledCount;

        private Long electricityCount;

        private Long waterCount;

        private Long mappedMeterCount;

        private Long readingMeterCount;

        private Long deviceCount;

        private Long onlineDeviceCount;
    }
}
