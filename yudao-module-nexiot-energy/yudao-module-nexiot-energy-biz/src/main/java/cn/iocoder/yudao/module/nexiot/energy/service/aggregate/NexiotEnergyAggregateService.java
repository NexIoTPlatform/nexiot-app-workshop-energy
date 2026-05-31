package cn.iocoder.yudao.module.nexiot.energy.service.aggregate;

import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterHourDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterMonthDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyItemDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyItemMonthDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceMonthDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.item.EnergyItemDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tsdb.EnergyPointDataDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyItemDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterHourMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergySpaceDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergySpaceMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyItemMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.item.EnergyItemMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tsdb.EnergyPointDataMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.carbon.NexiotEnergyCarbonFactorService;
import cn.iocoder.yudao.module.nexiot.energy.service.tariff.NexiotEnergyTariffPolicyService;
import cn.iocoder.yudao.module.nexiot.energy.service.tariffperiod.NexiotEnergyTariffPeriodService;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 能源聚合计算服务。
 */
@Service
@Slf4j
public class NexiotEnergyAggregateService {

    private static final int QUALITY_STATUS_OK = 0;
    private static final int QUALITY_STATUS_WARN = 1;
    private static final BigDecimal FALLBACK_HOURLY_USAGE_WARN_THRESHOLD = new BigDecimal("10000");
    private static final BigDecimal FALLBACK_WATER_HOURLY_USAGE_WARN_THRESHOLD = new BigDecimal("1000");

    @Resource
    private EnergyMeterMapper meterMapper;
    @Resource
    private EnergyMeterPointMapper meterPointMapper;
    @Resource
    private EnergyPointDataMapper pointDataMapper;
    @Resource
    private EnergyMeterHourMapper meterHourMapper;
    @Resource
    private EnergyMeterDayMapper meterDayMapper;
    @Resource
    private EnergyMeterMonthMapper meterMonthMapper;
    @Resource
    private EnergySpaceMapper spaceMapper;
    @Resource
    private EnergyItemMapper itemMapper;
    @Resource
    private EnergySpaceDayMapper spaceDayMapper;
    @Resource
    private EnergyItemDayMapper itemDayMapper;
    @Resource
    private EnergySpaceMonthMapper spaceMonthMapper;
    @Resource
    private EnergyItemMonthMapper itemMonthMapper;
    @Resource
    private NexiotEnergyTariffPolicyService tariffPolicyService;
    @Resource
    private NexiotEnergyCarbonFactorService carbonFactorService;
    @Resource
    private NexiotEnergyTariffPeriodService tariffPeriodService;

    @Value("${nexiot.energy.aggregate.default-hourly-usage-warn-threshold:10000}")
    private BigDecimal defaultHourlyUsageWarnThreshold;
    @Value("${nexiot.energy.aggregate.water-hourly-usage-warn-threshold:1000}")
    private BigDecimal waterHourlyUsageWarnThreshold;

    @Transactional(rollbackFor = Exception.class)
    public void refreshBySample(Long meterId, LocalDateTime sampleTime) {
        if (meterId == null || sampleTime == null) {
            return;
        }
        EnergyMeterDO meter = meterMapper.selectById(meterId);
        if (meter == null) {
            return;
        }
        LocalDateTime statTime = sampleTime.truncatedTo(ChronoUnit.HOURS);
        refreshHour(meter, statTime);
        LocalDate statDate = statTime.toLocalDate();
        LocalDate statMonth = statDate.withDayOfMonth(1);
        refreshDay(meter, statDate);
        refreshMonth(meter, statMonth);
        refreshSpaceAndItemDayAggregates(meter.getSiteId(), statDate);
        refreshSpaceAndItemMonthAggregates(meter.getSiteId(), statMonth);
    }

    @Transactional(rollbackFor = Exception.class)
    public AggregateRebuildResult rebuildRecentDays(int days, Long meterId) {
        int normalizedDays = Math.max(days, 1);
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(normalizedDays - 1L);
        return rebuild(startDate, endDate, meterId);
    }

    @Transactional(rollbackFor = Exception.class)
    public AggregateRebuildResult rebuild(LocalDate startDate, LocalDate endDate, Long meterId) {
        LocalDate normalizedStart = startDate != null ? startDate : LocalDate.now().minusDays(6);
        LocalDate normalizedEnd = endDate != null ? endDate : LocalDate.now();
        if (normalizedEnd.isBefore(normalizedStart)) {
            LocalDate temp = normalizedStart;
            normalizedStart = normalizedEnd;
            normalizedEnd = temp;
        }
        List<EnergyMeterDO> meters = loadMeters(meterId);
        AggregateRebuildResult result = AggregateRebuildResult.builder()
                .startDate(normalizedStart)
                .endDate(normalizedEnd)
                .metersProcessed(meters.size())
                .build();
        Set<SiteDateKey> siteDateKeys = new LinkedHashSet<>();
        Set<MeterMonthKey> meterMonthKeys = new LinkedHashSet<>();
        Set<SiteMonthKey> siteMonthKeys = new LinkedHashSet<>();
        for (EnergyMeterDO meter : meters) {
            for (LocalDate date = normalizedStart; !date.isAfter(normalizedEnd); date = date.plusDays(1)) {
                result.setHourRefreshCount(result.getHourRefreshCount() + refreshDayHours(meter, date));
                if (refreshDay(meter, date)) {
                    result.setDayRefreshCount(result.getDayRefreshCount() + 1);
                }
                meterMonthKeys.add(new MeterMonthKey(meter.getId(), date.withDayOfMonth(1)));
                if (meter.getSiteId() != null) {
                    siteDateKeys.add(new SiteDateKey(meter.getSiteId(), date));
                    siteMonthKeys.add(new SiteMonthKey(meter.getSiteId(), date.withDayOfMonth(1)));
                }
            }
        }
        Map<Long, EnergyMeterDO> meterMap = meters.stream()
                .collect(LinkedHashMap::new, (map, meter) -> map.put(meter.getId(), meter), Map::putAll);
        for (MeterMonthKey meterMonthKey : meterMonthKeys) {
            EnergyMeterDO meter = meterMap.get(meterMonthKey.getMeterId());
            if (meter != null && refreshMonth(meter, meterMonthKey.getStatMonth())) {
                result.setMonthRefreshCount(result.getMonthRefreshCount() + 1);
            }
        }
        Map<Long, Map<Long, List<Long>>> spaceAncestorCache = new LinkedHashMap<>();
        Map<Long, List<Long>> itemAncestorMap = buildItemAncestorMap();
        for (SiteDateKey siteDateKey : siteDateKeys) {
            List<EnergyMeterDayMapper.AggregateSourceDTO> sourceList =
                    meterDayMapper.selectAggregateSourceBySiteIdAndStatDate(
                            siteDateKey.getSiteId(), siteDateKey.getStatDate());
            Map<Long, List<Long>> spaceAncestorMap = spaceAncestorCache.computeIfAbsent(
                    siteDateKey.getSiteId(), this::buildSpaceAncestorMap);
            result.setSpaceDayRefreshCount(result.getSpaceDayRefreshCount()
                    + refreshSpaceDayAggregates(
                    siteDateKey.getSiteId(), siteDateKey.getStatDate(), sourceList, spaceAncestorMap));
            result.setItemDayRefreshCount(result.getItemDayRefreshCount()
                    + refreshItemDayAggregates(
                    siteDateKey.getSiteId(), siteDateKey.getStatDate(), sourceList, itemAncestorMap));
        }
        for (SiteMonthKey siteMonthKey : siteMonthKeys) {
            List<EnergyMeterMonthMapper.AggregateSourceDTO> sourceList =
                    meterMonthMapper.selectAggregateSourceBySiteIdAndStatMonth(
                            siteMonthKey.getSiteId(), siteMonthKey.getStatMonth());
            Map<Long, List<Long>> spaceAncestorMap = spaceAncestorCache.computeIfAbsent(
                    siteMonthKey.getSiteId(), this::buildSpaceAncestorMap);
            result.setSpaceMonthRefreshCount(result.getSpaceMonthRefreshCount()
                    + refreshSpaceMonthAggregates(
                    siteMonthKey.getSiteId(), siteMonthKey.getStatMonth(), sourceList, spaceAncestorMap));
            result.setItemMonthRefreshCount(result.getItemMonthRefreshCount()
                    + refreshItemMonthAggregates(
                    siteMonthKey.getSiteId(), siteMonthKey.getStatMonth(), sourceList, itemAncestorMap));
        }
        return result;
    }

