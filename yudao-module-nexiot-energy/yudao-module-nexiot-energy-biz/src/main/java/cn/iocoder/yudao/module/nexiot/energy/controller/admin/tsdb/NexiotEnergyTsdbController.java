package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tsdb;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tsdb.vo.EnergyPointDataQueryReqVO;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.DefaultEnergyTsdbService;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataQueryReq;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 能源时序存储配置接口。
 */
@Tag(name = "管理后台 - Nexiot Energy 时序存储")
@RestController
@RequestMapping("/nexiot-energy/tsdb")
@Validated
public class NexiotEnergyTsdbController {

    @Resource
    private DefaultEnergyTsdbService defaultEnergyTsdbService;

    @GetMapping("/routing-metadata")
    @Operation(summary = "获取能源时序存储路由元数据")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tsdb:query')")
    public CommonResult<Map<String, Object>> getRoutingMetadata() {
        return success(defaultEnergyTsdbService.getRoutingMetadata());
    }

    @GetMapping("/point-data")
    @Operation(summary = "查询能源测点原始数据")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tsdb:query')")
    public CommonResult<List<EnergyPointDataRespDTO>> queryPointData(EnergyPointDataQueryReqVO reqVO) {
        return success(defaultEnergyTsdbService.queryPointData(buildPointDataQueryReq(reqVO)));
    }

    @GetMapping("/point-data-page")
    @Operation(summary = "分页查询能源测点原始数据")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tsdb:query')")
    public CommonResult<PageResult<EnergyPointDataRespDTO>> queryPointDataPage(EnergyPointDataQueryReqVO reqVO) {
        EnergyPointDataQueryReq req = buildPointDataQueryReq(reqVO);
        List<EnergyPointDataRespDTO> list = defaultEnergyTsdbService.queryPointData(req);
        Long total = defaultEnergyTsdbService.countPointData(req);
        return success(new PageResult<>(list, total != null ? total : (long) list.size()));
    }

    private EnergyPointDataQueryReq buildPointDataQueryReq(EnergyPointDataQueryReqVO reqVO) {
        return EnergyPointDataQueryReq.builder()
                .storagePolicy(reqVO.getStoragePolicy())
                .siteId(reqVO.getSiteId())
                .meterId(reqVO.getMeterId())
                .pointId(reqVO.getPointId())
                .configId(reqVO.getConfigId())
                .productKey(reqVO.getProductKey())
                .deviceId(reqVO.getDeviceId())
                .propertyCode(reqVO.getPropertyCode())
                .metricCode(reqVO.getMetricCode())
                .sourceType(reqVO.getSourceType())
                .keyword(reqVO.getKeyword())
                .startTime(reqVO.getStartTime())
                .endTime(reqVO.getEndTime())
                .limit(resolveLimit(reqVO))
                .pageNo(reqVO.getPageNo())
                .pageSize(reqVO.getPageSize())
                .desc(reqVO.getDesc())
                .build();
    }

    private Integer resolveLimit(EnergyPointDataQueryReqVO reqVO) {
        if (reqVO.getLimit() != null) {
            return reqVO.getLimit();
        }
        if (reqVO.getPageSize() != null) {
            return reqVO.getPageSize();
        }
        return 200;
    }
}
