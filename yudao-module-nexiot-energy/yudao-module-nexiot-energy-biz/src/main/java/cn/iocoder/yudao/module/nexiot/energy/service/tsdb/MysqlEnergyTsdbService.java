package cn.iocoder.yudao.module.nexiot.energy.service.tsdb;

import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tsdb.EnergyPointDataDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tsdb.EnergyPointDataMapper;
import cn.iocoder.yudao.module.nexiot.energy.enums.EnergyStoragePolicyEnum;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataQueryReq;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataRespDTO;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * MySQL 基线实现。
 *
 * <p>第一阶段先用关系库存放标准化后的测点数据，确保能源链路能快速落地。
 * 后续如果切换 InfluxDB / IoTDB / TimescaleDB / TDengine，只需要补具体实现类，
 * 不需要重写上层能源业务。
 */
@Service
@RequiredArgsConstructor
public class MysqlEnergyTsdbService extends AbstractEnergyTsdbService {

    private final EnergyPointDataMapper pointDataMapper;

    @Override
    public String getPolicy() {
        return EnergyStoragePolicyEnum.MYSQL.getCode();
    }

    @Override
    public void savePointData(EnergyPointDataSaveReq req) {
        validateSaveReq(req);
        EnergyPointDataDO data = EnergyPointDataDO.builder()
                .siteId(req.getSiteId())
                .meterId(req.getMeterId())
                .pointId(req.getPointId())
                .configId(req.getConfigId())
                .productKey(req.getProductKey())
                .deviceId(req.getDeviceId())
                .propertyCode(req.getPropertyCode())
                .metricCode(req.getMetricCode())
                .sampleTime(resolveSampleTime(req.getSampleTime()))
                .sampleTimeUtc(resolveSampleTime(req.getSampleTimeUtc()))
                .utcOffsetMinutes(req.getUtcOffsetMinutes())
                .rawValue(req.getRawValue())
                .normalizedValue(req.getNormalizedValue())
                .qualityStatus(resolveQualityStatus(req.getQualityStatus()))
                .sourceType(req.getSourceType())
                .sourceTraceId(req.getSourceTraceId())
                .extraJson(req.getExtraJson())
                .build();
        data.setTenantId(req.getTenantId());
        pointDataMapper.insert(data);
    }

    @Override
    public List<EnergyPointDataRespDTO> queryPointData(EnergyPointDataQueryReq req) {
        if (req == null) {
            return List.of();
        }
        return pointDataMapper.selectByQuery(req).stream()
                .map(this::convert)
                .toList();
    }

    @Override
    public Long countPointData(EnergyPointDataQueryReq req) {
        if (req == null) {
            return 0L;
        }
        return pointDataMapper.countByQuery(req);
    }

    @Override
    public Map<String, Object> configMetadata() {
        return Map.of(
                "type", "relational",
                "table", "nexiot_energy_point_data",
                "supports", List.of("savePointData", "queryPointData"));
    }

    private EnergyPointDataRespDTO convert(EnergyPointDataDO data) {
        return EnergyPointDataRespDTO.builder()
                .id(data.getId())
                .tenantId(data.getTenantId())
                .siteId(data.getSiteId())
                .meterId(data.getMeterId())
                .pointId(data.getPointId())
                .configId(data.getConfigId())
                .productKey(data.getProductKey())
                .deviceId(data.getDeviceId())
                .propertyCode(data.getPropertyCode())
                .metricCode(data.getMetricCode())
                .sampleTime(data.getSampleTime())
                .sampleTimeUtc(data.getSampleTimeUtc())
                .utcOffsetMinutes(data.getUtcOffsetMinutes())
                .rawValue(data.getRawValue())
                .normalizedValue(data.getNormalizedValue())
                .qualityStatus(data.getQualityStatus())
                .sourceType(data.getSourceType())
                .sourceTraceId(data.getSourceTraceId())
                .extraJson(data.getExtraJson())
                .build();
    }
}