    private int refreshDayHours(EnergyMeterDO meter, LocalDate date) {
        int count = 0;
        LocalDateTime start = date.atStartOfDay();
        for (int hour = 0; hour < 24; hour++) {
            if (refreshHour(meter, start.plusHours(hour))) {
                count++;
            }
        }
        return count;
    }

    private boolean refreshHour(EnergyMeterDO meter, LocalDateTime statTime) {
        EnergyMeterHourDO aggregate = calculateHourAggregate(meter, statTime);
        return upsertHourAggregate(meter, statTime, aggregate);
    }

    private boolean refreshDay(EnergyMeterDO meter, LocalDate statDate) {
        EnergyMeterDayDO aggregate = calculateDayAggregate(meter, statDate);
        return upsertDayAggregate(meter, statDate, aggregate);
    }

    private boolean refreshMonth(EnergyMeterDO meter, LocalDate statMonth) {
        EnergyMeterMonthDO aggregate = calculateMonthAggregate(meter, statMonth);
        return upsertMonthAggregate(meter, statMonth, aggregate);
    }

    private void refreshSpaceAndItemDayAggregates(Long siteId, LocalDate statDate) {
        if (siteId == null || statDate == null) {
            return;
        }
        List<EnergyMeterDayMapper.AggregateSourceDTO> sourceList =
                meterDayMapper.selectAggregateSourceBySiteIdAndStatDate(siteId, statDate);
        Map<Long, List<Long>> spaceAncestorMap = buildSpaceAncestorMap(siteId);
        Map<Long, List<Long>> itemAncestorMap = buildItemAncestorMap();
        refreshSpaceDayAggregates(siteId, statDate, sourceList, spaceAncestorMap);
        refreshItemDayAggregates(siteId, statDate, sourceList, itemAncestorMap);
    }

    private void refreshSpaceAndItemMonthAggregates(Long siteId, LocalDate statMonth) {
        if (siteId == null || statMonth == null) {
            return;
        }
        List<EnergyMeterMonthMapper.AggregateSourceDTO> sourceList =
                meterMonthMapper.selectAggregateSourceBySiteIdAndStatMonth(siteId, statMonth);
        Map<Long, List<Long>> spaceAncestorMap = buildSpaceAncestorMap(siteId);
        Map<Long, List<Long>> itemAncestorMap = buildItemAncestorMap();
        refreshSpaceMonthAggregates(siteId, statMonth, sourceList, spaceAncestorMap);
        refreshItemMonthAggregates(siteId, statMonth, sourceList, itemAncestorMap);
    }

    private EnergyMeterHourDO calculateHourAggregate(EnergyMeterDO meter, LocalDateTime statTime) {
        List<EnergyPointDataDO> rawDataList = pointDataMapper.selectListByMeterIdAndTimeRange(
                meter.getId(), statTime, statTime.plusHours(1));
        if (rawDataList.isEmpty()) {
            return null;
        }
        Map<Long, EnergyMeterPointDO> pointMetaMap = loadPointMetaMap(rawDataList);
        List<PointSeries> seriesList = buildSeriesList(rawDataList, pointMetaMap);
        if (seriesList.isEmpty()) {
            return null;
        }

        PointSeries usageSeries = selectUsageSeries(meter, seriesList);
        PointSeries statSeries = selectStatSeries(meter, seriesList, usageSeries);
        usageSeries = prependDeltaBaseline(meter, usageSeries, statTime);
        if (Objects.equals(statSeries.getPointId(), usageSeries.getPointId())) {
            statSeries = usageSeries;
        }
        UsageCalcResult usageCalc = calculateUsageValue(meter, usageSeries, statSeries, statTime, statTime.plusHours(1));
        PointSeries boundarySeries = isIntegralMode(meter) ? statSeries : usageSeries;
        BigDecimal usageValue = scale(usageCalc.getUsageValue());
        BigDecimal avgValue = calculateAverage(statSeries.getValues());
        BigDecimal maxValue = statSeries.getValues().stream().max(Comparator.naturalOrder()).orElse(null);
        BigDecimal minValue = statSeries.getValues().stream().min(Comparator.naturalOrder()).orElse(null);
        NexiotEnergyTariffPeriodService.TariffPeriodResolution periodResolution =
                tariffPeriodService.resolvePeriod(meter.getSiteId(), meter.getEnergyType(), statTime);
        BigDecimal periodPrice = periodResolution != null ? periodResolution.getPriceValue() : null;
        BigDecimal factorValue = carbonFactorService.resolveFactor(
                meter.getSiteId(), meter.getEnergyType(), statTime.toLocalDate());
        BigDecimal costValue = scale(defaultZero(tariffPolicyService.calculateUsageCost(
                meter.getSiteId(), meter.getEnergyType(), statTime, usageCalc.getUsageValue(), periodPrice)));
        BigDecimal carbonValue = scale(defaultZero(usageCalc.getUsageValue()).multiply(defaultZero(factorValue)));

        int qualityStatus = usageCalc.isWarn() ? QUALITY_STATUS_WARN : QUALITY_STATUS_OK;

        return EnergyMeterHourDO.builder()
                .meterId(meter.getId())
                .statTime(statTime)
                .energyType(meter.getEnergyType())
                .usageValue(usageValue)
                .startValue(scale(boundarySeries.firstValue()))
                .endValue(scale(boundarySeries.lastValue()))
                .avgValue(scale(avgValue))
                .maxValue(scale(maxValue))
                .minValue(scale(minValue))
                .costValue(costValue)
                .carbonValue(carbonValue)
                .qualityStatus(qualityStatus)
                .build();
    }

