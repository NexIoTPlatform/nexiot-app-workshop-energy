package cn.iocoder.yudao.module.nexiot.energy.controller.admin.setup;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.setup.vo.EnergyRoomMeterSetupReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.setup.vo.EnergyRoomMeterSetupRespVO;
import cn.iocoder.yudao.module.nexiot.energy.service.setup.NexiotEnergySetupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理后台 - Nexiot Energy 装表配置")
@RestController
@RequestMapping("/nexiot-energy/setup")
@Validated
public class NexiotEnergySetupController {

    @Resource
    private NexiotEnergySetupService setupService;

    @PostMapping("/room-meter")
    @Operation(summary = "按房间配置水电表和测点")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:setup:create')")
    public CommonResult<EnergyRoomMeterSetupRespVO> setupRoomMeter(
            @Valid @RequestBody EnergyRoomMeterSetupReqVO reqVO) {
        return success(setupService.setupRoomMeter(reqVO));
    }
}
