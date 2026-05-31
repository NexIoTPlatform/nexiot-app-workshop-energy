package cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodTemplateReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodTemplateRespVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.tariffperiod.EnergyTariffPeriodConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.tariffperiod.NexiotEnergyTariffPeriodService;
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

@Tag(name = "管理后台 - Nexiot Energy 峰平谷时段")
@RestController
@RequestMapping("/nexiot-energy/tariff-period")
@Validated
public class NexiotEnergyTariffPeriodController {

    @Resource
    private NexiotEnergyTariffPeriodService tariffPeriodService;

    @PostMapping("/create")
    @Operation(summary = "创建能源峰平谷时段")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-period:create')")
    public CommonResult<Long> createTariffPeriod(@Valid @RequestBody EnergyTariffPeriodSaveReqVO createReqVO) {
        return success(tariffPeriodService.createTariffPeriod(createReqVO));
    }

    @PostMapping("/apply-common-template")
    @Operation(summary = "生成常用峰平谷模板")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-period:create')")
    public CommonResult<EnergyTariffPeriodTemplateRespVO> applyCommonTemplate(
            @Valid @RequestBody EnergyTariffPeriodTemplateReqVO templateReqVO) {
        return success(tariffPeriodService.applyCommonTemplate(templateReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源峰平谷时段")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-period:update')")
    public CommonResult<Boolean> updateTariffPeriod(@Valid @RequestBody EnergyTariffPeriodSaveReqVO updateReqVO) {
        tariffPeriodService.updateTariffPeriod(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源峰平谷时段")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-period:delete')")
    public CommonResult<Boolean> deleteTariffPeriod(@RequestParam("id") Long id) {
        tariffPeriodService.deleteTariffPeriod(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源峰平谷时段")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-period:query')")
    public CommonResult<EnergyTariffPeriodRespVO> getTariffPeriod(@RequestParam("id") Long id) {
        return success(EnergyTariffPeriodConvert.INSTANCE.convert(tariffPeriodService.getTariffPeriod(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源峰平谷时段")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:tariff-period:query')")
    public CommonResult<PageResult<EnergyTariffPeriodRespVO>> getTariffPeriodPage(
            @Valid EnergyTariffPeriodPageReqVO pageReqVO) {
        return success(EnergyTariffPeriodConvert.INSTANCE.convertPage(
                tariffPeriodService.getTariffPeriodPage(pageReqVO)));
    }
}