    private EnergyMeterDayDO calculateDayAggregate(EnergyMeterDO meter, LocalDate statDate) {
        List<EnergyMeterHourDO> hourList = meterHourMapper.selectListByMeterIdAndTimeRange(
                meter.getId(), statDate.atStartOfDay(), statDate.plusDays(1).atStartOfDay());
        if (hourList.isEmpty()) {
            return null;
        }
        BigDecimal peakValue = BigDecimal.ZERO;
        BigDecimal flatValue = BigDecimal.ZERO;
        BigDecimal valleyValue = BigDecimal.ZERO;
        for (EnergyMeterHourDO hour : hourList) {
            String periodType = tariffPeriodService.resolvePeriodType(
                    meter.getSiteId(), meter.getEnergyType(), hour.getStatTime());
            BigDecimal usageValue = defaultZero(hour.getUsageValue());
            if ("peak".equalsIgnoreCase(periodType)) {
                peakValue = peakValue.add(usageValue);
            } else if ("valley".equalsIgnoreCase(periodType)) {
                valleyValue = valleyValue.add(usageValue);
            } else {
                flatValue = flatValue.add(usageValue);
            }
        }
        return EnergyMeterDayDO.builder()
                .meterId(meter.getId())
                .statDate(statDate)
                .energyType(meter.getEnergyType())
                .usageValue(scale(sum(hourList.stream().map(EnergyMeterHourDO::getUsageValue).toList())))
                .costValue(scale(sum(hourList.stream().map(EnergyMeterHourDO::getCostValue).toList())))
                .carbonValue(scale(sum(hourList.stream().map(EnergyMeterHourDO::getCarbonValue).toList())))
                .peakValue(scale(peakValue))
                .flatValue(scale(flatValue))
                .valleyValue(scale(valleyValue))
                .qualityStatus(hourList.stream().anyMatch(hour -> hour.getQualityStatus() != null
                        && hour.getQualityStatus() != QUALITY_STATUS_OK) ? QUALITY_STATUS_WARN : QUALITY_STATUS_OK)
                .build();
    }

