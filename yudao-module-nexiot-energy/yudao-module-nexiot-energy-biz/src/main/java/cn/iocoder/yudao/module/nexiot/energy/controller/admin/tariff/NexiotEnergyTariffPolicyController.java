package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicyPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicyRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicySaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.tariff.EnergyTariffPolicyConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.tariff.NexiotEnergyTariffPolicyService;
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

@Tag(name = "管理后台 - Nexiot Energy 费率策略")
@RestController
@RequestMapping("/nexiot-energy/tariff-policy")
@Validated
public class NexiotEnergyTariffPolicyController {

    @Resource
    private NexiotEnergyTariffPolicyService tariffPolicyService;

    @PostMapping("/create")
    @Operation(summary = "创建能源费率策略")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-policy:create')")
    public CommonResult<Long> createTariffPolicy(@Valid @RequestBody EnergyTariffPolicySaveReqVO createReqVO) {
        return success(tariffPolicyService.createTariffPolicy(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源费率策略")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-policy:update')")
    public CommonResult<Boolean> updateTariffPolicy(@Valid @RequestBody EnergyTariffPolicySaveReqVO updateReqVO) {
        tariffPolicyService.updateTariffPolicy(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源费率策略")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-policy:delete')")
    public CommonResult<Boolean> deleteTariffPolicy(@RequestParam("id") Long id) {
        tariffPolicyService.deleteTariffPolicy(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源费率策略")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-policy:query')")
    public CommonResult<EnergyTariffPolicyRespVO> getTariffPolicy(@RequestParam("id") Long id) {
        return success(EnergyTariffPolicyConvert.INSTANCE.convert(tariffPolicyService.getTariffPolicy(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源费率策略")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-policy:query')")
    public CommonResult<PageResult<EnergyTariffPolicyRespVO>> getTariffPolicyPage(@Valid EnergyTariffPolicyPageReqVO pageReqVO) {
        return success(EnergyTariffPolicyConvert.INSTANCE.convertPage(tariffPolicyService.getTariffPolicyPage(pageReqVO)));
    }
}
