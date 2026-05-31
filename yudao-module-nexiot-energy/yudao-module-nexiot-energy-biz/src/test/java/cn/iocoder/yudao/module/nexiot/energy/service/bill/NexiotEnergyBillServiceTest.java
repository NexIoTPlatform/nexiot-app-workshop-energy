package cn.iocoder.yudao.module.nexiot.energy.service.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillChargeSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillConfirmReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillGenerateReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillReconciliationReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillReconciliationRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillSettlementRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillSettlementSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterBalanceReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterBalanceRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceMonthDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationResultDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillDetailDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.bill.EnergyBillSettlementDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariff.EnergyTariffPolicyDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergySpaceMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.allocation.EnergyAllocationResultMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.bill.EnergyBillDetailMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.bill.EnergyBillMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.bill.EnergyBillSettlementMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.meter.NexiotEnergyMeterService;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import cn.iocoder.yudao.module.nexiot.energy.service.tariff.NexiotEnergyTariffPolicyService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class NexiotEnergyBillServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyBillService service;

    @Mock
    private EnergyBillMapper billMapper;
    @Mock
    private EnergyBillDetailMapper billDetailMapper;
    @Mock
    private EnergySpaceMonthMapper spaceMonthMapper;
    @Mock
    private EnergyAllocationResultMapper allocationResultMapper;
    @Mock
    private EnergyBillSettlementMapper billSettlementMapper;
    @Mock
    private NexiotEnergySiteService siteService;
    @Mock
    private NexiotEnergyTariffPolicyService tariffPolicyService;
    @Mock
    private NexiotEnergyMeterService meterService;

    @Test
    void generateBill_whenSpaceMonthAndAllocationResult_shouldCreateDraftBillAndDetails() {
        LocalDate billMonth = LocalDate.of(2026, 4, 1);
        EnergySiteDO site = EnergySiteDO.builder().id(10L).name("总部园区").build();
        site.setTenantId(100L);
        when(siteService.validateSiteExists(10L)).thenReturn(site);
        when(billMapper.selectBySiteIdAndEnergyTypeAndBillMonth(10L, "electricity", billMonth)).thenReturn(null);
        when(spaceMonthMapper.selectListBySiteIdAndEnergyTypeAndStatMonth(10L, "electricity", billMonth))
                .thenReturn(List.of(buildSpaceMonth()));
        when(allocationResultMapper.selectListBySiteIdAndEnergyTypeAndStatGranularityAndPeriodDate(
                10L, "electricity", "month", billMonth)).thenReturn(List.of(buildAllocationResult()));
        doAnswer(invocation -> {
            EnergyBillDO bill = invocation.getArgument(0);
            bill.setId(900L);
            return 1;
        }).when(billMapper).insert(any(EnergyBillDO.class));
        when(billDetailMapper.insertBatch(anyCollection())).thenReturn(true);

        EnergyBillDO bill = service.generateBill(buildGenerateReq());

        assertEquals(900L, bill.getId());
        assertEquals(100L, bill.getTenantId());
        assertEquals("ENERGY-10-electricity-202604", bill.getBillNo());
        assertEquals(NexiotEnergyBillService.BILL_STATUS_DRAFT, bill.getBillStatus());
        assertEquals(new BigDecimal("120.00000000"), bill.getBaseUsageValue());
        assertEquals(new BigDecimal("60.00000000"), bill.getBaseCostValue());
        assertEquals(new BigDecimal("30.00000000"), bill.getAllocationUsageValue());
        assertEquals(new BigDecimal("15.00000000"), bill.getAllocationCostValue());
        assertEquals(new BigDecimal("150.00000000"), bill.getTotalUsageValue());
        assertEquals(new BigDecimal("75.00000000"), bill.getTotalCostValue());
        assertEquals(2, bill.getDetailCount());

        @SuppressWarnings({"unchecked", "rawtypes"})
        ArgumentCaptor<Collection<EnergyBillDetailDO>> detailCaptor =
                (ArgumentCaptor) ArgumentCaptor.forClass(Collection.class);
        verify(billDetailMapper).insertBatch(detailCaptor.capture());
        List<EnergyBillDetailDO> details = List.copyOf(detailCaptor.getValue());
        assertEquals(2, details.size());
        assertEquals(900L, details.get(0).getBillId());
        assertEquals(100L, details.get(0).getTenantId());
        assertEquals(NexiotEnergyBillService.LINE_TYPE_BASE, details.get(0).getLineType());
        assertEquals(NexiotEnergyBillService.SOURCE_TYPE_SPACE_MONTH, details.get(0).getSourceType());
        assertEquals(new BigDecimal("120.00000000"), details.get(0).getUsageValue());
        assertEquals(NexiotEnergyBillService.LINE_TYPE_ALLOCATION, details.get(1).getLineType());
        assertEquals(NexiotEnergyBillService.SOURCE_TYPE_ALLOCATION_RESULT, details.get(1).getSourceType());
        assertEquals(new BigDecimal("30.00000000"), details.get(1).getUsageValue());
    }

    @Test
    void confirmBill_whenDraft_shouldFreezeBill() {
        EnergyBillDO bill = EnergyBillDO.builder()
                .id(900L)
                .billStatus(NexiotEnergyBillService.BILL_STATUS_DRAFT)
                .build();
        when(billMapper.selectById(900L)).thenReturn(bill);
        EnergyBillConfirmReqVO reqVO = new EnergyBillConfirmReqVO();
        reqVO.setId(900L);
        reqVO.setRemark("财务已复核");

        service.confirmBill(reqVO);

        ArgumentCaptor<EnergyBillDO> captor = ArgumentCaptor.forClass(EnergyBillDO.class);
        verify(billMapper).updateById(captor.capture());
        EnergyBillDO updated = captor.getValue();
        assertEquals(NexiotEnergyBillService.BILL_STATUS_CONFIRMED, updated.getBillStatus());
        assertEquals("财务已复核", updated.getRemark());
        assertEquals("系统", updated.getConfirmedUserName());
        assertNotNull(updated.getConfirmedTime());
    }

    @Test
    void generateBill_whenExistingDraftWithEditableCharge_shouldPreserveChargeAndRefreshSourceDetails() {
        LocalDate billMonth = LocalDate.of(2026, 4, 1);
        EnergySiteDO site = EnergySiteDO.builder().id(10L).name("总部园区").build();
        site.setTenantId(100L);
        EnergyBillDO existingBill = buildDraftBill();
        when(siteService.validateSiteExists(10L)).thenReturn(site);
        when(billMapper.selectBySiteIdAndEnergyTypeAndBillMonth(10L, "electricity", billMonth))
                .thenReturn(existingBill);
        when(billDetailMapper.selectListByBillId(900L)).thenReturn(List.of(
                EnergyBillDetailDO.builder()
                        .billId(900L)
                        .lineType(NexiotEnergyBillService.LINE_TYPE_BASE)
                        .usageValue(new BigDecimal("10"))
                        .costValue(new BigDecimal("5"))
                        .carbonValue(BigDecimal.ZERO)
                        .build(),
                EnergyBillDetailDO.builder()
                        .billId(900L)
                        .siteId(10L)
                        .energyType("electricity")
                        .billMonth(billMonth)
                        .spaceId(201L)
                        .lineType(NexiotEnergyBillService.LINE_TYPE_ADJUSTMENT)
                        .sourceType(NexiotEnergyBillService.SOURCE_TYPE_MANUAL)
                        .usageValue(BigDecimal.ZERO)
                        .costValue(new BigDecimal("-8"))
                        .carbonValue(BigDecimal.ZERO)
                        .qualityStatus(0)
                        .remark("人工减免")
                        .build()));
        when(spaceMonthMapper.selectListBySiteIdAndEnergyTypeAndStatMonth(10L, "electricity", billMonth))
                .thenReturn(List.of(buildSpaceMonth()));
        when(allocationResultMapper.selectListBySiteIdAndEnergyTypeAndStatGranularityAndPeriodDate(
                10L, "electricity", "month", billMonth)).thenReturn(List.of());
        when(billDetailMapper.insertBatch(anyCollection())).thenReturn(true);

        EnergyBillDO bill = service.generateBill(buildGenerateReq());

        assertEquals(new BigDecimal("52.00000000"), bill.getTotalCostValue());
        assertEquals(new BigDecimal("-8.00000000"), bill.getAdjustmentCostValue());
        assertEquals(2, bill.getDetailCount());
        verify(billDetailMapper).deleteByBillId(900L);
        ArgumentCaptor<Collection<EnergyBillDetailDO>> detailCaptor =
                captorForDetailCollection();
        verify(billDetailMapper).insertBatch(detailCaptor.capture());
        List<EnergyBillDetailDO> details = List.copyOf(detailCaptor.getValue());
        assertEquals(2, details.size());
        assertEquals(NexiotEnergyBillService.LINE_TYPE_ADJUSTMENT, details.get(0).getLineType());
        assertEquals("人工减免", details.get(0).getRemark());
        assertEquals(NexiotEnergyBillService.LINE_TYPE_BASE, details.get(1).getLineType());
    }

    @Test
    void saveBillCharge_whenDemandUsesTariff_shouldInsertFeeAndRecalculateBill() {
        EnergyBillDO bill = buildDraftBill();
        EnergyTariffPolicyDO policy = EnergyTariffPolicyDO.builder()
                .id(88L)
                .demandPrice(new BigDecimal("40"))
                .capacityPrice(new BigDecimal("30"))
                .build();
        when(billMapper.selectById(900L)).thenReturn(bill);
        when(tariffPolicyService.getActivePolicy(10L, "electricity", LocalDate.of(2026, 4, 1).atStartOfDay()))
                .thenReturn(policy);
        when(billDetailMapper.selectListByBillId(900L)).thenReturn(List.of(
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_BASE, "100", "60", "12"),
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_DEMAND, "3", "120", "0"),
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_CAPACITY, "2", "60", "0")));

        EnergyBillChargeSaveReqVO demandReqVO = buildChargeReq(NexiotEnergyBillService.LINE_TYPE_DEMAND, "3");
        EnergyBillDetailDO demandDetail = service.saveBillCharge(demandReqVO);

        assertEquals(NexiotEnergyBillService.LINE_TYPE_DEMAND, demandDetail.getLineType());
        assertEquals(NexiotEnergyBillService.SOURCE_TYPE_TARIFF_POLICY, demandDetail.getSourceType());
        assertEquals(88L, demandDetail.getSourceId());
        assertEquals(new BigDecimal("120.00000000"), demandDetail.getCostValue());
        assertEquals(new BigDecimal("240.00000000"), bill.getTotalCostValue());
        verify(billMapper).updateById(bill);
    }

    @Test
    void saveBillCharge_whenCapacityUsesTariff_shouldInsertFeeAndRecalculateBill() {
        EnergyBillDO bill = buildDraftBill();
        EnergyTariffPolicyDO policy = EnergyTariffPolicyDO.builder()
                .id(88L)
                .capacityPrice(new BigDecimal("30"))
                .build();
        when(billMapper.selectById(900L)).thenReturn(bill);
        when(tariffPolicyService.getActivePolicy(10L, "electricity", LocalDate.of(2026, 4, 1).atStartOfDay()))
                .thenReturn(policy);
        when(billDetailMapper.selectListByBillId(900L)).thenReturn(List.of(
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_BASE, "100", "60", "12"),
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_CAPACITY, "2", "60", "0")));

        EnergyBillChargeSaveReqVO reqVO = buildChargeReq(NexiotEnergyBillService.LINE_TYPE_CAPACITY, "2");
        EnergyBillDetailDO detail = service.saveBillCharge(reqVO);

        assertEquals(NexiotEnergyBillService.LINE_TYPE_CAPACITY, detail.getLineType());
        assertEquals(NexiotEnergyBillService.SOURCE_TYPE_TARIFF_POLICY, detail.getSourceType());
        assertEquals(88L, detail.getSourceId());
        assertEquals(new BigDecimal("60.00000000"), detail.getCostValue());
        assertEquals(new BigDecimal("120.00000000"), bill.getTotalCostValue());
    }

    @Test
    void saveBillCharge_whenPowerFactorNegativeRate_shouldCreateReward() {
        EnergyBillDO bill = buildDraftBill();
        bill.setTotalCostValue(new BigDecimal("200.00000000"));
        when(billMapper.selectById(900L)).thenReturn(bill);
        when(billDetailMapper.selectListByBillId(900L)).thenReturn(List.of(
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_BASE, "100", "200", "12"),
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_POWER_FACTOR, "-5", "-10", "0")));

        EnergyBillChargeSaveReqVO reqVO = buildChargeReq(NexiotEnergyBillService.LINE_TYPE_POWER_FACTOR, null);
        reqVO.setRateValue(new BigDecimal("-5"));
        EnergyBillDetailDO detail = service.saveBillCharge(reqVO);

        assertEquals(new BigDecimal("-5.00000000"), detail.getUsageValue());
        assertEquals(new BigDecimal("-10.00000000"), detail.getCostValue());
        assertEquals(new BigDecimal("190.00000000"), bill.getTotalCostValue());
    }

    @Test
    void saveBillCharge_whenLineLossParentMeterProvided_shouldUseBalanceLossAndTariffPrice() {
        EnergyBillDO bill = buildDraftBill();
        when(billMapper.selectById(900L)).thenReturn(bill);
        EnergyMeterBalanceRespVO balanceRespVO = new EnergyMeterBalanceRespVO();
        balanceRespVO.setLossValue(new BigDecimal("12"));
        when(meterService.getMeterBalance(any(EnergyMeterBalanceReqVO.class))).thenReturn(balanceRespVO);
        when(tariffPolicyService.resolvePrice(10L, "electricity", LocalDate.of(2026, 4, 1).atStartOfDay()))
                .thenReturn(new BigDecimal("0.8"));
        when(tariffPolicyService.calculateUsageCost(10L, "electricity",
                LocalDate.of(2026, 4, 1).atStartOfDay(), new BigDecimal("12.00000000"), new BigDecimal("0.8")))
                .thenReturn(new BigDecimal("9.6"));
        when(billDetailMapper.selectListByBillId(900L)).thenReturn(List.of(
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_BASE, "100", "60", "12"),
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_LINE_LOSS, "12", "9.6", "0")));

        EnergyBillChargeSaveReqVO reqVO = buildChargeReq(NexiotEnergyBillService.LINE_TYPE_LINE_LOSS, null);
        reqVO.setParentMeterId(700L);
        EnergyBillDetailDO detail = service.saveBillCharge(reqVO);

        assertEquals(new BigDecimal("12.00000000"), detail.getUsageValue());
        assertEquals(new BigDecimal("9.60000000"), detail.getCostValue());
        assertEquals(NexiotEnergyBillService.SOURCE_TYPE_METER_BALANCE, detail.getSourceType());
        assertEquals(700L, detail.getSourceId());
        ArgumentCaptor<EnergyMeterBalanceReqVO> balanceReqCaptor =
                ArgumentCaptor.forClass(EnergyMeterBalanceReqVO.class);
        verify(meterService).getMeterBalance(balanceReqCaptor.capture());
        assertEquals(LocalDate.of(2026, 4, 1), balanceReqCaptor.getValue().getStartDate());
        assertEquals(LocalDate.of(2026, 4, 1), balanceReqCaptor.getValue().getEndDate());
    }

    @Test
    void saveSettlement_whenPartialPaid_shouldCalculateOutstandingAndPersistInvoiceInfo() {
        EnergyBillDO bill = buildDraftBill();
        bill.setBillNo("ENERGY-10-electricity-202604");
        bill.setTotalCostValue(new BigDecimal("240.00000000"));
        when(billMapper.selectById(900L)).thenReturn(bill);
        when(billSettlementMapper.selectByBillId(900L)).thenReturn(null);
        doAnswer(invocation -> {
            EnergyBillSettlementDO settlement = invocation.getArgument(0);
            settlement.setId(600L);
            return 1;
        }).when(billSettlementMapper).insert(any(EnergyBillSettlementDO.class));

        EnergyBillSettlementSaveReqVO reqVO = new EnergyBillSettlementSaveReqVO();
        reqVO.setBillId(900L);
        reqVO.setPaidAmount(new BigDecimal("100"));
        reqVO.setInvoiceStatus("pending");
        reqVO.setInvoiceTitle("上海园区");
        EnergyBillSettlementRespVO result = service.saveSettlement(reqVO);

        assertEquals(600L, result.getId());
        assertEquals("SETTLE-ENERGY-10-electricity-202604", result.getSettlementNo());
        assertEquals("partial", result.getSettlementStatus());
        assertEquals(new BigDecimal("240.00000000"), result.getReceivableAmount());
        assertEquals(new BigDecimal("100.00000000"), result.getPaidAmount());
        assertEquals(new BigDecimal("140.00000000"), result.getOutstandingAmount());
        assertEquals("pending", result.getInvoiceStatus());
        assertEquals("上海园区", result.getInvoiceTitle());
    }

    @Test
    void getBillReconciliation_whenSourceWarnAndBillDiff_shouldReturnReviewIssues() {
        LocalDate billMonth = LocalDate.of(2026, 4, 1);
        EnergyBillDO bill = buildDraftBill();
        bill.setTotalCostValue(new BigDecimal("60.00000000"));
        EnergySpaceMonthDO spaceMonth = buildSpaceMonth();
        spaceMonth.setQualityStatus(1);
        when(billMapper.selectBySiteIdAndEnergyTypeAndBillMonth(10L, "electricity", billMonth)).thenReturn(bill);
        when(spaceMonthMapper.selectListBySiteIdAndEnergyTypeAndStatMonth(10L, "electricity", billMonth))
                .thenReturn(List.of(spaceMonth));
        when(allocationResultMapper.selectListBySiteIdAndEnergyTypeAndStatGranularityAndPeriodDate(
                10L, "electricity", "month", billMonth)).thenReturn(List.of(buildAllocationResult()));
        when(billDetailMapper.selectListByBillId(900L)).thenReturn(List.of(
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_BASE, "120", "60", "24"),
                buildBillDetail(NexiotEnergyBillService.LINE_TYPE_ADJUSTMENT, "0", "-8", "0")));

        EnergyBillReconciliationRespVO result = service.getBillReconciliation(buildReconciliationReq());

        assertEquals(900L, result.getBillId());
        assertEquals(2L, result.getSourceLineCount());
        assertEquals(1L, result.getAdjustmentLineCount());
        assertEquals(1L, result.getWarningLineCount());
        assertEquals(new BigDecimal("150.00000000"), result.getSourceUsageValue());
        assertEquals(new BigDecimal("75.00000000"), result.getSourceCostValue());
        assertEquals(new BigDecimal("67.00000000"), result.getExpectedCostValue());
        assertEquals(new BigDecimal("-7.00000000"), result.getCostDiffValue());
        assertEquals(true, result.getCanGenerate());
        assertEquals(true, result.getNeedReview());
        assertEquals(List.of("SOURCE_WARN", "BILL_DIFF", "MANUAL_CHARGE_KEPT"),
                result.getIssues().stream().map(EnergyBillReconciliationRespVO.Issue::getCode).toList());
    }

    private EnergyBillGenerateReqVO buildGenerateReq() {
        EnergyBillGenerateReqVO reqVO = new EnergyBillGenerateReqVO();
        reqVO.setSiteId(10L);
        reqVO.setEnergyType("electricity");
        reqVO.setBillMonth(LocalDate.of(2026, 4, 20));
        return reqVO;
    }

    private EnergyBillReconciliationReqVO buildReconciliationReq() {
        EnergyBillReconciliationReqVO reqVO = new EnergyBillReconciliationReqVO();
        reqVO.setSiteId(10L);
        reqVO.setEnergyType("electricity");
        reqVO.setBillMonth(LocalDate.of(2026, 4, 20));
        return reqVO;
    }

    private EnergySpaceMonthDO buildSpaceMonth() {
        return EnergySpaceMonthDO.builder()
                .id(1001L)
                .siteId(10L)
                .spaceId(201L)
                .statMonth(LocalDate.of(2026, 4, 1))
                .energyType("electricity")
                .usageValue(new BigDecimal("120"))
                .costValue(new BigDecimal("60"))
                .carbonValue(new BigDecimal("24"))
                .qualityStatus(0)
                .build();
    }

    private EnergyAllocationResultDO buildAllocationResult() {
        return EnergyAllocationResultDO.builder()
                .id(2001L)
                .ruleId(1L)
                .siteId(10L)
                .ruleCode("COMMON_POWER")
                .ruleName("公区电费分摊")
                .energyType("electricity")
                .statGranularity("month")
                .periodDate(LocalDate.of(2026, 4, 1))
                .targetSpaceId(201L)
                .allocatedUsageValue(new BigDecimal("30"))
                .allocatedCostValue(new BigDecimal("15"))
                .allocatedCarbonValue(new BigDecimal("6"))
                .qualityStatus(0)
                .build();
    }

    private EnergyBillDO buildDraftBill() {
        EnergyBillDO bill = EnergyBillDO.builder()
                .id(900L)
                .siteId(10L)
                .billNo("ENERGY-10-electricity-202604")
                .billName("总部园区-electricity-2026-04能源账单")
                .energyType("electricity")
                .billMonth(LocalDate.of(2026, 4, 1))
                .billStatus(NexiotEnergyBillService.BILL_STATUS_DRAFT)
                .baseUsageValue(new BigDecimal("100.00000000"))
                .baseCostValue(new BigDecimal("60.00000000"))
                .baseCarbonValue(new BigDecimal("12.00000000"))
                .allocationUsageValue(BigDecimal.ZERO)
                .allocationCostValue(BigDecimal.ZERO)
                .allocationCarbonValue(BigDecimal.ZERO)
                .adjustmentCostValue(BigDecimal.ZERO)
                .demandCostValue(BigDecimal.ZERO)
                .capacityCostValue(BigDecimal.ZERO)
                .powerFactorCostValue(BigDecimal.ZERO)
                .lossCostValue(BigDecimal.ZERO)
                .totalUsageValue(new BigDecimal("100.00000000"))
                .totalCostValue(new BigDecimal("60.00000000"))
                .totalCarbonValue(new BigDecimal("12.00000000"))
                .detailCount(1)
                .build();
        bill.setTenantId(100L);
        return bill;
    }

    private EnergyBillChargeSaveReqVO buildChargeReq(String lineType, String quantityValue) {
        EnergyBillChargeSaveReqVO reqVO = new EnergyBillChargeSaveReqVO();
        reqVO.setBillId(900L);
        reqVO.setLineType(lineType);
        if (quantityValue != null) {
            reqVO.setQuantityValue(new BigDecimal(quantityValue));
        }
        return reqVO;
    }

    private EnergyBillDetailDO buildBillDetail(String lineType, String usageValue,
                                               String costValue, String carbonValue) {
        return EnergyBillDetailDO.builder()
                .billId(900L)
                .siteId(10L)
                .energyType("electricity")
                .billMonth(LocalDate.of(2026, 4, 1))
                .spaceId(0L)
                .lineType(lineType)
                .sourceType(NexiotEnergyBillService.SOURCE_TYPE_MANUAL)
                .usageValue(new BigDecimal(usageValue))
                .costValue(new BigDecimal(costValue))
                .carbonValue(new BigDecimal(carbonValue))
                .qualityStatus(0)
                .build();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ArgumentCaptor<Collection<EnergyBillDetailDO>> captorForDetailCollection() {
        return (ArgumentCaptor) ArgumentCaptor.forClass(Collection.class);
    }
}
