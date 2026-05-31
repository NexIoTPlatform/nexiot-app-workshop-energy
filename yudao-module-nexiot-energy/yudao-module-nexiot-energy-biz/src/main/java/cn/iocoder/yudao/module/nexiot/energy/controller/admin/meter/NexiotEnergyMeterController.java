package cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterBalanceReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterBalanceRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterCardSummaryRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterDetailRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterFormulaReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterFormulaRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterReadingCorrectionReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterReadingCorrectionRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterTrendReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterTrendRespVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.meter.EnergyMeterConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.meter.NexiotEnergyMeterService;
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

@Tag(name = "管理后台 - Nexiot Energy 表计")
@RestController
@RequestMapping("/nexiot-energy/meter")
@Validated
public class NexiotEnergyMeterController {

    @Resource
    private NexiotEnergyMeterService meterService;

    @PostMapping("/create")
    @Operation(summary = "创建能源表计")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:create')")
    public CommonResult<Long> createMeter(@Valid @RequestBody EnergyMeterSaveReqVO createReqVO) {
        return success(meterService.createMeter(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新能源表计")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:update')")
    public CommonResult<Boolean> updateMeter(@Valid @RequestBody EnergyMeterSaveReqVO updateReqVO) {
        meterService.updateMeter(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源表计")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:delete')")
    public CommonResult<Boolean> deleteMeter(@RequestParam("id") Long id) {
        meterService.deleteMeter(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源表计")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<EnergyMeterRespVO> getMeter(@RequestParam("id") Long id) {
        return success(EnergyMeterConvert.INSTANCE.convert(meterService.getMeter(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源表计")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<PageResult<EnergyMeterRespVO>> getMeterPage(@Valid EnergyMeterPageReqVO pageReqVO) {
        return success(EnergyMeterConvert.INSTANCE.convertPage(meterService.getMeterPage(pageReqVO)));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获取能源表计简单列表")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<List<EnergyMeterRespVO>> getMeterSimpleList(
            @RequestParam(value = "siteId", required = false) Long siteId,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(EnergyMeterConvert.INSTANCE.convertList(meterService.getMeterSimpleList(siteId, status)));
    }

    @GetMapping({"/card-list", "/card-page"})
    @Operation(summary = "分页获取能源表计卡片")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<PageResult<EnergyMeterDetailRespVO>> getMeterCardPage(@Valid EnergyMeterPageReqVO pageReqVO) {
        return success(meterService.getMeterCardPage(pageReqVO));
    }

    @GetMapping("/card-summary")
    @Operation(summary = "获取能源表计卡片摘要")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<EnergyMeterCardSummaryRespVO> getMeterCardSummary(@Valid EnergyMeterPageReqVO pageReqVO) {
        return success(meterService.getMeterCardSummary(pageReqVO));
    }

    @GetMapping("/detail")
    @Operation(summary = "获取能源表计卡片/详情")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<EnergyMeterDetailRespVO> getMeterDetail(@RequestParam("id") Long id) {
        return success(meterService.getMeterDetail(id));
    }

    @GetMapping("/trend")
    @Operation(summary = "获取能源表计趋势")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<EnergyMeterTrendRespVO> getMeterTrend(@Valid EnergyMeterTrendReqVO reqVO) {
        return success(meterService.getMeterTrend(reqVO));
    }

    @PostMapping("/reading-correction")
    @Operation(summary = "初始化/修正能源表计读数")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:update')")
    public CommonResult<EnergyMeterReadingCorrectionRespVO> correctMeterReading(
            @Valid @RequestBody EnergyMeterReadingCorrectionReqVO reqVO) {
        return success(meterService.correctMeterReading(reqVO));
    }

    @GetMapping("/balance")
    @Operation(summary = "总分表平衡与损耗分析")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<EnergyMeterBalanceRespVO> getMeterBalance(@Valid EnergyMeterBalanceReqVO reqVO) {
        return success(meterService.getMeterBalance(reqVO));
    }

    @GetMapping("/formula-preview")
    @Operation(summary = "虚拟表公式预览")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:query')")
    public CommonResult<EnergyMeterFormulaRespVO> previewMeterFormula(@Valid EnergyMeterFormulaReqVO reqVO) {
        return success(meterService.previewMeterFormula(reqVO));
    }

    @PostMapping("/formula-materialize")
    @Operation(summary = "虚拟表公式物化")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:meter:update')")
    public CommonResult<EnergyMeterFormulaRespVO> materializeMeterFormula(
            @Valid @RequestBody EnergyMeterFormulaReqVO reqVO) {
        return success(meterService.materializeMeterFormula(reqVO));
    }
}
