package cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationExecuteReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationPreviewRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationResultPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationResultRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRulePageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRuleRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRuleSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.allocation.EnergyAllocationResultConvert;
import cn.iocoder.yudao.module.nexiot.energy.convert.allocation.EnergyAllocationRuleConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.allocation.NexiotEnergyAllocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理后台 - Nexiot Energy 分摊规则")
@RestController
@RequestMapping("/nexiot-energy/allocation-rule")
@Validated
public class NexiotEnergyAllocationRuleController {

    @Resource
    private NexiotEnergyAllocationService allocationService;

    @PostMapping("/create")
    @Operation(summary = "创建能源分摊规则")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:create')")
    public CommonResult<Long> createAllocationRule(@Valid @RequestBody EnergyAllocationRuleSaveReqVO createReqVO) {
        return success(allocationService.createAllocationRule(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源分摊规则")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:update')")
    public CommonResult<Boolean> updateAllocationRule(@Valid @RequestBody EnergyAllocationRuleSaveReqVO updateReqVO) {
        allocationService.updateAllocationRule(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源分摊规则")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:delete')")
    public CommonResult<Boolean> deleteAllocationRule(@RequestParam("id") Long id) {
        allocationService.deleteAllocationRule(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源分摊规则")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:query')")
    public CommonResult<EnergyAllocationRuleRespVO> getAllocationRule(@RequestParam("id") Long id) {
        return success(EnergyAllocationRuleConvert.INSTANCE.convert(allocationService.getAllocationRule(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源分摊规则")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:query')")
    public CommonResult<PageResult<EnergyAllocationRuleRespVO>> getAllocationRulePage(
            @Valid EnergyAllocationRulePageReqVO pageReqVO) {
        return success(EnergyAllocationRuleConvert.INSTANCE.convertPage(
                allocationService.getAllocationRulePage(pageReqVO)));
    }

    @GetMapping("/preview")
    @Operation(summary = "预览能源分摊结果")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:query')")
    public CommonResult<EnergyAllocationPreviewRespVO> previewAllocation(@Valid EnergyAllocationExecuteReqVO reqVO) {
        return success(allocationService.previewAllocation(reqVO));
    }

    @PostMapping("/execute")
    @Operation(summary = "执行能源分摊")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:execute')")
    public CommonResult<EnergyAllocationPreviewRespVO> executeAllocation(
            @Valid @RequestBody EnergyAllocationExecuteReqVO reqVO) {
        return success(allocationService.executeAllocation(reqVO));
    }

    @GetMapping("/result/page")
    @Operation(summary = "分页获取能源分摊结果")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:allocation-rule:query')")
    public CommonResult<PageResult<EnergyAllocationResultRespVO>> getAllocationResultPage(
            @Valid EnergyAllocationResultPageReqVO pageReqVO) {
        return success(EnergyAllocationResultConvert.INSTANCE.convertPage(
                allocationService.getAllocationResultPage(pageReqVO)));
    }
}
