package cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.storage.vo.EnergyStorageConfigSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.storage.EnergyStorageConfigConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.storage.NexiotEnergyStorageConfigService;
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

@Tag(name = "管理后台 - Nexiot Energy 存储策略")
@RestController
@RequestMapping("/nexiot-energy/storage-config")
@Validated
public class NexiotEnergyStorageConfigController {

    @Resource
    private NexiotEnergyStorageConfigService storageConfigService;

    @PostMapping("/create")
    @Operation(summary = "创建能源存储策略")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:storage-config:create')")
    public CommonResult<Long> createStorageConfig(@Valid @RequestBody EnergyStorageConfigSaveReqVO createReqVO) {
        return success(storageConfigService.createStorageConfig(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源存储策略")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:storage-config:update')")
    public CommonResult<Boolean> updateStorageConfig(@Valid @RequestBody EnergyStorageConfigSaveReqVO updateReqVO) {
        storageConfigService.updateStorageConfig(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源存储策略")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:storage-config:delete')")
    public CommonResult<Boolean> deleteStorageConfig(@RequestParam("id") Long id) {
        storageConfigService.deleteStorageConfig(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源存储策略")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:storage-config:query')")
    public CommonResult<EnergyStorageConfigRespVO> getStorageConfig(@RequestParam("id") Long id) {
        return success(EnergyStorageConfigConvert.INSTANCE.convert(storageConfigService.getStorageConfig(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源存储策略")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:storage-config:query')")
    public CommonResult<PageResult<EnergyStorageConfigRespVO>> getStorageConfigPage(
            @Valid EnergyStorageConfigPageReqVO pageReqVO) {
        return success(EnergyStorageConfigConvert.INSTANCE.convertPage(storageConfigService.getStorageConfigPage(pageReqVO)));
    }
}