    private EnergyMeterMonthDO calculateMonthAggregate(EnergyMeterDO meter, LocalDate statMonth) {
        LocalDate monthStart = statMonth.withDayOfMonth(1);
        LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);
        List<EnergyMeterDayDO> dayList = meterDayMapper.selectListByMeterIdAndDateRange(
                meter.getId(), monthStart, monthEnd);
        if (dayList.isEmpty()) {
            return null;
        }
        return EnergyMeterMonthDO.builder()
                .meterId(meter.getId())
                .statMonth(monthStart)
                .energyType(meter.getEnergyType())
                .usageValue(scale(sum(dayList.stream().map(EnergyMeterDayDO::getUsageValue).toList())))
                .costValue(scale(sum(dayList.stream().map(EnergyMeterDayDO::getCostValue).toList())))
                .carbonValue(scale(sum(dayList.stream().map(EnergyMeterDayDO::getCarbonValue).toList())))
                .peakValue(scale(sum(dayList.stream().map(EnergyMeterDayDO::getPeakValue).toList())))
                .flatValue(scale(sum(dayList.stream().map(EnergyMeterDayDO::getFlatValue).toList())))
                .valleyValue(scale(sum(dayList.stream().map(EnergyMeterDayDO::getValleyValue).toList())))
                .qualityStatus(dayList.stream().anyMatch(day -> day.getQualityStatus() != null
                        && day.getQualityStatus() != QUALITY_STATUS_OK) ? QUALITY_STATUS_WARN : QUALITY_STATUS_OK)
                .build();
    }

    private boolean upsertHourAggregate(EnergyMeterDO meter, LocalDateTime statTime, EnergyMeterHourDO aggregate) {
        EnergyMeterHourDO existed = meterHourMapper.selectByMeterIdAndStatTime(meter.getId(), statTime);
        if (aggregate == null) {
            if (existed != null) {
                return meterHourMapper.deleteByMeterIdAndStatTime(meter.getId(), statTime) > 0;
            }
            return false;
        }
        if (existed == null) {
            aggregate.setTenantId(meter.getTenantId());
            aggregate.setDeleted(false);
            return meterHourMapper.insert(aggregate) > 0;
        }
        aggregate.setId(existed.getId());
        aggregate.setTenantId(existed.getTenantId());
        aggregate.setDeleted(existed.getDeleted());
        return meterHourMapper.updateById(aggregate) > 0;
    }

    private boolean upsertDayAggregate(EnergyMeterDO meter, LocalDate statDate, EnergyMeterDayDO aggregate) {
        EnergyMeterDayDO existed = meterDayMapper.selectByMeterIdAndStatDate(meter.getId(), statDate);
        if (aggregate == null) {
            if (existed != null) {
                return meterDayMapper.deleteByMeterIdAndStatDate(meter.getId(), statDate) > 0;
            }
            return false;
        }
        if (existed == null) {
            aggregate.setTenantId(meter.getTenantId());
            aggregate.setDeleted(false);
            return meterDayMapper.insert(aggregate) > 0;
        }
        aggregate.setId(existed.getId());
        aggregate.setTenantId(existed.getTenantId());
        aggregate.setDeleted(existed.getDeleted());
        return meterDayMapper.updateById(aggregate) > 0;
    }

    private boolean upsertMonthAggregate(EnergyMeterDO meter, LocalDate statMonth, EnergyMeterMonthDO aggregate) {
        EnergyMeterMonthDO existed = meterMonthMapper.selectByMeterIdAndStatMonth(meter.getId(), statMonth);
        if (aggregate == null) {
            if (existed != null) {
                return meterMonthMapper.deleteByMeterIdAndStatMonth(meter.getId(), statMonth) > 0;
            }
            return false;
        }
        if (existed == null) {
            aggregate.setTenantId(meter.getTenantId());
            aggregate.setDeleted(false);
            return meterMonthMapper.insert(aggregate) > 0;
        }
        aggregate.setId(existed.getId());
        aggregate.setTenantId(existed.getTenantId());
        aggregate.setDeleted(existed.getDeleted());
        return meterMonthMapper.updateById(aggregate) > 0;
    }

    private int refreshSpaceDayAggregates(Long siteId, LocalDate statDate,
                                          List<EnergyMeterDayMapper.AggregateSourceDTO> sourceList,
                                          Map<Long, List<Long>> spaceAncestorMap) {
        spaceDayMapper.deleteForceBySiteIdAndStatDate(siteId, statDate);
        if (sourceList.isEmpty()) {
            return 0;
        }
        List<EnergySpaceDayDO> rows = aggregateByDimension(
                        sourceList, EnergyMeterDayMapper.AggregateSourceDTO::getSpaceId, spaceAncestorMap)
                .values().stream()
                .map(this::toSpaceDayDO)
                .toList();
        if (rows.isEmpty()) {
            return 0;
        }
        spaceDayMapper.insertBatch(rows);
        return rows.size();
    }

    private int refreshItemDayAggregates(Long siteId, LocalDate statDate,
                                         List<EnergyMeterDayMapper.AggregateSourceDTO> sourceList,
                                         Map<Long, List<Long>> itemAncestorMap) {
        itemDayMapper.deleteForceBySiteIdAndStatDate(siteId, statDate);
        if (sourceList.isEmpty()) {
            return 0;
        }
        List<EnergyItemDayDO> rows = aggregateByDimension(
                        sourceList, EnergyMeterDayMapper.AggregateSourceDTO::getItemId, itemAncestorMap)
                .values().stream()
                .map(this::toItemDayDO)
                .toList();
        if (rows.isEmpty()) {
            return 0;
        }
        itemDayMapper.insertBatch(rows);
        return rows.size();
    }

    private int refreshSpaceMonthAggregates(Long siteId, LocalDate statMonth,
                                            List<EnergyMeterMonthMapper.AggregateSourceDTO> sourceList,
                                            Map<Long, List<Long>> spaceAncestorMap) {
        spaceMonthMapper.deleteForceBySiteIdAndStatMonth(siteId, statMonth);
        if (sourceList.isEmpty()) {
            return 0;
        }
        List<EnergySpaceMonthDO> rows = aggregateMonthByDimension(
                        sourceList, EnergyMeterMonthMapper.AggregateSourceDTO::getSpaceId, spaceAncestorMap)
                .values().stream()
                .map(this::toSpaceMonthDO)
                .toList();
        if (rows.isEmpty()) {
            return 0;
        }
        spaceMonthMapper.insertBatch(rows);
        return rows.size();
    }

    private int refreshItemMonthAggregates(Long siteId, LocalDate statMonth,
                                           List<EnergyMeterMonthMapper.AggregateSourceDTO> sourceList,
                                           Map<Long, List<Long>> itemAncestorMap) {
        itemMonthMapper.deleteForceBySiteIdAndStatMonth(siteId, statMonth);
        if (sourceList.isEmpty()) {
            return 0;
        }
        List<EnergyItemMonthDO> rows = aggregateMonthByDimension(
                        sourceList, EnergyMeterMonthMapper.AggregateSourceDTO::getItemId, itemAncestorMap)
                .values().stream()
                .map(this::toItemMonthDO)
                .toList();
        if (rows.isEmpty()) {
            return 0;
        }
        itemMonthMapper.insertBatch(rows);
        return rows.size();
    }

    private Map<DimensionAggregateKey, DimensionAggregateBucket> aggregateByDimension(
            List<EnergyMeterDayMapper.AggregateSourceDTO> sourceList,
            Function<EnergyMeterDayMapper.AggregateSourceDTO, Long> dimensionResolver,
            Map<Long, List<Long>> ancestorMap) {
        Map<DimensionAggregateKey, DimensionAggregateBucket> result = new LinkedHashMap<>();
        for (EnergyMeterDayMapper.AggregateSourceDTO source : sourceList) {
            Long dimensionId = dimensionResolver.apply(source);
            if (dimensionId == null || dimensionId <= 0) {
                continue;
            }
            List<Long> aggregateIds = ancestorMap.getOrDefault(dimensionId, List.of(dimensionId));
            for (Long aggregateId : aggregateIds) {
                DimensionAggregateKey key = new DimensionAggregateKey(
                        source.getTenantId(), source.getSiteId(), aggregateId, source.getStatDate(), source.getEnergyType());
                DimensionAggregateBucket bucket = result.computeIfAbsent(key,
                        ignored -> DimensionAggregateBucket.builder()
                                .tenantId(source.getTenantId())
                                .siteId(source.getSiteId())
                                .dimensionId(aggregateId)
                                .statDate(source.getStatDate())
                                .energyType(source.getEnergyType())
                                .unit(source.getUnit())
                                .usageValue(BigDecimal.ZERO)
                                .costValue(BigDecimal.ZERO)
                                .carbonValue(BigDecimal.ZERO)
                                .peakValue(BigDecimal.ZERO)
                                .flatValue(BigDecimal.ZERO)
                                .valleyValue(BigDecimal.ZERO)
                                .qualityStatus(QUALITY_STATUS_OK)
                                .build());
                accumulateBucket(bucket, source);
            }
        }
        return result;
    }

    private void accumulateBucket(DimensionAggregateBucket bucket, EnergyMeterDayMapper.AggregateSourceDTO source) {
        bucket.setUsageValue(bucket.getUsageValue().add(defaultZero(source.getUsageValue())));
        bucket.setCostValue(bucket.getCostValue().add(defaultZero(source.getCostValue())));
        bucket.setCarbonValue(bucket.getCarbonValue().add(defaultZero(source.getCarbonValue())));
        bucket.setPeakValue(bucket.getPeakValue().add(defaultZero(source.getPeakValue())));
        bucket.setFlatValue(bucket.getFlatValue().add(defaultZero(source.getFlatValue())));
        bucket.setValleyValue(bucket.getValleyValue().add(defaultZero(source.getValleyValue())));
        if ((bucket.getUnit() == null || bucket.getUnit().isBlank())
                && source.getUnit() != null && !source.getUnit().isBlank()) {
            bucket.setUnit(source.getUnit());
        }
        if (source.getQualityStatus() != null && source.getQualityStatus() != QUALITY_STATUS_OK) {
            bucket.setQualityStatus(QUALITY_STATUS_WARN);
        }
    }

    private Map<MonthDimensionAggregateKey, MonthDimensionAggregateBucket> aggregateMonthByDimension(
            List<EnergyMeterMonthMapper.AggregateSourceDTO> sourceList,
            Function<EnergyMeterMonthMapper.AggregateSourceDTO, Long> dimensionResolver,
            Map<Long, List<Long>> ancestorMap) {
        Map<MonthDimensionAggregateKey, MonthDimensionAggregateBucket> result = new LinkedHashMap<>();
        for (EnergyMeterMonthMapper.AggregateSourceDTO source : sourceList) {
            Long dimensionId = dimensionResolver.apply(source);
            if (dimensionId == null || dimensionId <= 0) {
                continue;
            }
            List<Long> aggregateIds = ancestorMap.getOrDefault(dimensionId, List.of(dimensionId));
            for (Long aggregateId : aggregateIds) {
                MonthDimensionAggregateKey key = new MonthDimensionAggregateKey(
                        source.getTenantId(), source.getSiteId(), aggregateId, source.getStatMonth(), source.getEnergyType());
                MonthDimensionAggregateBucket bucket = result.computeIfAbsent(key,
                        ignored -> MonthDimensionAggregateBucket.builder()
                                .tenantId(source.getTenantId())
                                .siteId(source.getSiteId())
                                .dimensionId(aggregateId)
                                .statMonth(source.getStatMonth())
                                .energyType(source.getEnergyType())
                                .unit(source.getUnit())
                                .usageValue(BigDecimal.ZERO)
                                .costValue(BigDecimal.ZERO)
                                .carbonValue(BigDecimal.ZERO)
                                .peakValue(BigDecimal.ZERO)
                                .flatValue(BigDecimal.ZERO)
                                .valleyValue(BigDecimal.ZERO)
                                .qualityStatus(QUALITY_STATUS_OK)
                                .build());
                accumulateMonthBucket(bucket, source);
            }
        }
        return result;
    }

    private void accumulateMonthBucket(MonthDimensionAggregateBucket bucket, EnergyMeterMonthMapper.AggregateSourceDTO source) {
        bucket.setUsageValue(bucket.getUsageValue().add(defaultZero(source.getUsageValue())));
        bucket.setCostValue(bucket.getCostValue().add(defaultZero(source.getCostValue())));
        bucket.setCarbonValue(bucket.getCarbonValue().add(defaultZero(source.getCarbonValue())));
        bucket.setPeakValue(bucket.getPeakValue().add(defaultZero(source.getPeakValue())));
        bucket.setFlatValue(bucket.getFlatValue().add(defaultZero(source.getFlatValue())));
        bucket.setValleyValue(bucket.getValleyValue().add(defaultZero(source.getValleyValue())));
        if ((bucket.getUnit() == null || bucket.getUnit().isBlank())
                && source.getUnit() != null && !source.getUnit().isBlank()) {
            bucket.setUnit(source.getUnit());
        }
        if (source.getQualityStatus() != null && source.getQualityStatus() != QUALITY_STATUS_OK) {
            bucket.setQualityStatus(QUALITY_STATUS_WARN);
        }
    }

    private EnergySpaceDayDO toSpaceDayDO(DimensionAggregateBucket bucket) {
        EnergySpaceDayDO row = EnergySpaceDayDO.builder()
                .siteId(bucket.getSiteId())
                .spaceId(bucket.getDimensionId())
                .statDate(bucket.getStatDate())
                .energyType(bucket.getEnergyType())
                .unit(bucket.getUnit())
                .usageValue(scale(bucket.getUsageValue()))
                .costValue(scale(bucket.getCostValue()))
                .carbonValue(scale(bucket.getCarbonValue()))
                .peakValue(scale(bucket.getPeakValue()))
                .flatValue(scale(bucket.getFlatValue()))
                .valleyValue(scale(bucket.getValleyValue()))
                .qualityStatus(bucket.getQualityStatus())
                .build();
        row.setTenantId(bucket.getTenantId());
        row.setDeleted(false);
        return row;
    }

    private EnergyItemDayDO toItemDayDO(DimensionAggregateBucket bucket) {
        EnergyItemDayDO row = EnergyItemDayDO.builder()
                .siteId(bucket.getSiteId())
                .itemId(bucket.getDimensionId())
                .statDate(bucket.getStatDate())
                .energyType(bucket.getEnergyType())
                .unit(bucket.getUnit())
                .usageValue(scale(bucket.getUsageValue()))
                .costValue(scale(bucket.getCostValue()))
                .carbonValue(scale(bucket.getCarbonValue()))
                .peakValue(scale(bucket.getPeakValue()))
                .flatValue(scale(bucket.getFlatValue()))
                .valleyValue(scale(bucket.getValleyValue()))
                .qualityStatus(bucket.getQualityStatus())
                .build();
        row.setTenantId(bucket.getTenantId());
        row.setDeleted(false);
        return row;
    }

    private EnergySpaceMonthDO toSpaceMonthDO(MonthDimensionAggregateBucket bucket) {
        EnergySpaceMonthDO row = EnergySpaceMonthDO.builder()
                .siteId(bucket.getSiteId())
                .spaceId(bucket.getDimensionId())
                .statMonth(bucket.getStatMonth())
                .energyType(bucket.getEnergyType())
                .unit(bucket.getUnit())
                .usageValue(scale(bucket.getUsageValue()))
                .costValue(scale(bucket.getCostValue()))
                .carbonValue(scale(bucket.getCarbonValue()))
                .peakValue(scale(bucket.getPeakValue()))
                .flatValue(scale(bucket.getFlatValue()))
                .valleyValue(scale(bucket.getValleyValue()))
                .qualityStatus(bucket.getQualityStatus())
                .build();
        row.setTenantId(bucket.getTenantId());
        row.setDeleted(false);
        return row;
    }

    private EnergyItemMonthDO toItemMonthDO(MonthDimensionAggregateBucket bucket) {
        EnergyItemMonthDO row = EnergyItemMonthDO.builder()
                .siteId(bucket.getSiteId())
                .itemId(bucket.getDimensionId())
                .statMonth(bucket.getStatMonth())
                .energyType(bucket.getEnergyType())
                .unit(bucket.getUnit())
                .usageValue(scale(bucket.getUsageValue()))
                .costValue(scale(bucket.getCostValue()))
                .carbonValue(scale(bucket.getCarbonValue()))
                .peakValue(scale(bucket.getPeakValue()))
                .flatValue(scale(bucket.getFlatValue()))
                .valleyValue(scale(bucket.getValleyValue()))
                .qualityStatus(bucket.getQualityStatus())
                .build();
        row.setTenantId(bucket.getTenantId());
        row.setDeleted(false);
        return row;
    }

    private Map<Long, List<Long>> buildSpaceAncestorMap(Long siteId) {
        Map<Long, Long> parentMap = new LinkedHashMap<>();
        for (EnergySpaceDO item : spaceMapper.selectList(siteId, null, null)) {
            parentMap.put(item.getId(), item.getParentId());
        }
        return buildAncestorMap(parentMap);
    }

    private Map<Long, List<Long>> buildItemAncestorMap() {
        Map<Long, Long> parentMap = new LinkedHashMap<>();
        for (EnergyItemDO item : itemMapper.selectList((String) null, (String) null, (Integer) null)) {
            parentMap.put(item.getId(), item.getParentId());
        }
        return buildAncestorMap(parentMap);
    }

    private Map<Long, List<Long>> buildAncestorMap(Map<Long, Long> parentMap) {
        Map<Long, List<Long>> result = new LinkedHashMap<>();
        for (Long id : parentMap.keySet()) {
            resolveAncestorIds(id, parentMap, result);
        }
        return result;
    }

    private List<Long> resolveAncestorIds(Long currentId, Map<Long, Long> parentMap, Map<Long, List<Long>> cache) {
        if (currentId == null || currentId <= 0) {
            return List.of();
        }
        List<Long> cached = cache.get(currentId);
        if (cached != null) {
            return cached;
        }
        List<Long> result = new ArrayList<>();
        Set<Long> visited = new LinkedHashSet<>();
        Long cursor = currentId;
        while (cursor != null && cursor > 0 && visited.add(cursor)) {
            result.add(cursor);
            cursor = parentMap.get(cursor);
        }
        List<Long> immutable = List.copyOf(result);
        cache.put(currentId, immutable);
        return immutable;
    }

    private List<EnergyMeterDO> loadMeters(Long meterId) {
        if (meterId != null) {
            EnergyMeterDO meter = meterMapper.selectById(meterId);
            return meter != null ? List.of(meter) : List.of();
        }
        return meterMapper.selectList(EnergyMeterDO::getStatus, 1);
    }

    private Map<Long, EnergyMeterPointDO> loadPointMetaMap(List<EnergyPointDataDO> rawDataList) {
        List<Long> pointIds = rawDataList.stream()
                .map(EnergyPointDataDO::getPointId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (pointIds.isEmpty()) {
            return Map.of();
        }
        return meterPointMapper.selectBatchIds(pointIds).stream()
                .collect(LinkedHashMap::new, (map, point) -> map.put(point.getId(), point), Map::putAll);
    }

    private List<PointSeries> buildSeriesList(List<EnergyPointDataDO> rawDataList, Map<Long, EnergyMeterPointDO> pointMetaMap) {
        Map<Long, List<EnergyPointDataDO>> grouped = new LinkedHashMap<>();
        for (EnergyPointDataDO data : rawDataList) {
            if (data.getPointId() == null || data.getNormalizedValue() == null) {
                continue;
            }
            grouped.computeIfAbsent(data.getPointId(), key -> new ArrayList<>()).add(data);
        }
        List<PointSeries> seriesList = new ArrayList<>();
        grouped.forEach((pointId, samples) -> {
            EnergyMeterPointDO point = pointMetaMap.get(pointId);
            samples.sort(Comparator.comparing(EnergyPointDataDO::getSampleTime)
                    .thenComparing(EnergyPointDataDO::getId));
            seriesList.add(PointSeries.builder()
                    .pointId(pointId)
                    .metricCode(point != null ? point.getMetricCode() : samples.get(0).getMetricCode())
                    .pointRole(point != null ? point.getPointRole() : null)
                    .totalizer(point != null && Boolean.TRUE.equals(point.getIsTotalizer()))
                    .samples(samples.stream()
                            .map(sample -> new PointSample(sample.getSampleTime(), sample.getNormalizedValue()))
                            .filter(item -> item.getValue() != null && item.getSampleTime() != null)
                            .toList())
                    .values(samples.stream()
                            .map(EnergyPointDataDO::getNormalizedValue)
                            .filter(Objects::nonNull)
                            .toList())
                    .build());
        });
        return seriesList;
    }

    private PointSeries selectUsageSeries(EnergyMeterDO meter, List<PointSeries> seriesList) {
        if (isIntegralMode(meter)) {
            return seriesList.stream()
                    .min(Comparator.comparingInt(this::resolveIntegralPriority)
                            .thenComparing((PointSeries item) -> item.getValues().size(), Comparator.reverseOrder())
                            .thenComparing(PointSeries::getPointId))
                    .orElseThrow();
        }
        return seriesList.stream()
                .min(Comparator.comparingInt(this::resolveUsagePriority)
                        .thenComparing((PointSeries item) -> item.getValues().size(), Comparator.reverseOrder())
                        .thenComparing(PointSeries::getPointId))
                .orElseThrow();
    }

    private PointSeries selectStatSeries(EnergyMeterDO meter, List<PointSeries> seriesList, PointSeries usageSeries) {
        if (isIntegralMode(meter)) {
            return usageSeries;
        }
        return seriesList.stream()
                .min(Comparator.comparingInt(this::resolveStatPriority)
                        .thenComparing((PointSeries item) -> item.getValues().size(), Comparator.reverseOrder())
                        .thenComparing(PointSeries::getPointId))
                .orElse(usageSeries);
    }

    private UsageCalcResult calculateUsageValue(EnergyMeterDO meter, PointSeries usageSeries, PointSeries statSeries,
                                                LocalDateTime windowStart, LocalDateTime windowEnd) {
        if (isIntegralMode(meter)) {
            return calculateIntegralUsage(statSeries, windowStart, windowEnd);
        }
        List<BigDecimal> values = usageSeries.getValues();
        if (values.isEmpty()) {
            return UsageCalcResult.builder().usageValue(BigDecimal.ZERO).warn(true).build();
        }
        if (!isDeltaMode(meter, usageSeries)) {
            return UsageCalcResult.builder()
                    .usageValue(sum(values))
                    .warn(false)
                    .build();
        }
        return calculateDeltaUsage(values, meter);
    }

    private PointSeries prependDeltaBaseline(EnergyMeterDO meter, PointSeries usageSeries, LocalDateTime windowStart) {
        if (meter == null || usageSeries == null || windowStart == null || !isDeltaMode(meter, usageSeries)) {
            return usageSeries;
        }
        EnergyPointDataDO previous = pointDataMapper.selectLastByMeterIdAndPointIdBeforeTime(
                meter.getId(), usageSeries.getPointId(), windowStart);
        if (previous == null || previous.getSampleTime() == null || previous.getNormalizedValue() == null) {
            return usageSeries;
        }
        List<PointSample> samples = new ArrayList<>();
        samples.add(new PointSample(previous.getSampleTime(), previous.getNormalizedValue()));
        if (usageSeries.getSamples() != null) {
            samples.addAll(usageSeries.getSamples());
        }
        samples.sort(Comparator.comparing(PointSample::getSampleTime));
        List<BigDecimal> values = samples.stream()
                .map(PointSample::getValue)
                .filter(Objects::nonNull)
                .toList();
        return usageSeries.toBuilder()
                .samples(samples)
                .values(values)
                .build();
    }

    private UsageCalcResult calculateDeltaUsage(List<BigDecimal> values, EnergyMeterDO meter) {
        if (values.size() < 2) {
            return UsageCalcResult.builder()
                    .usageValue(BigDecimal.ZERO)
                    .warn(true)
                    .build();
        }
        BigDecimal rolloverMaxValue = meter != null ? meter.getRolloverMaxValue() : null;
        BigDecimal positiveJumpThreshold = resolvePositiveJumpThreshold(meter);
        BigDecimal delta = BigDecimal.ZERO;
        boolean warn = false;
        for (int i = 1; i < values.size(); i++) {
            BigDecimal previous = values.get(i - 1);
            BigDecimal current = values.get(i);
            BigDecimal difference = current.subtract(previous);
            if (difference.compareTo(BigDecimal.ZERO) >= 0) {
                delta = delta.add(difference);
                warn = warn || isAbnormalPositiveJump(difference, positiveJumpThreshold);
                continue;
            }
            if (isRollover(previous, current, rolloverMaxValue)) {
                BigDecimal rolloverDelta = rolloverMaxValue.subtract(previous).add(current);
                delta = delta.add(rolloverDelta);
                warn = warn || isAbnormalPositiveJump(rolloverDelta, positiveJumpThreshold);
                continue;
            }
            warn = true;
            if (current.compareTo(BigDecimal.ZERO) > 0) {
                delta = delta.add(current);
                warn = warn || isAbnormalPositiveJump(current, positiveJumpThreshold);
            }
        }
        warn = warn || isAbnormalPositiveJump(delta, positiveJumpThreshold);
        return UsageCalcResult.builder()
                .usageValue(delta)
                .warn(warn)
                .build();
    }

    private BigDecimal resolvePositiveJumpThreshold(EnergyMeterDO meter) {
        if (meter != null && meter.getHourlyUsageWarnThreshold() != null
                && meter.getHourlyUsageWarnThreshold().compareTo(BigDecimal.ZERO) > 0) {
            return meter.getHourlyUsageWarnThreshold();
        }
        if (meter != null && "water".equalsIgnoreCase(meter.getEnergyType())) {
            return positiveOrDefault(waterHourlyUsageWarnThreshold, FALLBACK_WATER_HOURLY_USAGE_WARN_THRESHOLD);
        }
        return positiveOrDefault(defaultHourlyUsageWarnThreshold, FALLBACK_HOURLY_USAGE_WARN_THRESHOLD);
    }

    private boolean isAbnormalPositiveJump(BigDecimal delta, BigDecimal threshold) {
        return delta != null
                && threshold != null
                && threshold.compareTo(BigDecimal.ZERO) > 0
                && delta.compareTo(threshold) > 0;
    }

    private BigDecimal positiveOrDefault(BigDecimal value, BigDecimal defaultValue) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0 ? value : defaultValue;
    }

    private UsageCalcResult calculateIntegralUsage(PointSeries series, LocalDateTime windowStart,
                                                   LocalDateTime windowEnd) {
        if (series == null || series.getSamples() == null || series.getSamples().size() < 2) {
            return UsageCalcResult.builder()
                    .usageValue(BigDecimal.ZERO)
                    .warn(true)
                    .build();
        }
        List<PointSample> timeline = new ArrayList<>();
        List<PointSample> samples = series.getSamples();
        PointSample first = samples.get(0);
        PointSample last = samples.get(samples.size() - 1);
        if (windowStart != null && first.getSampleTime().isAfter(windowStart)) {
            timeline.add(new PointSample(windowStart, first.getValue()));
        }
        timeline.addAll(samples);
        if (windowEnd != null && last.getSampleTime().isBefore(windowEnd)) {
            timeline.add(new PointSample(windowEnd, last.getValue()));
        }
        BigDecimal usage = BigDecimal.ZERO;
        for (int i = 1; i < timeline.size(); i++) {
            PointSample previous = timeline.get(i - 1);
            PointSample current = timeline.get(i);
            long durationMillis = Duration.between(previous.getSampleTime(), current.getSampleTime()).toMillis();
            if (durationMillis <= 0) {
                continue;
            }
            BigDecimal durationHours = BigDecimal.valueOf(durationMillis)
                    .divide(BigDecimal.valueOf(3_600_000L), 12, RoundingMode.HALF_UP);
            BigDecimal averageValue = previous.getValue().add(current.getValue())
                    .divide(BigDecimal.valueOf(2), 12, RoundingMode.HALF_UP);
            usage = usage.add(averageValue.multiply(durationHours));
        }
        return UsageCalcResult.builder()
                .usageValue(usage)
                .warn(false)
                .build();
    }

    private boolean isRollover(BigDecimal previous, BigDecimal current, BigDecimal rolloverMaxValue) {
        return previous != null
                && current != null
                && rolloverMaxValue != null
                && rolloverMaxValue.compareTo(BigDecimal.ZERO) > 0
                && previous.compareTo(BigDecimal.ZERO) >= 0
                && current.compareTo(BigDecimal.ZERO) >= 0
                && rolloverMaxValue.compareTo(previous) >= 0
                && rolloverMaxValue.compareTo(current) >= 0;
    }

    private boolean isIntegralMode(EnergyMeterDO meter) {
        return meter != null && "integral".equalsIgnoreCase(meter.getCalcMode());
    }

    private boolean isDeltaMode(EnergyMeterDO meter, PointSeries usageSeries) {
        return usageSeries.isTotalizer() || (meter != null && "delta".equalsIgnoreCase(meter.getCalcMode()));
    }

    private int resolveUsagePriority(PointSeries series) {
        if (series.isTotalizer()) {
            return 0;
        }
        if ("totalizer".equalsIgnoreCase(series.getPointRole())) {
            return 1;
        }
        String metricCode = series.getMetricCode() == null ? "" : series.getMetricCode().toLowerCase();
        if (metricCode.contains("total") || metricCode.contains("energy")) {
            return 2;
        }
        if ("instant".equalsIgnoreCase(series.getPointRole())) {
            return 4;
        }
        return 3;
    }

    private int resolveIntegralPriority(PointSeries series) {
        if ("instant".equalsIgnoreCase(series.getPointRole())) {
            return 0;
        }
        String metricCode = series.getMetricCode() == null ? "" : series.getMetricCode().toLowerCase();
        if (metricCode.contains("power") || metricCode.contains("flow") || metricCode.contains("rate")) {
            return 1;
        }
        if (!series.isTotalizer()) {
            return 2;
        }
        return 3;
    }

    private int resolveStatPriority(PointSeries series) {
        if ("instant".equalsIgnoreCase(series.getPointRole())) {
            return 0;
        }
        if (!series.isTotalizer()) {
            return 1;
        }
        return 2;
    }

    private BigDecimal calculateAverage(Collection<BigDecimal> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }
        return sum(values).divide(BigDecimal.valueOf(values.size()), 8, RoundingMode.HALF_UP);
    }

    private BigDecimal sum(Collection<BigDecimal> values) {
        if (values == null || values.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return values.stream()
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal scale(BigDecimal value) {
        return value != null ? value.setScale(8, RoundingMode.HALF_UP) : null;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AggregateRebuildResult {

        private LocalDate startDate;
        private LocalDate endDate;
        private Integer metersProcessed;
        @Builder.Default
        private Integer hourRefreshCount = 0;
        @Builder.Default
        private Integer dayRefreshCount = 0;
        @Builder.Default
        private Integer monthRefreshCount = 0;
        @Builder.Default
        private Integer spaceDayRefreshCount = 0;
        @Builder.Default
        private Integer itemDayRefreshCount = 0;
        @Builder.Default
        private Integer spaceMonthRefreshCount = 0;
        @Builder.Default
        private Integer itemMonthRefreshCount = 0;
    }

    @Data
    @Builder(toBuilder = true)
    private static class PointSeries {

        private Long pointId;
        private String metricCode;
        private String pointRole;
        private boolean totalizer;
        private List<PointSample> samples;
        private List<BigDecimal> values;

        private BigDecimal firstValue() {
            return values != null && !values.isEmpty() ? values.get(0) : null;
        }

        private BigDecimal lastValue() {
            return values != null && !values.isEmpty() ? values.get(values.size() - 1) : null;
        }
    }

    @Data
    @AllArgsConstructor
    private static class PointSample {

        private LocalDateTime sampleTime;
        private BigDecimal value;
    }

    @Data
    @Builder
    private static class UsageCalcResult {

        private BigDecimal usageValue;
        private boolean warn;
    }

    @Data
    @AllArgsConstructor
    private static class SiteDateKey {

        private Long siteId;
        private LocalDate statDate;
    }

    @Data
    @AllArgsConstructor
    private static class MeterMonthKey {

        private Long meterId;
        private LocalDate statMonth;
    }

    @Data
    @AllArgsConstructor
    private static class SiteMonthKey {

        private Long siteId;
        private LocalDate statMonth;
    }

    @Data
    @AllArgsConstructor
    private static class DimensionAggregateKey {

        private Long tenantId;
        private Long siteId;
        private Long dimensionId;
        private LocalDate statDate;
        private String energyType;
    }

    @Data
    @Builder
    private static class DimensionAggregateBucket {

        private Long tenantId;
        private Long siteId;
        private Long dimensionId;
        private LocalDate statDate;
        private String energyType;
        private String unit;
        private BigDecimal usageValue;
        private BigDecimal costValue;
        private BigDecimal carbonValue;
        private BigDecimal peakValue;
        private BigDecimal flatValue;
        private BigDecimal valleyValue;
        private Integer qualityStatus;
    }

    @Data
    @AllArgsConstructor
    private static class MonthDimensionAggregateKey {

        private Long tenantId;
        private Long siteId;
        private Long dimensionId;
        private LocalDate statMonth;
        private String energyType;
    }

    @Data
    @Builder
    private static class MonthDimensionAggregateBucket {

        private Long tenantId;
        private Long siteId;
        private Long dimensionId;
        private LocalDate statMonth;
        private String energyType;
        private String unit;
        private BigDecimal usageValue;
        private BigDecimal costValue;
        private BigDecimal carbonValue;
        private BigDecimal peakValue;
        private BigDecimal flatValue;
        private BigDecimal valleyValue;
        private Integer qualityStatus;
    }
}
