package cn.iocoder.yudao.module.nexiot.energy.service.bill;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_BILL_CONFIRMED_NOT_REGENERATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_BILL_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_BILL_SOURCE_DATA_EMPTY;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_BILL_STATUS_INVALID;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillChargeSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillConfirmReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillDetailPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillGenerateReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.bill.vo.EnergyBillPageReqVO;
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
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyBillService {

    public static final String BILL_STATUS_DRAFT = "draft";
    public static final String BILL_STATUS_CONFIRMED = "confirmed";
    public static final String LINE_TYPE_BASE = "base";
    public static final String LINE_TYPE_ALLOCATION = "allocation";
    public static final String LINE_TYPE_ADJUSTMENT = "adjustment";
    public static final String LINE_TYPE_DEMAND = "demand";
    public static final String LINE_TYPE_CAPACITY = "capacity";
    public static final String LINE_TYPE_POWER_FACTOR = "power_factor";
    public static final String LINE_TYPE_LINE_LOSS = "line_loss";
    public static final String SOURCE_TYPE_SPACE_MONTH = "space_month";
    public static final String SOURCE_TYPE_ALLOCATION_RESULT = "allocation_result";
    public static final String SOURCE_TYPE_MANUAL = "manual";
    public static final String SOURCE_TYPE_METER_BALANCE = "meter_balance";
    public static final String SOURCE_TYPE_TARIFF_POLICY = "tariff_policy";

    private static final String GRANULARITY_MONTH = "month";
    private static final String INVOICE_STATUS_NONE = "none";
    private static final String SETTLEMENT_STATUS_PARTIAL = "partial";
    private static final String SETTLEMENT_STATUS_PENDING = "pending";
    private static final String SETTLEMENT_STATUS_SETTLED = "settled";
    private static final int VALUE_SCALE = 8;
    private static final DateTimeFormatter BILL_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");
    private static final DateTimeFormatter BILL_NAME_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final List<String> EDITABLE_LINE_TYPES = List.of(
            LINE_TYPE_ADJUSTMENT, LINE_TYPE_DEMAND, LINE_TYPE_CAPACITY, LINE_TYPE_POWER_FACTOR, LINE_TYPE_LINE_LOSS);
    private static final List<String> SOURCE_LINE_TYPES = List.of(LINE_TYPE_BASE, LINE_TYPE_ALLOCATION);

    @Resource
    private EnergyBillMapper billMapper;
    @Resource
    private EnergyBillDetailMapper billDetailMapper;
    @Resource
    private EnergySpaceMonthMapper spaceMonthMapper;
    @Resource
    private EnergyAllocationResultMapper allocationResultMapper;
    @Resource
    private EnergyBillSettlementMapper billSettlementMapper;
    @Resource
    private NexiotEnergySiteService siteService;
    @Resource
    private NexiotEnergyTariffPolicyService tariffPolicyService;
    @Resource
    private NexiotEnergyMeterService meterService;

    @Transactional(rollbackFor = Exception.class)
    public EnergyBillDO generateBill(EnergyBillGenerateReqVO reqVO) {
        EnergySiteDO site = siteService.validateSiteExists(reqVO.getSiteId());
        LocalDate billMonth = normalizeBillMonth(reqVO.getBillMonth());
        EnergyBillDO existingBill = billMapper.selectBySiteIdAndEnergyTypeAndBillMonth(
                reqVO.getSiteId(), reqVO.getEnergyType(), billMonth);
        if (existingBill != null && BILL_STATUS_CONFIRMED.equals(existingBill.getBillStatus())) {
            throw exception(ENERGY_BILL_CONFIRMED_NOT_REGENERATE);
        }

        List<EnergyBillDetailDO> details = new ArrayList<>();
        if (existingBill != null) {
            List<EnergyBillDetailDO> existingDetails = billDetailMapper.selectListByBillId(existingBill.getId());
            (existingDetails != null ? existingDetails : List.<EnergyBillDetailDO>of()).stream()
                    .filter(detail -> !SOURCE_LINE_TYPES.contains(detail.getLineType()))
                    .map(this::copyEditableDetail)
                    .forEach(details::add);
        }
        Summary baseSummary = appendBaseDetails(reqVO.getSiteId(), reqVO.getEnergyType(), billMonth, details);
        Summary allocationSummary = appendAllocationDetails(reqVO.getSiteId(), reqVO.getEnergyType(), billMonth, details);
        if (details.isEmpty()) {
            throw exception(ENERGY_BILL_SOURCE_DATA_EMPTY);
        }

        EnergyBillDO bill = existingBill != null ? existingBill : new EnergyBillDO();
        fillGeneratedBill(bill, site, reqVO, billMonth, baseSummary, allocationSummary, details.size());
        if (existingBill == null) {
            billMapper.insert(bill);
        } else {
            billDetailMapper.deleteByBillId(bill.getId());
            billMapper.updateById(bill);
        }

        Long tenantId = bill.getTenantId();
        details.forEach(detail -> {
            detail.setBillId(bill.getId());
            detail.setTenantId(tenantId);
            detail.setDeleted(false);
        });
        billDetailMapper.insertBatch(details);
        return recalculateBill(bill, details);
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirmBill(EnergyBillConfirmReqVO reqVO) {
        EnergyBillDO bill = validateBillExists(reqVO.getId());
        if (!BILL_STATUS_DRAFT.equals(bill.getBillStatus())) {
            throw exception(ENERGY_BILL_STATUS_INVALID);
        }
        bill.setBillStatus(BILL_STATUS_CONFIRMED);
        bill.setConfirmedTime(LocalDateTime.now());
        bill.setConfirmedUserId(SecurityFrameworkUtils.getLoginUserId());
        bill.setConfirmedUserName(StrUtil.blankToDefault(SecurityFrameworkUtils.getLoginUserNickname(), "系统"));
        if (StrUtil.isNotBlank(reqVO.getRemark())) {
            bill.setRemark(reqVO.getRemark());
        }
        billMapper.updateById(bill);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteBill(Long id) {
        EnergyBillDO bill = validateBillExists(id);
        if (!BILL_STATUS_DRAFT.equals(bill.getBillStatus())) {
            throw exception(ENERGY_BILL_STATUS_INVALID);
        }
        billDetailMapper.deleteByBillId(id);
        billMapper.deleteById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public EnergyBillDetailDO saveBillCharge(EnergyBillChargeSaveReqVO reqVO) {
        EnergyBillDO bill = validateDraftBill(reqVO.getBillId());
        validateEditableLineType(reqVO.getLineType());
        EnergyBillDetailDO detail;
        if (reqVO.getId() != null) {
            detail = billDetailMapper.selectById(reqVO.getId());
            if (detail == null || !Objects.equals(detail.getBillId(), bill.getId())
                    || SOURCE_LINE_TYPES.contains(detail.getLineType())) {
                throw exception(ENERGY_BILL_STATUS_INVALID);
            }
        } else {
            detail = new EnergyBillDetailDO();
            detail.setBillId(bill.getId());
            detail.setTenantId(bill.getTenantId());
            detail.setDeleted(false);
        }
        fillChargeDetail(detail, bill, reqVO);
        if (reqVO.getId() == null) {
            billDetailMapper.insert(detail);
        } else {
            billDetailMapper.updateById(detail);
        }
        recalculateBill(bill.getId());
        return detail;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteBillDetail(Long id) {
        EnergyBillDetailDO detail = billDetailMapper.selectById(id);
        if (detail == null) {
            throw exception(ENERGY_BILL_NOT_EXISTS);
        }
        validateDraftBill(detail.getBillId());
        if (SOURCE_LINE_TYPES.contains(detail.getLineType())) {
            throw exception(ENERGY_BILL_STATUS_INVALID);
        }
        billDetailMapper.deleteById(id);
        recalculateBill(detail.getBillId());
    }

    public EnergyBillSettlementRespVO getSettlementByBillId(Long billId) {
        validateBillExists(billId);
        return toSettlementRespVO(billSettlementMapper.selectByBillId(billId));
    }

    @Transactional(rollbackFor = Exception.class)
    public EnergyBillSettlementRespVO saveSettlement(EnergyBillSettlementSaveReqVO reqVO) {
        EnergyBillDO bill = validateBillExists(reqVO.getBillId());
        EnergyBillSettlementDO settlement = reqVO.getId() != null
                ? billSettlementMapper.selectById(reqVO.getId())
                : billSettlementMapper.selectByBillId(reqVO.getBillId());
        if (settlement == null) {
            settlement = new EnergyBillSettlementDO();
            settlement.setBillId(bill.getId());
            settlement.setSiteId(bill.getSiteId());
            settlement.setSettlementNo(buildSettlementNo(bill));
            settlement.setTenantId(bill.getTenantId());
            settlement.setDeleted(false);
        } else if (!Objects.equals(settlement.getBillId(), bill.getId())) {
            throw exception(ENERGY_BILL_STATUS_INVALID);
        }

        BigDecimal receivableAmount = hasValue(reqVO.getReceivableAmount())
                ? normalizeValue(reqVO.getReceivableAmount()) : normalizeValue(bill.getTotalCostValue());
        BigDecimal paidAmount = normalizeValue(reqVO.getPaidAmount());
        BigDecimal outstandingAmount = receivableAmount.subtract(paidAmount).setScale(VALUE_SCALE, RoundingMode.HALF_UP);
        settlement.setReceivableAmount(receivableAmount);
        settlement.setPaidAmount(paidAmount);
        settlement.setOutstandingAmount(outstandingAmount);
        settlement.setSettlementStatus(StrUtil.blankToDefault(reqVO.getSettlementStatus(),
                resolveSettlementStatus(receivableAmount, paidAmount, outstandingAmount)));
        settlement.setSettledTime(reqVO.getSettledTime() != null ? reqVO.getSettledTime()
                : (SETTLEMENT_STATUS_SETTLED.equals(settlement.getSettlementStatus()) ? LocalDateTime.now() : null));
        settlement.setInvoiceStatus(StrUtil.blankToDefault(reqVO.getInvoiceStatus(), INVOICE_STATUS_NONE));
        settlement.setInvoiceNo(reqVO.getInvoiceNo());
        settlement.setInvoiceTitle(reqVO.getInvoiceTitle());
        settlement.setInvoiceTime(reqVO.getInvoiceTime());
        settlement.setRemark(reqVO.getRemark());
        if (settlement.getId() == null) {
            billSettlementMapper.insert(settlement);
        } else {
            billSettlementMapper.updateById(settlement);
        }
        return toSettlementRespVO(settlement);
    }

    public EnergyBillDO getBill(Long id) {
        return validateBillExists(id);
    }

    public PageResult<EnergyBillDO> getBillPage(EnergyBillPageReqVO pageReqVO) {
        return billMapper.selectPage(pageReqVO);
    }

    public PageResult<EnergyBillDetailDO> getBillDetailPage(EnergyBillDetailPageReqVO pageReqVO) {
        validateBillExists(pageReqVO.getBillId());
        return billDetailMapper.selectPage(pageReqVO);
    }

    public EnergyBillReconciliationRespVO getBillReconciliation(EnergyBillReconciliationReqVO reqVO) {
        LocalDate billMonth = normalizeBillMonth(reqVO.getBillMonth());
        EnergyBillDO bill = reqVO.getBillId() != null
                ? validateBillExists(reqVO.getBillId())
                : billMapper.selectBySiteIdAndEnergyTypeAndBillMonth(reqVO.getSiteId(), reqVO.getEnergyType(), billMonth);
        if (bill != null && (!Objects.equals(bill.getSiteId(), reqVO.getSiteId())
                || !Objects.equals(bill.getEnergyType(), reqVO.getEnergyType())
                || !Objects.equals(bill.getBillMonth(), billMonth))) {
            throw exception(ENERGY_BILL_STATUS_INVALID);
        }

        List<EnergySpaceMonthDO> baseRows = spaceMonthMapper.selectListBySiteIdAndEnergyTypeAndStatMonth(
                reqVO.getSiteId(), reqVO.getEnergyType(), billMonth);
        List<EnergyAllocationResultDO> allocationRows =
                allocationResultMapper.selectListBySiteIdAndEnergyTypeAndStatGranularityAndPeriodDate(
                        reqVO.getSiteId(), reqVO.getEnergyType(), GRANULARITY_MONTH, billMonth);

        Summary sourceSummary = summarizeSpaceMonthRows(baseRows).add(summarizeAllocationRows(allocationRows));
        long sourceLineCount = (long) baseRows.size() + allocationRows.size();
        long warningLineCount = countWarnSpaceMonthRows(baseRows) + countWarnAllocationRows(allocationRows);
        List<EnergyBillDetailDO> existingDetails = selectExistingDetails(bill);
        Summary adjustmentSummary = summarizeExistingEditableDetails(existingDetails);
        long adjustmentLineCount = countExistingEditableDetails(existingDetails);
        Summary expectedSummary = sourceSummary.add(adjustmentSummary);

        EnergyBillReconciliationRespVO respVO = new EnergyBillReconciliationRespVO();
        respVO.setBillId(bill != null ? bill.getId() : null);
        respVO.setBillStatus(bill != null ? bill.getBillStatus() : null);
        respVO.setSiteId(reqVO.getSiteId());
        respVO.setEnergyType(reqVO.getEnergyType());
        respVO.setBillMonth(billMonth);
        respVO.setSourceLineCount(sourceLineCount);
        respVO.setAdjustmentLineCount(adjustmentLineCount);
        respVO.setWarningLineCount(warningLineCount);
        respVO.setSourceUsageValue(sourceSummary.usageValue());
        respVO.setSourceCostValue(sourceSummary.costValue());
        respVO.setSourceCarbonValue(sourceSummary.carbonValue());
        respVO.setAdjustmentUsageValue(adjustmentSummary.usageValue());
        respVO.setAdjustmentCostValue(adjustmentSummary.costValue());
        respVO.setAdjustmentCarbonValue(adjustmentSummary.carbonValue());
        respVO.setExpectedUsageValue(expectedSummary.usageValue());
        respVO.setExpectedCostValue(expectedSummary.costValue());
        respVO.setExpectedCarbonValue(expectedSummary.carbonValue());
        if (bill != null) {
            respVO.setBillUsageValue(scale(bill.getTotalUsageValue()));
            respVO.setBillCostValue(scale(bill.getTotalCostValue()));
            respVO.setBillCarbonValue(scale(bill.getTotalCarbonValue()));
            respVO.setUsageDiffValue(diff(respVO.getBillUsageValue(), expectedSummary.usageValue()));
            respVO.setCostDiffValue(diff(respVO.getBillCostValue(), expectedSummary.costValue()));
            respVO.setCarbonDiffValue(diff(respVO.getBillCarbonValue(), expectedSummary.carbonValue()));
        }

        List<EnergyBillReconciliationRespVO.Issue> issues = buildReconciliationIssues(
                bill, sourceLineCount, warningLineCount, adjustmentLineCount,
                respVO.getUsageDiffValue(), respVO.getCostDiffValue(), respVO.getCarbonDiffValue());
        respVO.setIssues(issues);
        respVO.setIssueCount((long) issues.size());
        respVO.setCanGenerate(sourceLineCount > 0
                && (bill == null || !BILL_STATUS_CONFIRMED.equals(bill.getBillStatus())));
        respVO.setNeedReview(issues.stream().anyMatch(issue -> !"info".equals(issue.getLevel())));
        return respVO;
    }

    public EnergyBillDO validateBillExists(Long id) {
        EnergyBillDO bill = billMapper.selectById(id);
        if (bill == null) {
            throw exception(ENERGY_BILL_NOT_EXISTS);
        }
        return bill;
    }

    private EnergyBillDO validateDraftBill(Long id) {
        EnergyBillDO bill = validateBillExists(id);
        if (!BILL_STATUS_DRAFT.equals(bill.getBillStatus())) {
            throw exception(ENERGY_BILL_STATUS_INVALID);
        }
        return bill;
    }

    private void fillGeneratedBill(EnergyBillDO bill, EnergySiteDO site, EnergyBillGenerateReqVO reqVO,
                                   LocalDate billMonth, Summary baseSummary, Summary allocationSummary,
                                   int detailCount) {
        bill.setSiteId(reqVO.getSiteId());
        bill.setBillNo(buildBillNo(reqVO.getSiteId(), reqVO.getEnergyType(), billMonth));
        bill.setBillName(StrUtil.blankToDefault(reqVO.getBillName(), buildDefaultBillName(site, reqVO, billMonth)));
        bill.setEnergyType(reqVO.getEnergyType());
        bill.setBillMonth(billMonth);
        bill.setBillStatus(BILL_STATUS_DRAFT);
        bill.setBaseUsageValue(baseSummary.usageValue());
        bill.setBaseCostValue(baseSummary.costValue());
        bill.setBaseCarbonValue(baseSummary.carbonValue());
        bill.setAllocationUsageValue(allocationSummary.usageValue());
        bill.setAllocationCostValue(allocationSummary.costValue());
        bill.setAllocationCarbonValue(allocationSummary.carbonValue());
        bill.setAdjustmentCostValue(BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setDemandCostValue(BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setCapacityCostValue(BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setPowerFactorCostValue(BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setLossCostValue(BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setTotalUsageValue(baseSummary.usageValue().add(allocationSummary.usageValue()).setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setTotalCostValue(baseSummary.costValue().add(allocationSummary.costValue()).setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setTotalCarbonValue(baseSummary.carbonValue().add(allocationSummary.carbonValue()).setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        bill.setDetailCount(detailCount);
        bill.setConfirmedTime(null);
        bill.setConfirmedUserId(null);
        bill.setConfirmedUserName(null);
        bill.setRemark(reqVO.getRemark());
        if (bill.getTenantId() == null) {
            bill.setTenantId(site.getTenantId());
        }
        bill.setDeleted(false);
    }

    private Summary appendBaseDetails(Long siteId, String energyType, LocalDate billMonth,
                                      List<EnergyBillDetailDO> details) {
        Summary summary = Summary.ZERO;
        List<EnergySpaceMonthDO> rows = spaceMonthMapper.selectListBySiteIdAndEnergyTypeAndStatMonth(
                siteId, energyType, billMonth);
        for (EnergySpaceMonthDO row : rows) {
            EnergyBillDetailDO detail = EnergyBillDetailDO.builder()
                    .siteId(siteId)
                    .energyType(energyType)
                    .billMonth(billMonth)
                    .spaceId(row.getSpaceId())
                    .lineType(LINE_TYPE_BASE)
                    .sourceType(SOURCE_TYPE_SPACE_MONTH)
                    .sourceId(row.getId())
                    .usageValue(normalizeValue(row.getUsageValue()))
                    .costValue(normalizeValue(row.getCostValue()))
                    .carbonValue(normalizeValue(row.getCarbonValue()))
                    .qualityStatus(defaultQualityStatus(row.getQualityStatus()))
                    .remark("空间月聚合")
                    .build();
            details.add(detail);
            summary = summary.add(detail);
        }
        return summary;
    }

    private Summary appendAllocationDetails(Long siteId, String energyType, LocalDate billMonth,
                                            List<EnergyBillDetailDO> details) {
        Summary summary = Summary.ZERO;
        List<EnergyAllocationResultDO> rows =
                allocationResultMapper.selectListBySiteIdAndEnergyTypeAndStatGranularityAndPeriodDate(
                        siteId, energyType, GRANULARITY_MONTH, billMonth);
        for (EnergyAllocationResultDO row : rows) {
            EnergyBillDetailDO detail = EnergyBillDetailDO.builder()
                    .siteId(siteId)
                    .energyType(energyType)
                    .billMonth(billMonth)
                    .spaceId(row.getTargetSpaceId())
                    .lineType(LINE_TYPE_ALLOCATION)
                    .sourceType(SOURCE_TYPE_ALLOCATION_RESULT)
                    .sourceId(row.getId())
                    .usageValue(normalizeValue(row.getAllocatedUsageValue()))
                    .costValue(normalizeValue(row.getAllocatedCostValue()))
                    .carbonValue(normalizeValue(row.getAllocatedCarbonValue()))
                    .qualityStatus(defaultQualityStatus(row.getQualityStatus()))
                    .remark(StrUtil.format("分摊结果：{}", StrUtil.blankToDefault(row.getRuleName(), row.getRuleCode())))
                    .build();
            details.add(detail);
            summary = summary.add(detail);
        }
        return summary;
    }

    private EnergyBillDO recalculateBill(Long billId) {
        EnergyBillDO bill = validateBillExists(billId);
        List<EnergyBillDetailDO> details = billDetailMapper.selectListByBillId(billId);
        if (details == null) {
            details = List.of();
        }
        return recalculateBill(bill, details);
    }

    private EnergyBillDO recalculateBill(EnergyBillDO bill, List<EnergyBillDetailDO> details) {
        Map<String, Summary> summaryMap = buildSummaryMap(details);
        Summary baseSummary = summaryMap.getOrDefault(LINE_TYPE_BASE, Summary.ZERO);
        Summary allocationSummary = summaryMap.getOrDefault(LINE_TYPE_ALLOCATION, Summary.ZERO);
        Summary adjustmentSummary = summaryMap.getOrDefault(LINE_TYPE_ADJUSTMENT, Summary.ZERO);
        Summary demandSummary = summaryMap.getOrDefault(LINE_TYPE_DEMAND, Summary.ZERO);
        Summary capacitySummary = summaryMap.getOrDefault(LINE_TYPE_CAPACITY, Summary.ZERO);
        Summary powerFactorSummary = summaryMap.getOrDefault(LINE_TYPE_POWER_FACTOR, Summary.ZERO);
        Summary lossSummary = summaryMap.getOrDefault(LINE_TYPE_LINE_LOSS, Summary.ZERO);

        bill.setBaseUsageValue(baseSummary.usageValue());
        bill.setBaseCostValue(baseSummary.costValue());
        bill.setBaseCarbonValue(baseSummary.carbonValue());
        bill.setAllocationUsageValue(allocationSummary.usageValue());
        bill.setAllocationCostValue(allocationSummary.costValue());
        bill.setAllocationCarbonValue(allocationSummary.carbonValue());
        bill.setAdjustmentCostValue(adjustmentSummary.costValue());
        bill.setDemandCostValue(demandSummary.costValue());
        bill.setCapacityCostValue(capacitySummary.costValue());
        bill.setPowerFactorCostValue(powerFactorSummary.costValue());
        bill.setLossCostValue(lossSummary.costValue());
        bill.setTotalUsageValue(scale(baseSummary.usageValue()
                .add(allocationSummary.usageValue())
                .add(adjustmentSummary.usageValue())
                .add(lossSummary.usageValue())));
        bill.setTotalCostValue(scale(baseSummary.costValue()
                .add(allocationSummary.costValue())
                .add(adjustmentSummary.costValue())
                .add(demandSummary.costValue())
                .add(capacitySummary.costValue())
                .add(powerFactorSummary.costValue())
                .add(lossSummary.costValue())));
        bill.setTotalCarbonValue(scale(baseSummary.carbonValue()
                .add(allocationSummary.carbonValue())
                .add(adjustmentSummary.carbonValue())
                .add(lossSummary.carbonValue())));
        bill.setDetailCount(details.size());
        billMapper.updateById(bill);
        return bill;
    }

    private Map<String, Summary> buildSummaryMap(List<EnergyBillDetailDO> details) {
        Map<String, Summary> result = new java.util.LinkedHashMap<>();
        for (EnergyBillDetailDO detail : details) {
            result.merge(detail.getLineType(), Summary.ZERO.add(detail), Summary::add);
        }
        return result;
    }

    private Summary summarizeSpaceMonthRows(List<EnergySpaceMonthDO> rows) {
        Summary summary = Summary.ZERO;
        for (EnergySpaceMonthDO row : rows) {
            summary = summary.add(row.getUsageValue(), row.getCostValue(), row.getCarbonValue());
        }
        return summary;
    }

    private Summary summarizeAllocationRows(List<EnergyAllocationResultDO> rows) {
        Summary summary = Summary.ZERO;
        for (EnergyAllocationResultDO row : rows) {
            summary = summary.add(row.getAllocatedUsageValue(), row.getAllocatedCostValue(),
                    row.getAllocatedCarbonValue());
        }
        return summary;
    }

    private List<EnergyBillDetailDO> selectExistingDetails(EnergyBillDO bill) {
        return bill == null ? List.of() : billDetailMapper.selectListByBillId(bill.getId());
    }

    private Summary summarizeExistingEditableDetails(List<EnergyBillDetailDO> details) {
        Summary summary = Summary.ZERO;
        for (EnergyBillDetailDO detail : details != null ? details : List.<EnergyBillDetailDO>of()) {
            if (!SOURCE_LINE_TYPES.contains(detail.getLineType())) {
                summary = summary.add(detail);
            }
        }
        return summary;
    }

    private long countExistingEditableDetails(List<EnergyBillDetailDO> details) {
        return (details != null ? details : List.<EnergyBillDetailDO>of()).stream()
                .filter(detail -> !SOURCE_LINE_TYPES.contains(detail.getLineType()))
                .count();
    }

    private long countWarnSpaceMonthRows(List<EnergySpaceMonthDO> rows) {
        return rows.stream().filter(row -> isWarnQuality(row.getQualityStatus())).count();
    }

    private long countWarnAllocationRows(List<EnergyAllocationResultDO> rows) {
        return rows.stream().filter(row -> isWarnQuality(row.getQualityStatus())).count();
    }

    private List<EnergyBillReconciliationRespVO.Issue> buildReconciliationIssues(
            EnergyBillDO bill, long sourceLineCount, long warningLineCount, long adjustmentLineCount,
            BigDecimal usageDiffValue, BigDecimal costDiffValue, BigDecimal carbonDiffValue) {
        List<EnergyBillReconciliationRespVO.Issue> issues = new ArrayList<>();
        if (sourceLineCount == 0) {
            issues.add(buildIssue("error", "SOURCE_EMPTY", "本月没有空间月聚合或分摊结果，不能生成账单",
                    sourceLineCount, null));
        }
        if (warningLineCount > 0) {
            issues.add(buildIssue("warn", "SOURCE_WARN", "本月存在质量告警数据，建议先处理缺数或异常跳变再确认账单",
                    warningLineCount, null));
        }
        if (hasDiff(usageDiffValue) || hasDiff(costDiffValue) || hasDiff(carbonDiffValue)) {
            issues.add(buildIssue("warn", "BILL_DIFF", "当前账单合计与最新来源数据不一致，建议重新生成或复核调整项",
                    null, costDiffValue));
        }
        if (adjustmentLineCount > 0) {
            issues.add(buildIssue("info", "MANUAL_CHARGE_KEPT", "重新生成时将保留已录入的人工费用项",
                    adjustmentLineCount, null));
        }
        if (bill != null && BILL_STATUS_CONFIRMED.equals(bill.getBillStatus())) {
            issues.add(buildIssue("info", "BILL_CONFIRMED", "账单已确认，不允许直接重新生成",
                    null, null));
        }
        return issues;
    }

    private EnergyBillReconciliationRespVO.Issue buildIssue(String level, String code, String message,
                                                            Long count, BigDecimal amount) {
        EnergyBillReconciliationRespVO.Issue issue = new EnergyBillReconciliationRespVO.Issue();
        issue.setLevel(level);
        issue.setCode(code);
        issue.setMessage(message);
        issue.setCount(count);
        issue.setAmount(amount);
        return issue;
    }

    private void fillChargeDetail(EnergyBillDetailDO detail, EnergyBillDO bill, EnergyBillChargeSaveReqVO reqVO) {
        ChargeValue chargeValue = calculateChargeValue(bill, reqVO);
        detail.setSiteId(bill.getSiteId());
        detail.setEnergyType(bill.getEnergyType());
        detail.setBillMonth(bill.getBillMonth());
        detail.setSpaceId(reqVO.getSpaceId() != null ? reqVO.getSpaceId() : 0L);
        detail.setLineType(reqVO.getLineType());
        detail.setSourceType(chargeValue.sourceType());
        detail.setSourceId(chargeValue.sourceId());
        detail.setUsageValue(chargeValue.usageValue());
        detail.setCostValue(chargeValue.costValue());
        detail.setCarbonValue(normalizeValue(reqVO.getCarbonValue()));
        detail.setQualityStatus(0);
        detail.setRemark(StrUtil.blankToDefault(reqVO.getRemark(), chargeValue.remark()));
    }

    private ChargeValue calculateChargeValue(EnergyBillDO bill, EnergyBillChargeSaveReqVO reqVO) {
        BigDecimal quantityValue = normalizeValue(reqVO.getQuantityValue());
        BigDecimal priceValue = reqVO.getPriceValue();
        BigDecimal costValue = reqVO.getCostValue();
        EnergyTariffPolicyDO policy = null;
        Long sourceId = null;
        String sourceType = SOURCE_TYPE_MANUAL;
        String remark = "人工调整";

        if (LINE_TYPE_DEMAND.equals(reqVO.getLineType()) || LINE_TYPE_CAPACITY.equals(reqVO.getLineType())
                || LINE_TYPE_POWER_FACTOR.equals(reqVO.getLineType()) || LINE_TYPE_LINE_LOSS.equals(reqVO.getLineType())) {
            policy = tariffPolicyService.getActivePolicy(bill.getSiteId(), bill.getEnergyType(),
                    bill.getBillMonth().atStartOfDay());
            if (policy != null) {
                sourceType = SOURCE_TYPE_TARIFF_POLICY;
                sourceId = policy.getId();
            }
        }
        if (LINE_TYPE_DEMAND.equals(reqVO.getLineType())) {
            priceValue = hasValue(priceValue) ? priceValue : policy != null ? policy.getDemandPrice() : null;
            costValue = hasValue(costValue) ? costValue : quantityValue.multiply(defaultZero(priceValue));
            remark = "需量电费";
        } else if (LINE_TYPE_CAPACITY.equals(reqVO.getLineType())) {
            priceValue = hasValue(priceValue) ? priceValue : policy != null ? policy.getCapacityPrice() : null;
            costValue = hasValue(costValue) ? costValue : quantityValue.multiply(defaultZero(priceValue));
            remark = "容量电费";
        } else if (LINE_TYPE_POWER_FACTOR.equals(reqVO.getLineType())) {
            BigDecimal rate = defaultZero(reqVO.getRateValue());
            quantityValue = rate.setScale(VALUE_SCALE, RoundingMode.HALF_UP);
            costValue = hasValue(costValue) ? costValue
                    : defaultZero(bill.getTotalCostValue())
                    .multiply(rate)
                    .divide(BigDecimal.valueOf(100), VALUE_SCALE, RoundingMode.HALF_UP);
            remark = "力调电费";
        } else if (LINE_TYPE_LINE_LOSS.equals(reqVO.getLineType())) {
            if (!hasValue(reqVO.getQuantityValue()) && reqVO.getParentMeterId() != null) {
                quantityValue = resolveLineLossUsage(bill, reqVO.getParentMeterId());
                sourceType = SOURCE_TYPE_METER_BALANCE;
                sourceId = reqVO.getParentMeterId();
            }
            priceValue = hasValue(priceValue) ? priceValue
                    : tariffPolicyService.resolvePrice(bill.getSiteId(), bill.getEnergyType(),
                    bill.getBillMonth().atStartOfDay());
            costValue = hasValue(costValue) ? costValue : tariffPolicyService.calculateUsageCost(
                    bill.getSiteId(), bill.getEnergyType(), bill.getBillMonth().atStartOfDay(), quantityValue, priceValue);
            remark = "线损归因";
        }
        return new ChargeValue(quantityValue, normalizeValue(costValue), sourceType, sourceId, remark);
    }

    private BigDecimal resolveLineLossUsage(EnergyBillDO bill, Long parentMeterId) {
        EnergyMeterBalanceReqVO balanceReqVO = new EnergyMeterBalanceReqVO();
        balanceReqVO.setSiteId(bill.getSiteId());
        balanceReqVO.setParentMeterId(parentMeterId);
        balanceReqVO.setEnergyType(bill.getEnergyType());
        balanceReqVO.setStatGranularity(GRANULARITY_MONTH);
        balanceReqVO.setStartDate(bill.getBillMonth());
        balanceReqVO.setEndDate(bill.getBillMonth());
        EnergyMeterBalanceRespVO balance = meterService.getMeterBalance(balanceReqVO);
        return normalizeValue(balance.getLossValue());
    }

    private void validateEditableLineType(String lineType) {
        if (!EDITABLE_LINE_TYPES.contains(lineType)) {
            throw exception(ENERGY_BILL_STATUS_INVALID);
        }
    }

    private EnergyBillDetailDO copyEditableDetail(EnergyBillDetailDO source) {
        EnergyBillDetailDO target = EnergyBillDetailDO.builder()
                .billId(source.getBillId())
                .siteId(source.getSiteId())
                .energyType(source.getEnergyType())
                .billMonth(source.getBillMonth())
                .spaceId(source.getSpaceId())
                .lineType(source.getLineType())
                .sourceType(source.getSourceType())
                .sourceId(source.getSourceId())
                .usageValue(source.getUsageValue())
                .costValue(source.getCostValue())
                .carbonValue(source.getCarbonValue())
                .qualityStatus(source.getQualityStatus())
                .remark(source.getRemark())
                .build();
        target.setTenantId(source.getTenantId());
        target.setDeleted(false);
        return target;
    }

    private EnergyBillSettlementRespVO toSettlementRespVO(EnergyBillSettlementDO settlement) {
        if (settlement == null) {
            return null;
        }
        EnergyBillSettlementRespVO vo = new EnergyBillSettlementRespVO();
        vo.setId(settlement.getId());
        vo.setBillId(settlement.getBillId());
        vo.setSiteId(settlement.getSiteId());
        vo.setSettlementNo(settlement.getSettlementNo());
        vo.setSettlementStatus(settlement.getSettlementStatus());
        vo.setReceivableAmount(settlement.getReceivableAmount());
        vo.setPaidAmount(settlement.getPaidAmount());
        vo.setOutstandingAmount(settlement.getOutstandingAmount());
        vo.setSettledTime(settlement.getSettledTime());
        vo.setInvoiceStatus(settlement.getInvoiceStatus());
        vo.setInvoiceNo(settlement.getInvoiceNo());
        vo.setInvoiceTitle(settlement.getInvoiceTitle());
        vo.setInvoiceTime(settlement.getInvoiceTime());
        vo.setRemark(settlement.getRemark());
        vo.setCreateTime(settlement.getCreateTime());
        return vo;
    }

    private String buildSettlementNo(EnergyBillDO bill) {
        return StrUtil.format("SETTLE-{}", StrUtil.blankToDefault(bill.getBillNo(), String.valueOf(bill.getId())));
    }

    private String resolveSettlementStatus(BigDecimal receivableAmount, BigDecimal paidAmount,
                                           BigDecimal outstandingAmount) {
        if (receivableAmount.compareTo(BigDecimal.ZERO) <= 0 || outstandingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return SETTLEMENT_STATUS_SETTLED;
        }
        return paidAmount.compareTo(BigDecimal.ZERO) > 0 ? SETTLEMENT_STATUS_PARTIAL : SETTLEMENT_STATUS_PENDING;
    }

    private LocalDate normalizeBillMonth(LocalDate billMonth) {
        return billMonth.withDayOfMonth(1);
    }

    private String buildBillNo(Long siteId, String energyType, LocalDate billMonth) {
        return StrUtil.format("ENERGY-{}-{}-{}", siteId, energyType, billMonth.format(BILL_MONTH_FORMATTER));
    }

    private String buildDefaultBillName(EnergySiteDO site, EnergyBillGenerateReqVO reqVO, LocalDate billMonth) {
        String siteName = site != null ? StrUtil.blankToDefault(site.getName(), String.valueOf(reqVO.getSiteId()))
                : String.valueOf(reqVO.getSiteId());
        return StrUtil.format("{}-{}-{}能源账单", siteName, reqVO.getEnergyType(),
                billMonth.format(BILL_NAME_MONTH_FORMATTER));
    }

    private BigDecimal normalizeValue(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(VALUE_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private BigDecimal scale(BigDecimal value) {
        return value != null ? value.setScale(VALUE_SCALE, RoundingMode.HALF_UP) : null;
    }

    private BigDecimal diff(BigDecimal left, BigDecimal right) {
        return normalizeValue(left).subtract(normalizeValue(right)).setScale(VALUE_SCALE, RoundingMode.HALF_UP);
    }

    private boolean hasDiff(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) != 0;
    }

    private boolean isWarnQuality(Integer qualityStatus) {
        return qualityStatus != null && qualityStatus != 0;
    }

    private boolean hasValue(BigDecimal value) {
        return value != null;
    }

    private Integer defaultQualityStatus(Integer qualityStatus) {
        return qualityStatus != null ? qualityStatus : 0;
    }

    private record Summary(BigDecimal usageValue, BigDecimal costValue, BigDecimal carbonValue) {

        private static final Summary ZERO = new Summary(
                BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP));

        private Summary add(EnergyBillDetailDO detail) {
            return new Summary(
                    usageValue.add(detail.getUsageValue() != null ? detail.getUsageValue() : BigDecimal.ZERO)
                            .setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                    costValue.add(detail.getCostValue() != null ? detail.getCostValue() : BigDecimal.ZERO)
                            .setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                    carbonValue.add(detail.getCarbonValue() != null ? detail.getCarbonValue() : BigDecimal.ZERO)
                            .setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        }

        private Summary add(Summary other) {
            return new Summary(
                    usageValue.add(other.usageValue()).setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                    costValue.add(other.costValue()).setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                    carbonValue.add(other.carbonValue()).setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        }

        private Summary add(BigDecimal usageValue, BigDecimal costValue, BigDecimal carbonValue) {
            return new Summary(
                    this.usageValue.add(usageValue != null ? usageValue : BigDecimal.ZERO)
                            .setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                    this.costValue.add(costValue != null ? costValue : BigDecimal.ZERO)
                            .setScale(VALUE_SCALE, RoundingMode.HALF_UP),
                    this.carbonValue.add(carbonValue != null ? carbonValue : BigDecimal.ZERO)
                            .setScale(VALUE_SCALE, RoundingMode.HALF_UP));
        }
    }

    private record ChargeValue(BigDecimal usageValue, BigDecimal costValue,
                               String sourceType, Long sourceId, String remark) {
    }
}
