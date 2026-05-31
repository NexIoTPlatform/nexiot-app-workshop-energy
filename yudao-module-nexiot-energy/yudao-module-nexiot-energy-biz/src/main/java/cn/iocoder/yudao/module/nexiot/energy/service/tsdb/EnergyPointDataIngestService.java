package cn.iocoder.yudao.module.nexiot.energy.service.tsdb;

import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataQueryReq;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataRespDTO;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 能源测点数据入库门面。
 */
@Service
@RequiredArgsConstructor
public class EnergyPointDataIngestService {

    private final EnergyTsdbService energyTsdbService;

    public void savePointData(EnergyPointDataSaveReq req) {
        energyTsdbService.savePointData(req);
    }

    public List<EnergyPointDataRespDTO> queryPointData(EnergyPointDataQueryReq req) {
        return energyTsdbService.queryPointData(req);
    }
}
