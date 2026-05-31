package cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageRangeReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageCompareRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageRankingReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageRankingRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageSpaceTreeRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageSummaryRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageTrendRespVO;
import cn.iocoder.yudao.module.nexiot.energy.service.usage.NexiotEnergyUsageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理后台 - Nexiot Energy 用户用量主线")
@RestController
@RequestMapping("/nexiot-energy/usage")
@Validated
public class NexiotEnergyUsageController {

    @Resource
    private NexiotEnergyUsageService usageService;

    @GetMapping("/space-tree")
    @Operation(summary = "获取空间用量树")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:usage:query')")
    public CommonResult<List<EnergyUsageSpaceTreeRespVO>> getSpaceTree(
            @RequestParam(value = "siteId", required = false) Long siteId,
            @RequestParam(value = "energyType", required = false) String energyType) {
        return success(usageService.getSpaceTree(siteId, energyType));
    }

    @GetMapping("/summary")
    @Operation(summary = "获取用量汇总")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:usage:query')")
    public CommonResult<EnergyUsageSummaryRespVO> getSummary(@Valid EnergyUsageRangeReqVO reqVO) {
        return success(usageService.getSummary(reqVO));
    }

    @GetMapping("/trend")
    @Operation(summary = "获取用量趋势")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:usage:query')")
    public CommonResult<List<EnergyUsageTrendRespVO>> getTrend(@Valid EnergyUsageRangeReqVO reqVO) {
        return success(usageService.getTrend(reqVO));
    }

    @GetMapping("/compare")
    @Operation(summary = "获取多个空间用量对比")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:usage:query')")
    public CommonResult<List<EnergyUsageCompareRespVO>> getCompare(@Valid EnergyUsageRangeReqVO reqVO) {
        return success(usageService.getCompare(reqVO));
    }

    @GetMapping("/ranking")
    @Operation(summary = "获取用量排行")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:usage:query')")
    public CommonResult<List<EnergyUsageRankingRespVO>> getRanking(@Valid EnergyUsageRankingReqVO reqVO) {
        return success(usageService.getRanking(reqVO));
    }
}
