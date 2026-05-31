package cn.iocoder.yudao.module.nexiot.energy.service.tsdb;

import cn.iocoder.yudao.module.nexiot.energy.enums.EnergyStoragePolicyEnum;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataQueryReq;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataRespDTO;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 空实现，便于在未接入具体时序库时安全降级。
 */
@Service
public class NoneEnergyTsdbService extends AbstractEnergyTsdbService {

    @Override
    public String getPolicy() {
        return EnergyStoragePolicyEnum.NONE.getCode();
    }

    @Override
    public void savePointData(EnergyPointDataSaveReq req) {
        // no-op
    }

    @Override
    public List<EnergyPointDataRespDTO> queryPointData(EnergyPointDataQueryReq req) {
        return List.of();
    }

    @Override
    public Long countPointData(EnergyPointDataQueryReq req) {
        return 0L;
    }

    @Override
    public Map<String, Object> configMetadata() {
        return Map.of("type", "none");
    }
}
