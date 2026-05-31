package cn.iocoder.yudao.module.nexiot.energy.service.tsdb;

import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 能源时序存储抽象基类。
 */
public abstract class AbstractEnergyTsdbService implements EnergyTsdbService {

    protected void validateSaveReq(EnergyPointDataSaveReq req) {
        Objects.requireNonNull(req, "EnergyPointDataSaveReq 不能为空");
        Objects.requireNonNull(req.getTenantId(), "tenantId 不能为空");
        Objects.requireNonNull(req.getMeterId(), "meterId 不能为空");
        Objects.requireNonNull(req.getPointId(), "pointId 不能为空");
    }

    protected LocalDateTime resolveSampleTime(LocalDateTime sampleTime) {
        return sampleTime != null ? sampleTime : LocalDateTime.now();
    }

    protected Integer resolveQualityStatus(Integer qualityStatus) {
        return qualityStatus != null ? qualityStatus : 0;
    }
}
