package cn.iocoder.yudao.module.nexiot.energy.service.allocation;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ALLOCATION_RULE_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ALLOCATION_RULE_METHOD_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ALLOCATION_RULE_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ALLOCATION_RULE_PERIOD_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ALLOCATION_RULE_SOURCE_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ALLOCATION_RULE_TARGET_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ALLOCATION_RULE_TARGET_REQUIRED;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationExecuteReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationPreviewRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationResultPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRulePageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationRuleSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.allocation.EnergyAllocationRuleConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterMonthDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceMonthDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationResultDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationRuleDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergySpaceDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergySpaceMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.allocation.EnergyAllocationResultMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.allocation.EnergyAllocationRuleMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import cn.iocoder.yudao.module.nexiot.energy.service.util.NexiotEnergyCodeUtils;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyAllocationService {

    public static final String SOURCE_TYPE_METER = "meter";
    public static final String SOURCE_TYPE_SPACE = "space";
    public static final String METHOD_FIXED_RATIO = "fixed_ratio";
    public static final String METHOD_USAGE_RATIO = "usage_ratio";
    public static final String METHOD_EQUAL = "equal";
    public static final String GRANULARITY_DAY = "day";
    public static final String GRANULARITY_MONTH = "month";

    private static final int QUALITY_STATUS_OK = 0;
    private static final int QUALITY_STATUS_WARN = 1;
    private static final int MAX_ALLOCATION_PERIODS = 366;
    private static final int VALUE_SCALE = 8;
    private static final int RATIO_SCALE = 6;
    private static final int CALC_RATIO_SCALE = 10;

    @Resource
    private EnergyAllocationRuleMapper allocationRuleMapper;
    @Resource
    private EnergyAllocationResultMapper allocationResultMapper;
    @Resource
    private EnergyMeterMapper meterMapper;
    @Resource
    private EnergyMeterDayMapper meterDayMapper;
    @Resource
    private EnergyMeterMonthMapper meterMonthMapper;
    @Resource
    private EnergySpaceMapper spaceMapper;
    @Resource
    private EnergySpaceDayMapper spaceDayMapper;
    @Resource
    private EnergySpaceMonthMapper spaceMonthMapper;
    @Resource
    private NexiotEnergySiteService siteService;

    public Long createAllocationRule(EnergyAllocationRuleSaveReqVO createReqVO) {
        createReqVO.setRuleCode(NexiotEnergyCodeUtils.ensureCode(createReqVO.getRuleCode(), "RULE",
                createReqVO.getSiteId(), createReqVO.getEnergyType(), createReqVO.getRuleName()));
        validateRuleConfig(createReqVO);
        EnergyAllocationRuleDO rule = EnergyAllocationRuleConvert.INSTANCE.convert(createReqVO);
        allocationRuleMapper.insert(rule);
        return rule.getId();
    }

    public void updateAllocationRule(EnergyAllocationRuleSaveReqVO updateReqVO) {
        EnergyAllocationRuleDO existing = validateAllocationRuleExists(updateReqVO.getId());
        updateReqVO.setRuleCode(StrUtil.blankToDefault(updateReqVO.getRuleCode(), existing.getRuleCode()));
        validateRuleConfig(updateReqVO);
        EnergyAllocationRuleDO updateObj = EnergyAllocationRuleConvert.INSTANCE.convert(updateReqVO);
        allocationRuleMapper.updateById(updateObj);
    }

    public void deleteAllocationRule(Long id) {
        validateAllocationRuleExists(id);
        allocationRuleMapper.deleteById(id);
    }

    public EnergyAllocationRuleDO getAllocationRule(Long id) {
        return validateAllocationRuleExists(id);
    }

    public PageResult<EnergyAllocationRuleDO> getAllocationRulePage(EnergyAllocationRulePageReqVO pageReqVO) {
        return allocationRuleMapper.selectPage(pageReqVO);
    }

    public PageResult<EnergyAllocationResultDO> getAllocationResultPage(EnergyAllocationResultPageReqVO pageReqVO) {
        return allocationResultMapper.selectPage(pageReqVO);
    }

    public EnergyAllocationPreviewRespVO previewAllocation(EnergyAllocationExecuteReqVO reqVO) {
        return evaluateAllocation(reqVO).getRespVO();
    }

    @Transactional(rollbackFor = Exception.class)
    public EnergyAllocationPreviewRespVO executeAllocation(EnergyAllocationExecuteReqVO reqVO) {
        AllocationEvaluation evaluation = evaluateAllocation(reqVO);
        EnergyAllocationRuleDO rule = evaluation.getRule();
        EnergyAllocationPreviewRespVO respVO = evaluation.getRespVO();
        allocationResultMapper.deleteByRuleIdAndPeriodRange(rule.getId(), respVO.getStartDate(), respVO.getEndDate());
        int resultCount = 0;
        for (EnergyAllocationPreviewRespVO.Row row : respVO.getRows()) {
            for (EnergyAllocationPreviewRespVO.Detail detail : row.getDetails()) {
                EnergyAllocationResultDO result = buildAllocationResult(rule, row, detail);
                if (allocationResultMapper.insert(result) > 0) {
                    resultCount++;
                }
            }
        }
        respVO.setExecuted(true);
        respVO.setResultCount(resultCount);
        return respVO;
    }

    public EnergyAllocationRuleDO validateAllocationRuleExists(Long id) {
        EnergyAllocationRuleDO rule = allocationRuleMapper.selectById(id);
        if (rule == null) {
            throw exception(ENERGY_ALLOCATION_RULE_NOT_EXISTS);
        }
        return rule;
    }

    private void validateRuleConfig(EnergyAllocationRuleSaveReqVO reqVO) {
        siteService.validateSiteExists(reqVO.getSiteId());
        validateRuleCodeUnique(reqVO.getId(), reqVO.getSiteId(), reqVO.getRuleCode());
        validateStatGranularity(reqVO.getStatGranularity());
        validateAllocationMethod(reqVO.getAllocationMethod());
        validateEffectiveRange(reqVO.getEffectiveStartDate(), reqVO.getEffectiveEndDate());
        SourceInfo sourceInfo = validateSource(reqVO.getSiteId(), reqVO.getEnergyType(),
                reqVO.getSourceType(), reqVO.getSourceId());
        parseAndValidateTargets(reqVO.getSiteId(), reqVO.getSourceType(), sourceInfo.getSourceId(),
                reqVO.getAllocationMethod(), reqVO.getTargetConfigJson());
    }

    private void validateRuleCodeUnique(Long id, Long siteId, String ruleCode) {
        EnergyAllocationRuleDO rule = allocationRuleMapper.selectBySiteIdAndRuleCode(siteId, ruleCode);
        if (rule == null) {
            return;
        }
        if (id == null || !rule.getId().equals(id)) {
            throw exception(ENERGY_ALLOCATION_RULE_CODE_DUPLICATE);
        }
    }

    private void validateStatGranularity(String statGranularity) {
        if (!GRANULARITY_DAY.equals(statGranularity) && !GRANULARITY_MONTH.equals(statGranularity)) {
            throw exception(ENERGY_ALLOCATION_RULE_PERIOD_INVALID);
        }
    }

    private void validateAllocationMethod(String allocationMethod) {
        if (!METHOD_FIXED_RATIO.equals(allocationMethod)
                && !METHOD_USAGE_RATIO.equals(allocationMethod)
                && !METHOD_EQUAL.equals(allocationMethod)) {
            throw exception(ENERGY_ALLOCATION_RULE_METHOD_INVALID);
        }
    }

    private void validateEffectiveRange(LocalDate effectiveStartDate, LocalDate effectiveEndDate) {
        if (effectiveStartDate != null && effectiveEndDate != null && effectiveEndDate.isBefore(effectiveStartDate)) {
            throw exception(ENERGY_ALLOCATION_RULE_PERIOD_INVALID);
        }
    }

    private SourceInfo validateSource(Long siteId, String energyType, String sourceType, Long sourceId) {
        if (SOURCE_TYPE_METER.equals(sourceType)) {
            EnergyMeterDO meter = meterMapper.selectById(sourceId);
            if (meter == null || !Objects.equals(siteId, meter.getSiteId())
                    || !Objects.equals(energyType, meter.getEnergyType())) {
                throw exception(ENERGY_ALLOCATION_RULE_SOURCE_INVALID);
            }
            return new SourceInfo(meter.getId(), meter.getMeterName());
        }
        if (SOURCE_TYPE_SPACE.equals(sourceType)) {
            EnergySpaceDO space = spaceMapper.selectById(sourceId);
            if (space == null || !Objects.equals(siteId, space.getSiteId())) {
                throw exception(ENERGY_ALLOCATION_RULE_SOURCE_INVALID);
            }
            return new SourceInfo(space.getId(), space.getName());
        }
        throw exception(ENERGY_ALLOCATION_RULE_SOURCE_INVALID);
    }

    private List<TargetConfig> parseAndValidateTargets(Long siteId, String sourceType, Long sourceId,
                                                       String allocationMethod, String targetConfigJson) {
        if (StrUtil.isBlank(targetConfigJson)) {
            throw exception(ENERGY_ALLOCATION_RULE_TARGET_REQUIRED);
        }
        JSONArray array;
        try {
            array = JSONUtil.parseArray(targetConfigJson);
        } catch (Exception ex) {
            throw exception(ENERGY_ALLOCATION_RULE_TARGET_INVALID);
        }
        if (array.isEmpty()) {
            throw exception(ENERGY_ALLOCATION_RULE_TARGET_REQUIRED);
        }

        List<TargetConfig> configs = new ArrayList<>();
        Set<Long> targetIds = new LinkedHashSet<>();
        for (Object item : array) {
            JSONObject obj;
            try {
                obj = JSONUtil.parseObj(item);
            } catch (Exception ex) {
                throw exception(ENERGY_ALLOCATION_RULE_TARGET_INVALID);
            }
            Long spaceId = obj.getLong("spaceId");
            if (spaceId == null || !targetIds.add(spaceId)) {
                throw exception(ENERGY_ALLOCATION_RULE_TARGET_INVALID);
            }
            BigDecimal ratio = firstNonNull(obj.getBigDecimal("ratio", null),
                    obj.getBigDecimal("weight", null), obj.getBigDecimal("percent", null));
            configs.add(new TargetConfig(spaceId, ratio, null));
        }

        Map<Long, EnergySpaceDO> spaceMap = new LinkedHashMap<>();
        for (EnergySpaceDO space : spaceMapper.selectBatchIds(targetIds)) {
            spaceMap.put(space.getId(), space);
        }
        BigDecimal fixedTotalWeight = BigDecimal.ZERO;
        for (TargetConfig config : configs) {
            EnergySpaceDO space = spaceMap.get(config.getSpaceId());
            if (space == null || !Objects.equals(siteId, space.getSiteId())
                    || (SOURCE_TYPE_SPACE.equals(sourceType) && Objects.equals(sourceId, config.getSpaceId()))) {
                throw exception(ENERGY_ALLOCATION_RULE_TARGET_INVALID);
            }
            config.setSpaceName(space.getName());
            if (METHOD_FIXED_RATIO.equals(allocationMethod)) {
                if (config.getRatio() == null || config.getRatio().compareTo(BigDecimal.ZERO) <= 0) {
                    throw exception(ENERGY_ALLOCATION_RULE_TARGET_INVALID);
                }
                fixedTotalWeight = fixedTotalWeight.add(config.getRatio());
            }
        }
        if (METHOD_FIXED_RATIO.equals(allocationMethod) && fixedTotalWeight.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(ENERGY_ALLOCATION_RULE_TARGET_INVALID);
        }
        return configs;
    }

    private AllocationEvaluation evaluateAllocation(EnergyAllocationExecuteReqVO reqVO) {
        EnergyAllocationRuleDO rule = validateAllocationRuleExists(reqVO.getRuleId());
        validateStatGranularity(rule.getStatGranularity());
        validateAllocationMethod(rule.getAllocationMethod());
        SourceInfo sourceInfo = validateSource(rule.getSiteId(), rule.getEnergyType(), rule.getSourceType(), rule.getSourceId());
        List<TargetConfig> targetConfigs = parseAndValidateTargets(rule.getSiteId(), rule.getSourceType(),
                rule.getSourceId(), rule.getAllocationMethod(), rule.getTargetConfigJson());
        PeriodRange periodRange = resolvePeriodRange(rule, reqVO);

        List<EnergyAllocationPreviewRespVO.Row> rows = new ArrayList<>();
        BigDecimal totalSourceUsageValue = BigDecimal.ZERO;
        BigDecimal totalAllocatedUsageValue = BigDecimal.ZERO;
        BigDecimal totalAllocatedCostValue = BigDecimal.ZERO;
        BigDecimal totalAllocatedCarbonValue = BigDecimal.ZERO;
        int missingSourceDataCount = 0;
        int weightFallbackCount = 0;
        for (LocalDate period = periodRange.getStartDate(); !period.isAfter(periodRange.getEndDate());
             period = nextPeriod(period, rule.getStatGranularity())) {
            EnergyAllocationPreviewRespVO.Row row = buildPreviewRow(rule, targetConfigs, period);
            rows.add(row);
            if (Boolean.TRUE.equals(row.getMissingSourceData())) {
                missingSourceDataCount++;
            }
            if (Boolean.TRUE.equals(row.getWeightFallback())) {
                weightFallbackCount++;
            }
            totalSourceUsageValue = totalSourceUsageValue.add(defaultZero(row.getSourceUsageValue()));
            totalAllocatedUsageValue = totalAllocatedUsageValue.add(defaultZero(row.getAllocatedUsageValue()));
            totalAllocatedCostValue = totalAllocatedCostValue.add(defaultZero(row.getAllocatedCostValue()));
            totalAllocatedCarbonValue = totalAllocatedCarbonValue.add(defaultZero(row.getAllocatedCarbonValue()));
        }

        EnergyAllocationPreviewRespVO respVO = new EnergyAllocationPreviewRespVO();
        respVO.setRuleId(rule.getId());
        respVO.setRuleName(rule.getRuleName());
        respVO.setSiteId(rule.getSiteId());
        respVO.setEnergyType(rule.getEnergyType());
        respVO.setStatGranularity(rule.getStatGranularity());
        respVO.setStartDate(periodRange.getStartDate());
        respVO.setEndDate(periodRange.getEndDate());
        respVO.setSourceType(rule.getSourceType());
        respVO.setSourceId(rule.getSourceId());
        respVO.setSourceName(sourceInfo.getSourceName());
        respVO.setAllocationMethod(rule.getAllocationMethod());
        respVO.setRowCount(rows.size());
        respVO.setTargetCount(targetConfigs.size());
        respVO.setMissingSourceDataCount(missingSourceDataCount);
        respVO.setWeightFallbackCount(weightFallbackCount);
        respVO.setTotalSourceUsageValue(scale(totalSourceUsageValue));
        respVO.setTotalAllocatedUsageValue(scale(totalAllocatedUsageValue));
        respVO.setTotalAllocatedCostValue(scale(totalAllocatedCostValue));
        respVO.setTotalAllocatedCarbonValue(scale(totalAllocatedCarbonValue));
        respVO.setExecuted(false);
        respVO.setResultCount(0);
        respVO.setRows(rows);
        return new AllocationEvaluation(rule, respVO);
    }

    private PeriodRange resolvePeriodRange(EnergyAllocationRuleDO rule, EnergyAllocationExecuteReqVO reqVO) {
        LocalDate startDate = normalizePeriod(rule.getStatGranularity(), reqVO.getStartDate());
        LocalDate endDate = normalizePeriod(rule.getStatGranularity(), reqVO.getEndDate());
        if (endDate.isBefore(startDate)) {
            LocalDate temp = startDate;
            startDate = endDate;
            endDate = temp;
        }
        if (rule.getEffectiveStartDate() != null) {
            LocalDate effectiveStartDate = normalizePeriod(rule.getStatGranularity(), rule.getEffectiveStartDate());
            if (effectiveStartDate.isAfter(startDate)) {
                startDate = effectiveStartDate;
            }
        }
        if (rule.getEffectiveEndDate() != null) {
            LocalDate effectiveEndDate = normalizePeriod(rule.getStatGranularity(), rule.getEffectiveEndDate());
            if (effectiveEndDate.isBefore(endDate)) {
                endDate = effectiveEndDate;
            }
        }
        if (endDate.isBefore(startDate)) {
            throw exception(ENERGY_ALLOCATION_RULE_PERIOD_INVALID);
        }
        validateAllocationPeriodRange(startDate, endDate, rule.getStatGranularity());
        return new PeriodRange(startDate, endDate);
    }

    private void validateAllocationPeriodRange(LocalDate startDate, LocalDate endDate, String statGranularity) {
        int count = 0;
        for (LocalDate period = startDate; !period.isAfter(endDate); period = nextPeriod(period, statGranularity)) {
            count++;
            if (count > MAX_ALLOCATION_PERIODS) {
                throw exception(ENERGY_ALLOCATION_RULE_PERIOD_INVALID);
            }
        }
    }

    private EnergyAllocationPreviewRespVO.Row buildPreviewRow(EnergyAllocationRuleDO rule,
                                                              List<TargetConfig> targetConfigs,
                                                              LocalDate period) {
        SourceAggregateValue sourceAggregate = loadSourceAggregate(rule, period);
        boolean missingSourceData = sourceAggregate == null;
        boolean sourceQualityWarn = sourceAggregate != null && sourceAggregate.getQualityStatus() != null
                && sourceAggregate.getQualityStatus() != QUALITY_STATUS_OK;
        WeightResult weightResult = resolveWeights(rule, targetConfigs, period);

        List<EnergyAllocationPreviewRespVO.Detail> details = new ArrayList<>();
        for (TargetConfig targetConfig : targetConfigs) {
            BigDecimal ratio = weightResult.getRatios().getOrDefault(targetConfig.getSpaceId(), BigDecimal.ZERO);
            EnergyAllocationPreviewRespVO.Detail detail = new EnergyAllocationPreviewRespVO.Detail();
            detail.setTargetSpaceId(targetConfig.getSpaceId());
            detail.setTargetSpaceName(targetConfig.getSpaceName());
            detail.setAllocationRatio(scaleRatio(ratio));
            detail.setWeightValue(scale(weightResult.getWeights().get(targetConfig.getSpaceId())));
            detail.setAllocatedUsageValue(allocateValue(sourceAggregate != null ? sourceAggregate.getUsageValue() : null, ratio));
            detail.setAllocatedCostValue(allocateValue(sourceAggregate != null ? sourceAggregate.getCostValue() : null, ratio));
            detail.setAllocatedCarbonValue(allocateValue(sourceAggregate != null ? sourceAggregate.getCarbonValue() : null, ratio));
            boolean targetQualityWarn = weightResult.getQualityStatuses().getOrDefault(
                    targetConfig.getSpaceId(), QUALITY_STATUS_OK) != QUALITY_STATUS_OK;
            detail.setQualityStatus(missingSourceData || sourceQualityWarn || weightResult.isFallback()
                    || targetQualityWarn ? QUALITY_STATUS_WARN : QUALITY_STATUS_OK);
            details.add(detail);
        }
        rebalanceDetailValues(details, sourceAggregate);

        BigDecimal allocatedUsageValue = sumDetailValues(details, "usage");
        BigDecimal allocatedCostValue = sumDetailValues(details, "cost");
        BigDecimal allocatedCarbonValue = sumDetailValues(details, "carbon");
        EnergyAllocationPreviewRespVO.Row row = new EnergyAllocationPreviewRespVO.Row();
        row.setPeriodDate(period);
        row.setSourceUsageValue(sourceAggregate != null ? scale(sourceAggregate.getUsageValue()) : null);
        row.setSourceCostValue(sourceAggregate != null ? scale(sourceAggregate.getCostValue()) : null);
        row.setSourceCarbonValue(sourceAggregate != null ? scale(sourceAggregate.getCarbonValue()) : null);
        row.setMissingSourceData(missingSourceData);
        row.setWeightFallback(weightResult.isFallback());
        row.setAllocatedUsageValue(scale(allocatedUsageValue));
        row.setAllocatedCostValue(scale(allocatedCostValue));
        row.setAllocatedCarbonValue(scale(allocatedCarbonValue));
        row.setQualityStatus(details.stream().anyMatch(detail -> detail.getQualityStatus() != null
                && detail.getQualityStatus() != QUALITY_STATUS_OK) ? QUALITY_STATUS_WARN : QUALITY_STATUS_OK);
        row.setDetails(details);
        return row;
    }

    private SourceAggregateValue loadSourceAggregate(EnergyAllocationRuleDO rule, LocalDate period) {
        if (SOURCE_TYPE_METER.equals(rule.getSourceType())) {
            if (GRANULARITY_MONTH.equals(rule.getStatGranularity())) {
                EnergyMeterMonthDO row = meterMonthMapper.selectByMeterIdAndStatMonth(rule.getSourceId(), period);
                return row != null && matchesEnergyType(rule.getEnergyType(), row.getEnergyType())
                        ? SourceAggregateValue.of(row) : null;
            }
            EnergyMeterDayDO row = meterDayMapper.selectByMeterIdAndStatDate(rule.getSourceId(), period);
            return row != null && matchesEnergyType(rule.getEnergyType(), row.getEnergyType())
                    ? SourceAggregateValue.of(row) : null;
        }
        return loadSpaceAggregate(rule.getSiteId(), rule.getSourceId(), rule.getEnergyType(),
                rule.getStatGranularity(), period);
    }

    private SourceAggregateValue loadSpaceAggregate(Long siteId, Long spaceId, String energyType,
                                                    String statGranularity, LocalDate period) {
        if (GRANULARITY_MONTH.equals(statGranularity)) {
            EnergySpaceMonthDO row = spaceMonthMapper.selectBySiteIdAndSpaceIdAndEnergyTypeAndStatMonth(
                    siteId, spaceId, energyType, period);
            return row != null ? SourceAggregateValue.of(row) : null;
        }
        EnergySpaceDayDO row = spaceDayMapper.selectBySiteIdAndSpaceIdAndEnergyTypeAndStatDate(
                siteId, spaceId, energyType, period);
        return row != null ? SourceAggregateValue.of(row) : null;
    }

    private WeightResult resolveWeights(EnergyAllocationRuleDO rule, List<TargetConfig> targetConfigs, LocalDate period) {
        if (METHOD_USAGE_RATIO.equals(rule.getAllocationMethod())) {
            return resolveUsageRatioWeights(rule, targetConfigs, period);
        }
        Map<Long, BigDecimal> weights = new LinkedHashMap<>();
        Map<Long, Integer> qualityStatuses = new LinkedHashMap<>();
        BigDecimal totalWeight = BigDecimal.ZERO;
        for (TargetConfig targetConfig : targetConfigs) {
            BigDecimal weight = METHOD_FIXED_RATIO.equals(rule.getAllocationMethod())
                    ? targetConfig.getRatio() : BigDecimal.ONE;
            weights.put(targetConfig.getSpaceId(), weight);
            qualityStatuses.put(targetConfig.getSpaceId(), QUALITY_STATUS_OK);
            totalWeight = totalWeight.add(defaultZero(weight));
        }
        return new WeightResult(weights, buildRatioMap(weights, totalWeight), qualityStatuses, false);
    }

    private WeightResult resolveUsageRatioWeights(EnergyAllocationRuleDO rule, List<TargetConfig> targetConfigs,
                                                  LocalDate period) {
        Map<Long, BigDecimal> weights = new LinkedHashMap<>();
        Map<Long, Integer> qualityStatuses = new LinkedHashMap<>();
        BigDecimal totalWeight = BigDecimal.ZERO;
        for (TargetConfig targetConfig : targetConfigs) {
            SourceAggregateValue targetAggregate = loadSpaceAggregate(rule.getSiteId(), targetConfig.getSpaceId(),
                    rule.getEnergyType(), rule.getStatGranularity(), period);
            BigDecimal weight = targetAggregate != null ? defaultZero(targetAggregate.getUsageValue()) : BigDecimal.ZERO;
            if (weight.compareTo(BigDecimal.ZERO) < 0) {
                weight = BigDecimal.ZERO;
            }
            weights.put(targetConfig.getSpaceId(), weight);
            totalWeight = totalWeight.add(weight);
            qualityStatuses.put(targetConfig.getSpaceId(), targetAggregate == null
                    || (targetAggregate.getQualityStatus() != null
                    && targetAggregate.getQualityStatus() != QUALITY_STATUS_OK)
                    ? QUALITY_STATUS_WARN : QUALITY_STATUS_OK);
        }
        if (totalWeight.compareTo(BigDecimal.ZERO) <= 0) {
            weights.clear();
            for (TargetConfig targetConfig : targetConfigs) {
                weights.put(targetConfig.getSpaceId(), BigDecimal.ONE);
                qualityStatuses.put(targetConfig.getSpaceId(), QUALITY_STATUS_WARN);
            }
            return new WeightResult(weights, buildRatioMap(weights, BigDecimal.valueOf(targetConfigs.size())),
                    qualityStatuses, true);
        }
        return new WeightResult(weights, buildRatioMap(weights, totalWeight), qualityStatuses, false);
    }

    private Map<Long, BigDecimal> buildRatioMap(Map<Long, BigDecimal> weights, BigDecimal totalWeight) {
        Map<Long, BigDecimal> ratios = new LinkedHashMap<>();
        for (Map.Entry<Long, BigDecimal> entry : weights.entrySet()) {
            BigDecimal ratio = totalWeight != null && totalWeight.compareTo(BigDecimal.ZERO) > 0
                    ? defaultZero(entry.getValue()).divide(totalWeight, CALC_RATIO_SCALE, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            ratios.put(entry.getKey(), ratio);
        }
        return ratios;
    }

    private EnergyAllocationResultDO buildAllocationResult(EnergyAllocationRuleDO rule,
                                                           EnergyAllocationPreviewRespVO.Row row,
                                                           EnergyAllocationPreviewRespVO.Detail detail) {
        EnergyAllocationResultDO result = EnergyAllocationResultDO.builder()
                .ruleId(rule.getId())
                .siteId(rule.getSiteId())
                .ruleCode(rule.getRuleCode())
                .ruleName(rule.getRuleName())
                .energyType(rule.getEnergyType())
                .statGranularity(rule.getStatGranularity())
                .periodDate(row.getPeriodDate())
                .sourceType(rule.getSourceType())
                .sourceId(rule.getSourceId())
                .targetSpaceId(detail.getTargetSpaceId())
                .allocationMethod(rule.getAllocationMethod())
                .allocationRatio(detail.getAllocationRatio())
                .sourceUsageValue(row.getSourceUsageValue())
                .allocatedUsageValue(detail.getAllocatedUsageValue())
                .allocatedCostValue(detail.getAllocatedCostValue())
                .allocatedCarbonValue(detail.getAllocatedCarbonValue())
                .qualityStatus(detail.getQualityStatus())
                .remark(buildResultRemark(row))
                .build();
        result.setTenantId(rule.getTenantId());
        result.setDeleted(false);
        return result;
    }

    private String buildResultRemark(EnergyAllocationPreviewRespVO.Row row) {
        List<String> remarks = new ArrayList<>();
        if (Boolean.TRUE.equals(row.getMissingSourceData())) {
            remarks.add("source_missing");
        }
        if (Boolean.TRUE.equals(row.getWeightFallback())) {
            remarks.add("weight_fallback_equal");
        }
        return remarks.isEmpty() ? null : String.join(",", remarks);
    }

    private void rebalanceDetailValues(List<EnergyAllocationPreviewRespVO.Detail> details,
                                       SourceAggregateValue sourceAggregate) {
        if (sourceAggregate == null || details.isEmpty()) {
            return;
        }
        EnergyAllocationPreviewRespVO.Detail last = details.get(details.size() - 1);
        last.setAllocatedUsageValue(subtractPrevious(details, scale(sourceAggregate.getUsageValue()), "usage"));
        last.setAllocatedCostValue(subtractPrevious(details, scale(sourceAggregate.getCostValue()), "cost"));
        last.setAllocatedCarbonValue(subtractPrevious(details, scale(sourceAggregate.getCarbonValue()), "carbon"));
    }

    private BigDecimal subtractPrevious(List<EnergyAllocationPreviewRespVO.Detail> details, BigDecimal total,
                                        String metricType) {
        BigDecimal value = defaultZero(total);
        for (int i = 0; i < details.size() - 1; i++) {
            value = value.subtract(resolveDetailValue(details.get(i), metricType));
        }
        return scale(value);
    }

    private BigDecimal sumDetailValues(List<EnergyAllocationPreviewRespVO.Detail> details, String metricType) {
        BigDecimal result = BigDecimal.ZERO;
        for (EnergyAllocationPreviewRespVO.Detail detail : details) {
            result = result.add(resolveDetailValue(detail, metricType));
        }
        return result;
    }

    private BigDecimal resolveDetailValue(EnergyAllocationPreviewRespVO.Detail detail, String metricType) {
        return switch (metricType) {
            case "cost" -> defaultZero(detail.getAllocatedCostValue());
            case "carbon" -> defaultZero(detail.getAllocatedCarbonValue());
            default -> defaultZero(detail.getAllocatedUsageValue());
        };
    }

    private BigDecimal allocateValue(BigDecimal sourceValue, BigDecimal ratio) {
        if (sourceValue == null || ratio == null) {
            return BigDecimal.ZERO.setScale(VALUE_SCALE, RoundingMode.HALF_UP);
        }
        return scale(defaultZero(sourceValue).multiply(ratio));
    }

    private boolean matchesEnergyType(String expectedEnergyType, String actualEnergyType) {
        return actualEnergyType == null || Objects.equals(expectedEnergyType, actualEnergyType);
    }

    private LocalDate normalizePeriod(String statGranularity, LocalDate date) {
        return GRANULARITY_MONTH.equals(statGranularity) ? date.withDayOfMonth(1) : date;
    }

    private LocalDate nextPeriod(LocalDate date, String statGranularity) {
        return GRANULARITY_MONTH.equals(statGranularity) ? date.plusMonths(1) : date.plusDays(1);
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    @SafeVarargs
    private final <T> T firstNonNull(T... values) {
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private BigDecimal scale(BigDecimal value) {
        return value != null ? value.setScale(VALUE_SCALE, RoundingMode.HALF_UP) : null;
    }

    private BigDecimal scaleRatio(BigDecimal value) {
        return value != null ? value.setScale(RATIO_SCALE, RoundingMode.HALF_UP) : null;
    }

    private static class AllocationEvaluation {

        private final EnergyAllocationRuleDO rule;
        private final EnergyAllocationPreviewRespVO respVO;

        AllocationEvaluation(EnergyAllocationRuleDO rule, EnergyAllocationPreviewRespVO respVO) {
            this.rule = rule;
            this.respVO = respVO;
        }

        EnergyAllocationRuleDO getRule() {
            return rule;
        }

        EnergyAllocationPreviewRespVO getRespVO() {
            return respVO;
        }
    }

    private static class PeriodRange {

        private final LocalDate startDate;
        private final LocalDate endDate;

        PeriodRange(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }

        LocalDate getStartDate() {
            return startDate;
        }

        LocalDate getEndDate() {
            return endDate;
        }
    }

    private static class SourceInfo {

        private final Long sourceId;
        private final String sourceName;

        SourceInfo(Long sourceId, String sourceName) {
            this.sourceId = sourceId;
            this.sourceName = sourceName;
        }

        Long getSourceId() {
            return sourceId;
        }

        String getSourceName() {
            return sourceName;
        }
    }

    private static class TargetConfig {

        private final Long spaceId;
        private final BigDecimal ratio;
        private String spaceName;

        TargetConfig(Long spaceId, BigDecimal ratio, String spaceName) {
            this.spaceId = spaceId;
            this.ratio = ratio;
            this.spaceName = spaceName;
        }

        Long getSpaceId() {
            return spaceId;
        }

        BigDecimal getRatio() {
            return ratio;
        }

        String getSpaceName() {
            return spaceName;
        }

        void setSpaceName(String spaceName) {
            this.spaceName = spaceName;
        }
    }

    private static class WeightResult {

        private final Map<Long, BigDecimal> weights;
        private final Map<Long, BigDecimal> ratios;
        private final Map<Long, Integer> qualityStatuses;
        private final boolean fallback;

        WeightResult(Map<Long, BigDecimal> weights, Map<Long, BigDecimal> ratios,
                     Map<Long, Integer> qualityStatuses, boolean fallback) {
            this.weights = weights;
            this.ratios = ratios;
            this.qualityStatuses = qualityStatuses;
            this.fallback = fallback;
        }

        Map<Long, BigDecimal> getWeights() {
            return weights;
        }

        Map<Long, BigDecimal> getRatios() {
            return ratios;
        }

        Map<Long, Integer> getQualityStatuses() {
            return qualityStatuses;
        }

        boolean isFallback() {
            return fallback;
        }
    }

    private static class SourceAggregateValue {

        private final BigDecimal usageValue;
        private final BigDecimal costValue;
        private final BigDecimal carbonValue;
        private final Integer qualityStatus;

        SourceAggregateValue(BigDecimal usageValue, BigDecimal costValue, BigDecimal carbonValue,
                             Integer qualityStatus) {
            this.usageValue = usageValue;
            this.costValue = costValue;
            this.carbonValue = carbonValue;
            this.qualityStatus = qualityStatus;
        }

        static SourceAggregateValue of(EnergyMeterDayDO row) {
            return new SourceAggregateValue(row.getUsageValue(), row.getCostValue(),
                    row.getCarbonValue(), row.getQualityStatus());
        }

        static SourceAggregateValue of(EnergyMeterMonthDO row) {
            return new SourceAggregateValue(row.getUsageValue(), row.getCostValue(),
                    row.getCarbonValue(), row.getQualityStatus());
        }

        static SourceAggregateValue of(EnergySpaceDayDO row) {
            return new SourceAggregateValue(row.getUsageValue(), row.getCostValue(),
                    row.getCarbonValue(), row.getQualityStatus());
        }

        static SourceAggregateValue of(EnergySpaceMonthDO row) {
            return new SourceAggregateValue(row.getUsageValue(), row.getCostValue(),
                    row.getCarbonValue(), row.getQualityStatus());
        }

        BigDecimal getUsageValue() {
            return usageValue;
        }

        BigDecimal getCostValue() {
            return costValue;
        }

        BigDecimal getCarbonValue() {
            return carbonValue;
        }

        Integer getQualityStatus() {
            return qualityStatus;
        }
    }
}
