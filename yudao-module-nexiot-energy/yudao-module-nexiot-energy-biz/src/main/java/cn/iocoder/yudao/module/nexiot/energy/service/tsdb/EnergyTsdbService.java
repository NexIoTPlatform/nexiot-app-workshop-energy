package cn.iocoder.yudao.module.nexiot.energy.service.tsdb;

import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataQueryReq;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataRespDTO;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 能源时序存储统一接口。
 */
public interface EnergyTsdbService {

    /**
     * 返回当前实现对应的存储策略编码。
     */
    String getPolicy();

    /**
     * 保存标准化后的测点数据。
     */
    void savePointData(EnergyPointDataSaveReq req);

    /**
     * 查询原始测点数据。
     */
    List<EnergyPointDataRespDTO> queryPointData(EnergyPointDataQueryReq req);

    /**
     * 统计原始测点数据数量。具体时序库暂不支持时可以返回 null。
     */
    default Long countPointData(EnergyPointDataQueryReq req) {
        return null;
    }

    /**
     * 返回当前实现的配置元数据，便于后续做管理页展示。
     */
    default Map<String, Object> configMetadata() {
        return Collections.emptyMap();
    }
}
