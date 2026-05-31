package cn.iocoder.yudao.module.nexiot.energy.service.meterpoint;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_POINT_DEVICE_MAPPING_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_POINT_METRIC_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_POINT_NOT_EXISTS;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.meterpoint.EnergyMeterPointConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.meter.NexiotEnergyMeterService;
import cn.iocoder.yudao.module.nexiot.energy.service.util.NexiotEnergyCodeUtils;
import jakarta.annotation.Resource;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyMeterPointService {

    @Resource
    private EnergyMeterPointMapper meterPointMapper;
    @Resource
    private NexiotEnergyMeterService meterService;

    public Long createMeterPoint(EnergyMeterPointSaveReqVO createReqVO) {
        meterService.validateMeterExists(createReqVO.getMeterId());
        validateDeviceMappingUnique(null, createReqVO.getConfigId(), createReqVO.getProductKey(),
                createReqVO.getDeviceId(), createReqVO.getPropertyCode());
        createReqVO.setMetricCode(NexiotEnergyCodeUtils.ensureCode(createReqVO.getMetricCode(), "METRIC",
                createReqVO.getMeterId(), createReqVO.getPropertyCode()));
        validateMetricCodeUnique(null, createReqVO.getMeterId(), createReqVO.getMetricCode());
        EnergyMeterPointDO meterPoint = EnergyMeterPointConvert.INSTANCE.convert(createReqVO);
        meterPointMapper.insert(meterPoint);
        return meterPoint.getId();
    }

    public void updateMeterPoint(EnergyMeterPointSaveReqVO updateReqVO) {
        EnergyMeterPointDO existing = validateMeterPointExists(updateReqVO.getId());
        meterService.validateMeterExists(updateReqVO.getMeterId());
        validateDeviceMappingUnique(updateReqVO.getId(), updateReqVO.getConfigId(), updateReqVO.getProductKey(),
                updateReqVO.getDeviceId(), updateReqVO.getPropertyCode());
        updateReqVO.setMetricCode(StrUtil.blankToDefault(updateReqVO.getMetricCode(), existing.getMetricCode()));
        validateMetricCodeUnique(updateReqVO.getId(), updateReqVO.getMeterId(), updateReqVO.getMetricCode());
        EnergyMeterPointDO updateObj = EnergyMeterPointConvert.INSTANCE.convert(updateReqVO);
        meterPointMapper.updateById(updateObj);
    }

    public void deleteMeterPoint(Long id) {
        validateMeterPointExists(id);
        meterPointMapper.deleteById(id);
    }

    public EnergyMeterPointDO getMeterPoint(Long id) {
        return validateMeterPointExists(id);
    }

    public PageResult<EnergyMeterPointDO> getMeterPointPage(EnergyMeterPointPageReqVO pageReqVO) {
        if (pageReqVO.getSiteId() != null && pageReqVO.getMeterId() == null) {
            List<Long> meterIds = meterService.getMeterSimpleList(pageReqVO.getSiteId(), null).stream()
                    .map(EnergyMeterDO::getId)
                    .toList();
            if (meterIds.isEmpty()) {
                return PageResult.empty();
            }
            pageReqVO.setMeterIds(meterIds);
        }
        return meterPointMapper.selectPage(pageReqVO);
    }

    public List<EnergyMeterPointDO> getMeterPointSimpleList(Long meterId, Integer status) {
        return meterPointMapper.selectSimpleList(meterId, status);
    }

    private EnergyMeterPointDO validateMeterPointExists(Long id) {
        EnergyMeterPointDO meterPoint = meterPointMapper.selectById(id);
        if (meterPoint == null) {
            throw exception(ENERGY_METER_POINT_NOT_EXISTS);
        }
        return meterPoint;
    }

    private void validateDeviceMappingUnique(Long id, Long configId, String productKey,
                                             String deviceId, String propertyCode) {
        EnergyMeterPointDO meterPoint = meterPointMapper.selectByDeviceMapping(
                configId, productKey, deviceId, propertyCode);
        if (meterPoint == null) {
            return;
        }
        if (id == null || !meterPoint.getId().equals(id)) {
            throw exception(ENERGY_METER_POINT_DEVICE_MAPPING_DUPLICATE);
        }
    }

    private void validateMetricCodeUnique(Long id, Long meterId, String metricCode) {
        EnergyMeterPointDO meterPoint = meterPointMapper.selectByMeterIdAndMetricCode(meterId, metricCode);
        if (meterPoint == null) {
            return;
        }
        if (id == null || !meterPoint.getId().equals(id)) {
            throw exception(ENERGY_METER_POINT_METRIC_CODE_DUPLICATE);
        }
    }
}
