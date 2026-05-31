package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.meterpoint.EnergyMeterPointConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.meterpoint.NexiotEnergyMeterPointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;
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

@Tag(name = "管理后台 - Nexiot Energy 测点映射")
@RestController
@RequestMapping("/nexiot-energy/meter-point")
@Validated
public class NexiotEnergyMeterPointController {

    @Resource
    private NexiotEnergyMeterPointService meterPointService;

    @PostMapping("/create")
    @Operation(summary = "创建能源测点")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter-point:create')")
    public CommonResult<Long> createMeterPoint(@Valid @RequestBody EnergyMeterPointSaveReqVO createReqVO) {
        return success(meterPointService.createMeterPoint(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源测点")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter-point:update')")
    public CommonResult<Boolean> updateMeterPoint(@Valid @RequestBody EnergyMeterPointSaveReqVO updateReqVO) {
        meterPointService.updateMeterPoint(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源测点")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter-point:delete')")
    public CommonResult<Boolean> deleteMeterPoint(@RequestParam("id") Long id) {
        meterPointService.deleteMeterPoint(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源测点")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter-point:query')")
    public CommonResult<EnergyMeterPointRespVO> getMeterPoint(@RequestParam("id") Long id) {
        return success(EnergyMeterPointConvert.INSTANCE.convert(meterPointService.getMeterPoint(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源测点")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter-point:query')")
    public CommonResult<PageResult<EnergyMeterPointRespVO>> getMeterPointPage(
            @Valid EnergyMeterPointPageReqVO pageReqVO) {
        return success(EnergyMeterPointConvert.INSTANCE.convertPage(meterPointService.getMeterPointPage(pageReqVO)));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获取能源测点简单列表")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter-point:query')")
    public CommonResult<List<EnergyMeterPointRespVO>> getMeterPointSimpleList(
            @RequestParam(value = "meterId", required = false) Long meterId,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(EnergyMeterPointConvert.INSTANCE.convertList(meterPointService.getMeterPointSimpleList(meterId, status)));
    }
}
