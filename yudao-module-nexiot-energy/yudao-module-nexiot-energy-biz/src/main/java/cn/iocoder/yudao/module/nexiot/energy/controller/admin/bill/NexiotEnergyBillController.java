package cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillChargeSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillConfirmReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillDetailPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillDetailRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillGenerateReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillReconciliationReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillReconciliationRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillSettlementRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillSettlementSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.bill.EnergyBillConvert;
import cn.iocoder.yudao.module.nexiot.energy.convert.bill.EnergyBillDetailConvert;
import cn.iocoder.yudao.module.nexiot.energy.service.bill.NexiotEnergyBillService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "管理后台 - Nexiot Energy 能源账单")
@RestController
@RequestMapping("/nexiot-energy/bill")
@Validated
public class NexiotEnergyBillController {

    @Resource
    private NexiotEnergyBillService billService;

    @PostMapping("/generate")
    @Operation(summary = "生成能源账单")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:generate')")
    public CommonResult<EnergyBillRespVO> generateBill(@Valid @RequestBody EnergyBillGenerateReqVO reqVO) {
        return success(EnergyBillConvert.INSTANCE.convert(billService.generateBill(reqVO)));
    }

    @PostMapping("/confirm")
    @Operation(summary = "确认能源账单")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:confirm')")
    public CommonResult<Boolean> confirmBill(@Valid @RequestBody EnergyBillConfirmReqVO reqVO) {
        billService.confirmBill(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除能源账单")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:delete')")
    public CommonResult<Boolean> deleteBill(@RequestParam("id") Long id) {
        billService.deleteBill(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取能源账单")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:query')")
    public CommonResult<EnergyBillRespVO> getBill(@RequestParam("id") Long id) {
        return success(EnergyBillConvert.INSTANCE.convert(billService.getBill(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "分页获取能源账单")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:query')")
    public CommonResult<PageResult<EnergyBillRespVO>> getBillPage(@Valid EnergyBillPageReqVO pageReqVO) {
        return success(EnergyBillConvert.INSTANCE.convertPage(billService.getBillPage(pageReqVO)));
    }

    @GetMapping("/reconciliation")
    @Operation(summary = "核对能源账单生成来源")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:query')")
    public CommonResult<EnergyBillReconciliationRespVO> getBillReconciliation(
            @Valid EnergyBillReconciliationReqVO reqVO) {
        return success(billService.getBillReconciliation(reqVO));
    }

    @GetMapping("/detail/page")
    @Operation(summary = "分页获取能源账单明细")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:query')")
    public CommonResult<PageResult<EnergyBillDetailRespVO>> getBillDetailPage(
            @Valid EnergyBillDetailPageReqVO pageReqVO) {
        return success(EnergyBillDetailConvert.INSTANCE.convertPage(billService.getBillDetailPage(pageReqVO)));
    }

    @PostMapping("/detail/save-charge")
    @Operation(summary = "保存能源账单费用项")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:adjust')")
    public CommonResult<EnergyBillDetailRespVO> saveBillCharge(@Valid @RequestBody EnergyBillChargeSaveReqVO reqVO) {
        return success(EnergyBillDetailConvert.INSTANCE.convert(billService.saveBillCharge(reqVO)));
    }

    @DeleteMapping("/detail/delete")
    @Operation(summary = "删除能源账单费用项")
    @Parameter(name = "id", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:adjust')")
    public CommonResult<Boolean> deleteBillDetail(@RequestParam("id") Long id) {
        billService.deleteBillDetail(id);
        return success(true);
    }

    @GetMapping("/settlement/get")
    @Operation(summary = "获取能源账单应收结算")
    @Parameter(name = "billId", required = true)
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:settle')")
    public CommonResult<EnergyBillSettlementRespVO> getSettlement(@RequestParam("billId") Long billId) {
        return success(billService.getSettlementByBillId(billId));
    }

    @PostMapping("/settlement/save")
    @Operation(summary = "保存能源账单应收结算")
    @PreAuthorize("@ss.hasPermission('nexiot-energy:bill:settle')")
    public CommonResult<EnergyBillSettlementRespVO> saveSettlement(
            @Valid @RequestBody EnergyBillSettlementSaveReqVO reqVO) {
        return success(billService.saveSettlement(reqVO));
    }
}
