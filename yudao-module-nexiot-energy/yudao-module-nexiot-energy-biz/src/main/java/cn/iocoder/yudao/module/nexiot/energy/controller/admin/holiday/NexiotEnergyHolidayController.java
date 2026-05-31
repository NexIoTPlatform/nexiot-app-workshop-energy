package cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayImportReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayImportRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidaySaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayTemplateImportReqVO;
import cn.iocoder.yudao.module.nexiot.energy.service.holiday.NexiotEnergyHolidayService;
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

@Tag(name = "管理后台 - Nexiot Energy 节假日日历")
@RestController
@RequestMapping("/nexiot-energy/holiday")
@Validated
public class NexiotEnergyHolidayController {

    @Resource
    private NexiotEnergyHolidayService holidayService;

    @PostMapping("/create")
    @Operation(summary = "创建节假日日历")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:holiday:create')")
    public CommonResult<Long> createHoliday(@Valid @RequestBody EnergyHolidaySaveReqVO createReqVO) {
        return success(holidayService.createHoliday(createReqVO));
    }

    @PostMapping("/import-china-template")
    @Operation(summary = "导入国家法定节假日和补班")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:holiday:create')")
    public CommonResult<EnergyHolidayImportRespVO> importChinaHolidayTemplate(
            @Valid @RequestBody EnergyHolidayImportReqVO importReqVO) {
        return success(holidayService.importChinaHolidayTemplate(importReqVO));
    }

    @PostMapping("/import-template")
    @Operation(summary = "导入用户维护的节假日模板")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:holiday:create')")
    public CommonResult<EnergyHolidayImportRespVO> importHolidayTemplate(
            @Valid @RequestBody EnergyHolidayTemplateImportReqVO importReqVO) {
        return success(holidayService.importHolidayTemplate(importReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新节假日日历")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:holiday:update')")
    public CommonResult<Boolean> updateHoliday(@Valid @RequestBody EnergyHolidaySaveReqVO updateReqVO) {
        holidayService.updateHoliday(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除节假日日历")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:holiday:delete')")
    public CommonResult<Boolean> deleteHoliday(@RequestParam("id") Long id) {
        holidayService.deleteHoliday(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取节假日日历")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:holiday:query')")
    public CommonResult<EnergyHolidayRespVO> getHoliday(@RequestParam("id") Long id) {
        return success(holidayService.getHoliday(id));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取节假日日历")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:holiday:query')")
    public CommonResult<PageResult<EnergyHolidayRespVO>> getHolidayPage(@Valid EnergyHolidayPageReqVO pageReqVO) {
        return success(holidayService.getHolidayPage(pageReqVO));
    }
}
