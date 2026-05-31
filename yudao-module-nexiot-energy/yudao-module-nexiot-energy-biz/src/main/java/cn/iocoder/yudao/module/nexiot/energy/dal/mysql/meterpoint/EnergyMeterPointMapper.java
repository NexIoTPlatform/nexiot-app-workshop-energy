package cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface EnergyMeterPointMapper extends BaseMapperX<EnergyMeterPointDO> {

    default PageResult<EnergyMeterPointDO> selectPage(EnergyMeterPointPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eqIfPresent(EnergyMeterPointDO::getMeterId, reqVO.getMeterId())
                .inIfPresent(EnergyMeterPointDO::getMeterId, reqVO.getMeterIds())
                .eqIfPresent(EnergyMeterPointDO::getConfigId, reqVO.getConfigId())
                .likeIfPresent(EnergyMeterPointDO::getMetricCode, reqVO.getMetricCode())
                .likeIfPresent(EnergyMeterPointDO::getMetricName, reqVO.getMetricName())
                .eqIfPresent(EnergyMeterPointDO::getProductKey, reqVO.getProductKey())
                .likeIfPresent(EnergyMeterPointDO::getDeviceId, reqVO.getDeviceId())
                .likeIfPresent(EnergyMeterPointDO::getPropertyCode, reqVO.getPropertyCode())
                .eqIfPresent(EnergyMeterPointDO::getStatus, reqVO.getStatus())
                .orderByDesc(EnergyMeterPointDO::getId));
    }

    default List<EnergyMeterPointDO> selectSimpleList(Long meterId, Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eqIfPresent(EnergyMeterPointDO::getMeterId, meterId)
                .eqIfPresent(EnergyMeterPointDO::getStatus, status)
                .orderByAsc(EnergyMeterPointDO::getMetricName)
                .orderByDesc(EnergyMeterPointDO::getId));
    }

    default List<EnergyMeterPointDO> selectListByMeterId(Long meterId) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getMeterId, meterId)
                .orderByAsc(EnergyMeterPointDO::getMetricName)
                .orderByAsc(EnergyMeterPointDO::getId));
    }

    default Long selectCountByMeterIdAndStatus(Long meterId, Integer status) {
        return selectCount(new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getMeterId, meterId)
                .eqIfPresent(EnergyMeterPointDO::getStatus, status));
    }

    default List<EnergyMeterPointDO> selectListByMeterIds(Collection<Long> meterIds, Integer status) {
        if (meterIds == null || meterIds.isEmpty()) {
            return List.of();
        }
        return selectList(new LambdaQueryWrapper<EnergyMeterPointDO>()
                .in(EnergyMeterPointDO::getMeterId, meterIds)
                .eq(status != null, EnergyMeterPointDO::getStatus, status)
                .orderByAsc(EnergyMeterPointDO::getMeterId)
                .orderByAsc(EnergyMeterPointDO::getMetricName)
                .orderByAsc(EnergyMeterPointDO::getId));
    }

    default EnergyMeterPointDO selectByDeviceMapping(Long configId, String productKey,
                                                     String deviceId, String propertyCode) {
        LambdaQueryWrapperX<EnergyMeterPointDO> query = new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getProductKey, productKey)
                .eq(EnergyMeterPointDO::getDeviceId, deviceId)
                .eq(EnergyMeterPointDO::getPropertyCode, propertyCode);
        if (configId != null) {
            query.eq(EnergyMeterPointDO::getConfigId, configId);
        } else {
            query.isNull(EnergyMeterPointDO::getConfigId);
        }
        return selectOne(query);
    }

    default List<EnergyMeterPointDO> selectListByDeviceMappings(Long configId, String productKey,
                                                                String deviceId,
                                                                Collection<String> propertyCodes,
                                                                Integer status) {
        LambdaQueryWrapper<EnergyMeterPointDO> queryWrapper = new LambdaQueryWrapper<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getProductKey, productKey)
                .eq(EnergyMeterPointDO::getDeviceId, deviceId)
                .in(propertyCodes != null && !propertyCodes.isEmpty(), EnergyMeterPointDO::getPropertyCode,
                        propertyCodes)
                .eq(status != null, EnergyMeterPointDO::getStatus, status)
                .orderByDesc(EnergyMeterPointDO::getConfigId)
                .orderByAsc(EnergyMeterPointDO::getId);
        if (configId != null) {
            queryWrapper.and(wrapper -> wrapper.eq(EnergyMeterPointDO::getConfigId, configId)
                    .or()
                    .isNull(EnergyMeterPointDO::getConfigId));
        }
        return selectList(queryWrapper);
    }

    default EnergyMeterPointDO selectByMeterIdAndMetricCode(Long meterId, String metricCode) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getMeterId, meterId)
                .eq(EnergyMeterPointDO::getMetricCode, metricCode));
    }

    default EnergyMeterPointDO selectByIdAndMeterId(Long id, Long meterId) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getId, id)
                .eq(EnergyMeterPointDO::getMeterId, meterId));
    }

    default List<EnergyMeterPointDO> selectTotalizerListByMeterId(Long meterId, Integer status) {
        return selectList(new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getMeterId, meterId)
                .eq(EnergyMeterPointDO::getIsTotalizer, true)
                .eqIfPresent(EnergyMeterPointDO::getStatus, status)
                .orderByAsc(EnergyMeterPointDO::getMetricCode)
                .orderByAsc(EnergyMeterPointDO::getId));
    }

    default EnergyMeterPointDO selectTotalizerByMeterIdAndMetricCode(Long meterId, String metricCode, Integer status) {
        return selectOne(new LambdaQueryWrapperX<EnergyMeterPointDO>()
                .eq(EnergyMeterPointDO::getMeterId, meterId)
                .eq(EnergyMeterPointDO::getMetricCode, metricCode)
                .eq(EnergyMeterPointDO::getIsTotalizer, true)
                .eqIfPresent(EnergyMeterPointDO::getStatus, status));
    }

    default Long selectCountByMeterId(Long meterId) {
        return selectCount(EnergyMeterPointDO::getMeterId, meterId);
    }
}
