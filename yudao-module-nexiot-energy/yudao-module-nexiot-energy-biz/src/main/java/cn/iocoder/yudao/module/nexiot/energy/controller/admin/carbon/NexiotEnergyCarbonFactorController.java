package cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.carbon.EnergyCarbonFactorConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.carbon.NexiotEnergyCarbonFactorService;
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

@Tag(name = "管理后台 - Nexiot Energy 碳排系数")
@RestController
@RequestMapping("/nexiot-energy/carbon-factor")
@Validated
public class NexiotEnergyCarbonFactorController {

    @Resource
    private NexiotEnergyCarbonFactorService carbonFactorService;

    @PostMapping("/create")
    @Operation(summary = "创建能源碳排系数")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:carbon-factor:create')")
    public CommonResult<Long> createCarbonFactor(@Valid @RequestBody EnergyCarbonFactorSaveReqVO createReqVO) {
        return success(carbonFactorService.createCarbonFactor(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源碳排系数")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:carbon-factor:update')")
    public CommonResult<Boolean> updateCarbonFactor(@Valid @RequestBody EnergyCarbonFactorSaveReqVO updateReqVO) {
        carbonFactorService.updateCarbonFactor(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源碳排系数")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:carbon-factor:delete')")
    public CommonResult<Boolean> deleteCarbonFactor(@RequestParam("id") Long id) {
        carbonFactorService.deleteCarbonFactor(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源碳排系数")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:carbon-factor:query')")
    public CommonResult<EnergyCarbonFactorRespVO> getCarbonFactor(@RequestParam("id") Long id) {
        return success(EnergyCarbonFactorConvert.INSTANCE.convert(carbonFactorService.getCarbonFactor(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源碳排系数")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:carbon-factor:query')")
    public CommonResult<PageResult<EnergyCarbonFactorRespVO>> getCarbonFactorPage(@Valid EnergyCarbonFactorPageReqVO pageReqVO) {
        return success(EnergyCarbonFactorConvert.INSTANCE.convertPage(carbonFactorService.getCarbonFactorPage(pageReqVO)));
    }
}
