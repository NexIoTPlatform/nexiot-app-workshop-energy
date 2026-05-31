package cn.iocoder.yudao.module.nexiot.energy.controller.admin.aggregate;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.aggregate.vo.EnergyAggregateRebuildRespVO;
import cn.iocoder.yudao.module.nexiot.energy.service.aggregate.NexiotEnergyAggregateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理后台 - Nexiot Energy 聚合计算")
@RestController
@RequestMapping("/nexiot-energy/aggregate")
@Validated
public class NexiotEnergyAggregateController {

    @Resource
    private NexiotEnergyAggregateService aggregateService;

    @PostMapping("/rebuild")
    @Operation(summary = "重算能源聚合")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:aggregate:rebuild')")
    public CommonResult<EnergyAggregateRebuildRespVO> rebuild(Integer days, Long meterId) {
        NexiotEnergyAggregateService.AggregateRebuildResult result = aggregateService.rebuildRecentDays(
                days == null ? 7 : days, meterId);
        EnergyAggregateRebuildRespVO respVO = new EnergyAggregateRebuildRespVO();
        respVO.setStartDate(result.getStartDate());
        respVO.setEndDate(result.getEndDate());
        respVO.setMetersProcessed(result.getMetersProcessed());
        respVO.setHourRefreshCount(result.getHourRefreshCount());
        respVO.setDayRefreshCount(result.getDayRefreshCount());
        respVO.setMonthRefreshCount(result.getMonthRefreshCount());
        respVO.setSpaceDayRefreshCount(result.getSpaceDayRefreshCount());
        respVO.setSpaceMonthRefreshCount(result.getSpaceMonthRefreshCount());
        respVO.setItemDayRefreshCount(result.getItemDayRefreshCount());
        respVO.setItemMonthRefreshCount(result.getItemMonthRefreshCount());
        return success(respVO);
    }
}
