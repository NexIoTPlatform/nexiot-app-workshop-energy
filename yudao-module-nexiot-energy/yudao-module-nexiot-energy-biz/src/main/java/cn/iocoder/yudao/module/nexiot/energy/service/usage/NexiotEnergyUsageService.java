package cn.iocoder.yudao.module.nexiot.energy.service.usage;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_USAGE_RANGE_INVALID;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageBreakdownRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageRangeReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageCompareRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageRankingReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageRankingRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageSpaceTreeRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageSummaryRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.usage.vo.EnergyUsageTrendRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.site.EnergySiteMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.usage.EnergyUsageMapper;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyUsageService {

    private static final String RANGE_YESTERDAY = "yesterday";
    private static final String RANGE_TODAY = "today";
    private static final String RANGE_DAY = "day";
    private static final String RANGE_LAST_7 = "last7";
    private static final String RANGE_LAST_30 = "last30";
    private static final String RANGE_THIS_MONTH = "thisMonth";
    private static final String RANGE_THIS_YEAR = "thisYear";
    private static final String RANGE_CUSTOM = "custom";
    private static final int DEFAULT_RANKING_LIMIT = 10;
    private static final int MAX_RANKING_LIMIT = 100;

    @Resource
    private EnergySpaceMapper spaceMapper;
    @Resource
    private EnergySiteMapper siteMapper;
    @Resource
    private EnergyUsageMapper usageMapper;

    public List<EnergyUsageSpaceTreeRespVO> getSpaceTree(Long siteId, String energyType) {
        List<EnergySpaceDO> spaces = spaceMapper.selectList(siteId, null, 1);
        if (spaces.isEmpty()) {
            return List.of();
        }
        Map<Long, Long> meterCountMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.SpaceMeterCountDTO item : usageMapper.selectSpaceMeterCounts(siteId)) {
            meterCountMap.put(item.getSpaceId(), defaultLong(item.getMeterCount()));
        }
        List<EnergyUsageSpaceTreeRespVO> nodes = spaces.stream()
                .map(space -> convertSpaceNode(space, meterCountMap.get(space.getId())))
                .toList();
        return buildTree(nodes);
    }

    public EnergyUsageSummaryRespVO getSummary(EnergyUsageRangeReqVO reqVO) {
        DateRange range = resolveRange(reqVO);
        List<Long> spaceIds = normalizeSpaceIds(reqVO.getSiteId(), reqVO.getSpaceIds(), reqVO.getSpaceId());
        String energyType = normalize(reqVO.getEnergyType());
        boolean allEnergy = energyType == null;
        EnergyUsageMapper.UsageSummaryDTO summary = usageMapper.selectSpaceSummary(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, energyType,
                range.startDate(), range.endDate());
        long expectedDays = expectedDays(range);

        EnergyUsageSummaryRespVO respVO = new EnergyUsageSummaryRespVO();
        respVO.setSiteId(reqVO.getSiteId());
        respVO.setSpaceId(reqVO.getSpaceId());
        respVO.setEnergyType(allEnergy ? "all" : energyType);
        respVO.setRangeType(range.rangeType());
        respVO.setStartDate(range.startDate());
        respVO.setEndDate(range.endDate());
        respVO.setUsageValueMixed(allEnergy);
        respVO.setSummaryMode(allEnergy ? "by_energy_type" : "single");
        if (summary != null) {
            respVO.setUnit(summary.getUnit());
            respVO.setUsageValue(scale(summary.getUsageValue()));
            respVO.setCostValue(scale(summary.getCostValue()));
            respVO.setCarbonValue(scale(summary.getCarbonValue()));
            respVO.setPeakValue(scale(summary.getPeakValue()));
            respVO.setFlatValue(scale(summary.getFlatValue()));
            respVO.setValleyValue(scale(summary.getValleyValue()));
            respVO.setDataDayCount(defaultLong(summary.getDataDayCount()));
            respVO.setWarnRowCount(defaultLong(summary.getWarnRowCount()));
        } else {
            respVO.setUsageValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
            respVO.setCostValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
            respVO.setCarbonValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
            respVO.setPeakValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
            respVO.setFlatValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
            respVO.setValleyValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
            respVO.setDataDayCount(0L);
            respVO.setWarnRowCount(0L);
        }
        if (allEnergy) {
            respVO.setUnit(null);
            respVO.setUsageValue(null);
            respVO.setPeakValue(null);
            respVO.setFlatValue(null);
            respVO.setValleyValue(null);
            respVO.setEnergyBreakdowns(buildSummaryBreakdowns(reqVO, range, spaceIds, expectedDays));
        }
        respVO.setMissingDayCount(Math.max(expectedDays - defaultLong(respVO.getDataDayCount()), 0L));
        respVO.setDataCoverageRate(calculateCoverageRate(respVO.getDataDayCount(), expectedDays));
        respVO.setSpaceCount(resolveScopedSpaceCount(reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds));
        respVO.setMeterCount(defaultLong(usageMapper.selectMeterCount(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, energyType)));
        respVO.setPointCount(defaultLong(usageMapper.selectPointCount(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, energyType)));
        return respVO;
    }

    public List<EnergyUsageTrendRespVO> getTrend(EnergyUsageRangeReqVO reqVO) {
        DateRange range = resolveRange(reqVO);
        List<Long> spaceIds = normalizeSpaceIds(reqVO.getSiteId(), reqVO.getSpaceIds(), reqVO.getSpaceId());
        if (isHourlyTrendRange(range.rangeType())) {
            if (normalize(reqVO.getEnergyType()) == null) {
                return buildHourlyTrendRowsByEnergyType(reqVO, range, spaceIds);
            }
            return buildHourlyTrendRows(reqVO, range, spaceIds);
        }
        if (normalize(reqVO.getEnergyType()) == null) {
            return buildDailyTrendRowsByEnergyType(reqVO, range, spaceIds);
        }
        return buildDailyTrendRows(reqVO, range, spaceIds);
    }

    private List<EnergyUsageTrendRespVO> buildDailyTrendRows(EnergyUsageRangeReqVO reqVO, DateRange range,
                                                             List<Long> spaceIds) {
        Map<LocalDate, EnergyUsageMapper.UsageTrendDTO> trendMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.UsageTrendDTO item : usageMapper.selectSpaceTrend(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, normalize(reqVO.getEnergyType()),
                range.startDate(), range.endDate())) {
            trendMap.put(item.getStatDate(), item);
        }

        List<EnergyUsageTrendRespVO> result = new ArrayList<>();
        for (LocalDate date = range.startDate(); !date.isAfter(range.endDate()); date = date.plusDays(1)) {
            EnergyUsageMapper.UsageTrendDTO item = trendMap.get(date);
            EnergyUsageTrendRespVO vo = new EnergyUsageTrendRespVO();
            vo.setStatDate(date);
            vo.setStatLabel(date.toString());
            vo.setGranularity("day");
            vo.setUsageValue(scale(item != null ? item.getUsageValue() : BigDecimal.ZERO));
            vo.setCostValue(scale(item != null ? item.getCostValue() : BigDecimal.ZERO));
            vo.setCarbonValue(scale(item != null ? item.getCarbonValue() : BigDecimal.ZERO));
            result.add(vo);
        }
        return result;
    }

    private List<EnergyUsageTrendRespVO> buildDailyTrendRowsByEnergyType(EnergyUsageRangeReqVO reqVO, DateRange range,
                                                                         List<Long> spaceIds) {
        Map<LocalDate, EnergyUsageMapper.UsageTrendDTO> trendMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.UsageTrendDTO item : usageMapper.selectSpaceTrend(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, null,
                range.startDate(), range.endDate())) {
            trendMap.put(item.getStatDate(), item);
        }
        Map<LocalDate, List<EnergyUsageBreakdownRespVO>> breakdownMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.UsageTrendDTO item : usageMapper.selectSpaceTrendByEnergyType(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, range.startDate(), range.endDate())) {
            breakdownMap.computeIfAbsent(item.getStatDate(), key -> new ArrayList<>())
                    .add(convertTrendBreakdown(item));
        }

        List<EnergyUsageTrendRespVO> result = new ArrayList<>();
        for (LocalDate date = range.startDate(); !date.isAfter(range.endDate()); date = date.plusDays(1)) {
            EnergyUsageMapper.UsageTrendDTO item = trendMap.get(date);
            EnergyUsageTrendRespVO vo = new EnergyUsageTrendRespVO();
            vo.setStatDate(date);
            vo.setStatLabel(date.toString());
            vo.setGranularity("day");
            vo.setUsageValue(null);
            vo.setUsageValueMixed(true);
            vo.setCostValue(scale(item != null ? item.getCostValue() : BigDecimal.ZERO));
            vo.setCarbonValue(scale(item != null ? item.getCarbonValue() : BigDecimal.ZERO));
            vo.setEnergyBreakdowns(breakdownMap.getOrDefault(date, List.of()));
            result.add(vo);
        }
        return result;
    }

    private List<EnergyUsageTrendRespVO> buildHourlyTrendRows(EnergyUsageRangeReqVO reqVO, DateRange range,
                                                              List<Long> spaceIds) {
        LocalDateTime startTime = range.startDate().atStartOfDay();
        LocalDateTime endTime = range.endDate().plusDays(1).atStartOfDay();
        Map<LocalDateTime, EnergyUsageMapper.UsageHourTrendDTO> trendMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.UsageHourTrendDTO item : usageMapper.selectSpaceHourTrend(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, normalize(reqVO.getEnergyType()), startTime, endTime)) {
            trendMap.put(item.getStatTime(), item);
        }

        List<EnergyUsageTrendRespVO> result = new ArrayList<>();
        for (LocalDateTime time = startTime; time.isBefore(endTime); time = time.plusHours(1)) {
            EnergyUsageMapper.UsageHourTrendDTO item = trendMap.get(time);
            EnergyUsageTrendRespVO vo = new EnergyUsageTrendRespVO();
            vo.setStatDate(time.toLocalDate());
            vo.setStatTime(time);
            vo.setStatHour(time.getHour());
            vo.setStatLabel(String.format("%02d:00", time.getHour()));
            vo.setGranularity("hour");
            vo.setUsageValue(scale(item != null ? item.getUsageValue() : BigDecimal.ZERO));
            vo.setCostValue(scale(item != null ? item.getCostValue() : BigDecimal.ZERO));
            vo.setCarbonValue(scale(item != null ? item.getCarbonValue() : BigDecimal.ZERO));
            result.add(vo);
        }
        return result;
    }

    private List<EnergyUsageTrendRespVO> buildHourlyTrendRowsByEnergyType(EnergyUsageRangeReqVO reqVO, DateRange range,
                                                                          List<Long> spaceIds) {
        LocalDateTime startTime = range.startDate().atStartOfDay();
        LocalDateTime endTime = range.endDate().plusDays(1).atStartOfDay();
        Map<LocalDateTime, EnergyUsageMapper.UsageHourTrendDTO> trendMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.UsageHourTrendDTO item : usageMapper.selectSpaceHourTrend(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, null, startTime, endTime)) {
            trendMap.put(item.getStatTime(), item);
        }
        Map<LocalDateTime, List<EnergyUsageBreakdownRespVO>> breakdownMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.UsageHourTrendDTO item : usageMapper.selectSpaceHourTrendByEnergyType(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, startTime, endTime)) {
            breakdownMap.computeIfAbsent(item.getStatTime(), key -> new ArrayList<>())
                    .add(convertHourTrendBreakdown(item));
        }

        List<EnergyUsageTrendRespVO> result = new ArrayList<>();
        for (LocalDateTime time = startTime; time.isBefore(endTime); time = time.plusHours(1)) {
            EnergyUsageMapper.UsageHourTrendDTO item = trendMap.get(time);
            EnergyUsageTrendRespVO vo = new EnergyUsageTrendRespVO();
            vo.setStatDate(time.toLocalDate());
            vo.setStatTime(time);
            vo.setStatHour(time.getHour());
            vo.setStatLabel(String.format("%02d:00", time.getHour()));
            vo.setGranularity("hour");
            vo.setUsageValue(null);
            vo.setUsageValueMixed(true);
            vo.setCostValue(scale(item != null ? item.getCostValue() : BigDecimal.ZERO));
            vo.setCarbonValue(scale(item != null ? item.getCarbonValue() : BigDecimal.ZERO));
            vo.setEnergyBreakdowns(breakdownMap.getOrDefault(time, List.of()));
            result.add(vo);
        }
        return result;
    }

    public List<EnergyUsageCompareRespVO> getCompare(EnergyUsageRangeReqVO reqVO) {
        List<Long> spaceIds = reqVO.getSpaceId() != null
                ? List.of(reqVO.getSpaceId())
                : normalizeSpaceIds(reqVO.getSiteId(), reqVO.getSpaceIds(), null);
        if (spaceIds.isEmpty()) {
            return List.of();
        }
        Map<Long, EnergySpaceDO> spaceMap = new LinkedHashMap<>();
        for (EnergySpaceDO space : spaceMapper.selectList(reqVO.getSiteId(), null, 1)) {
            if (spaceIds.contains(space.getId())) {
                spaceMap.put(space.getId(), space);
            }
        }
        boolean allEnergy = normalize(reqVO.getEnergyType()) == null;
        return spaceIds.stream()
                .map(spaceId -> buildCompareRow(reqVO, spaceId, spaceMap.get(spaceId)))
                .sorted(Comparator.comparing(allEnergy
                                ? EnergyUsageCompareRespVO::getCostValue
                                : EnergyUsageCompareRespVO::getUsageValue,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<EnergyUsageRankingRespVO> getRanking(EnergyUsageRankingReqVO reqVO) {
        DateRange range = resolveRange(reqVO);
        int limit = normalizeLimit(reqVO.getLimit());
        Long parentId = reqVO.getParentId() != null ? reqVO.getParentId() : 0L;
        String energyType = normalize(reqVO.getEnergyType());
        long expectedDays = expectedDays(range);
        if (energyType == null) {
            return buildAllEnergyRankingRows(reqVO, range, parentId, limit, expectedDays);
        }
        List<EnergyUsageMapper.UsageRankingDTO> rows = usageMapper.selectSpaceRanking(
                reqVO.getSiteId(), parentId, normalize(reqVO.getSpaceType()),
                energyType, range.startDate(), range.endDate(), limit);
        List<EnergyUsageRankingRespVO> result = new ArrayList<>(rows.size());
        for (int i = 0; i < rows.size(); i++) {
            result.add(convertRanking(rows.get(i), i + 1, expectedDays));
        }
        return result;
    }

    private List<EnergyUsageRankingRespVO> buildAllEnergyRankingRows(EnergyUsageRankingReqVO reqVO, DateRange range,
                                                                     Long parentId, int limit, long expectedDays) {
        Map<Long, EnergyUsageRankingRespVO> rankingMap = new LinkedHashMap<>();
        for (EnergyUsageMapper.UsageRankingDTO item : usageMapper.selectSpaceRankingByEnergyType(
                reqVO.getSiteId(), parentId, normalize(reqVO.getSpaceType()), range.startDate(), range.endDate())) {
            EnergyUsageRankingRespVO row = rankingMap.computeIfAbsent(item.getSpaceId(), key -> {
                EnergyUsageRankingRespVO created = new EnergyUsageRankingRespVO();
                created.setSiteId(item.getSiteId());
                created.setSpaceId(item.getSpaceId());
                created.setParentId(item.getParentId());
                created.setSpaceType(normalizeSpaceType(item.getSpaceType()));
                created.setSpaceCode(item.getSpaceCode());
                created.setSpaceName(item.getSpaceName());
                created.setEnergyType("all");
                created.setUnit(null);
                created.setUsageValue(null);
                created.setUsageValueMixed(true);
                created.setCostValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
                created.setCarbonValue(BigDecimal.ZERO.setScale(8, RoundingMode.HALF_UP));
                created.setMeterCount(0L);
                created.setDataDayCount(0L);
                created.setWarnRowCount(0L);
                created.setQualityStatus(0);
                created.setEnergyBreakdowns(new ArrayList<>());
                return created;
            });
            row.setCostValue(scale(row.getCostValue().add(defaultZero(item.getCostValue()))));
            row.setCarbonValue(scale(row.getCarbonValue().add(defaultZero(item.getCarbonValue()))));
            row.setMeterCount(defaultLong(row.getMeterCount()) + defaultLong(item.getMeterCount()));
            row.setDataDayCount(Math.max(defaultLong(row.getDataDayCount()), defaultLong(item.getDataDayCount())));
            row.setWarnRowCount(defaultLong(row.getWarnRowCount()) + defaultLong(item.getWarnRowCount()));
            row.setQualityStatus(defaultLong(row.getWarnRowCount()) > 0 ? 1 : 0);
            row.getEnergyBreakdowns().add(convertRankingBreakdown(item, expectedDays));
        }
        List<EnergyUsageRankingRespVO> result = rankingMap.values().stream()
                .peek(row -> row.setMissingDayCount(Math.max(expectedDays - defaultLong(row.getDataDayCount()), 0L)))
                .sorted(Comparator.comparing(EnergyUsageRankingRespVO::getCostValue,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(limit)
                .toList();
        for (int i = 0; i < result.size(); i++) {
            result.get(i).setRank(i + 1);
        }
        return result;
    }

    private EnergyUsageCompareRespVO buildCompareRow(EnergyUsageRangeReqVO sourceReqVO,
                                                     Long spaceId,
                                                     EnergySpaceDO space) {
        EnergyUsageRangeReqVO query = new EnergyUsageRangeReqVO();
        query.setSiteId(sourceReqVO.getSiteId());
        query.setSpaceId(spaceId);
        query.setEnergyType(sourceReqVO.getEnergyType());
        query.setRangeType(sourceReqVO.getRangeType());
        query.setDate(sourceReqVO.getDate());
        query.setStartDate(sourceReqVO.getStartDate());
        query.setEndDate(sourceReqVO.getEndDate());
        EnergyUsageSummaryRespVO summary = getSummary(query);
        EnergyUsageCompareRespVO row = new EnergyUsageCompareRespVO();
        row.setSiteId(summary.getSiteId());
        row.setSpaceId(summary.getSpaceId());
        row.setEnergyType(summary.getEnergyType());
        row.setRangeType(summary.getRangeType());
        row.setStartDate(summary.getStartDate());
        row.setEndDate(summary.getEndDate());
        row.setUnit(summary.getUnit());
        row.setUsageValue(summary.getUsageValue());
        row.setCostValue(summary.getCostValue());
        row.setCarbonValue(summary.getCarbonValue());
        row.setPeakValue(summary.getPeakValue());
        row.setFlatValue(summary.getFlatValue());
        row.setValleyValue(summary.getValleyValue());
        row.setDataDayCount(summary.getDataDayCount());
        row.setMissingDayCount(summary.getMissingDayCount());
        row.setWarnRowCount(summary.getWarnRowCount());
        row.setMeterCount(summary.getMeterCount());
        row.setPointCount(summary.getPointCount());
        row.setSpaceCount(summary.getSpaceCount());
        row.setUsageValueMixed(summary.getUsageValueMixed());
        row.setSummaryMode(summary.getSummaryMode());
        row.setDataCoverageRate(summary.getDataCoverageRate());
        row.setEnergyBreakdowns(summary.getEnergyBreakdowns());
        row.setSpaceName(space != null ? space.getName() : String.valueOf(spaceId));
        row.setSpaceType(space != null ? normalizeSpaceType(space.getSpaceType()) : null);
        return row;
    }

    private EnergyUsageSpaceTreeRespVO convertSpaceNode(EnergySpaceDO space, Long meterCount) {
        EnergyUsageSpaceTreeRespVO vo = new EnergyUsageSpaceTreeRespVO();
        vo.setId(space.getId());
        vo.setNodeKey("SPACE:" + space.getId());
        vo.setSiteId(space.getSiteId());
        vo.setParentId(space.getParentId());
        vo.setSpaceType(normalizeSpaceType(space.getSpaceType()));
        vo.setCode(space.getCode());
        vo.setName(space.getName());
        vo.setPath(space.getPath());
        vo.setSort(space.getSort());
        vo.setStatus(space.getStatus());
        vo.setMeterCount(defaultLong(meterCount));
        return vo;
    }

    private List<EnergyUsageSpaceTreeRespVO> buildTree(List<EnergyUsageSpaceTreeRespVO> nodes) {
        Map<Long, EnergyUsageSpaceTreeRespVO> nodeMap = new LinkedHashMap<>();
        for (EnergyUsageSpaceTreeRespVO node : nodes) {
            nodeMap.put(node.getId(), node);
        }
        List<EnergyUsageSpaceTreeRespVO> roots = new ArrayList<>();
        for (EnergyUsageSpaceTreeRespVO node : nodes) {
            EnergyUsageSpaceTreeRespVO parent = nodeMap.get(node.getParentId());
            if (parent == null || Objects.equals(node.getParentId(), 0L)) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        }
        sortTree(roots);
        return roots;
    }

    private void sortTree(List<EnergyUsageSpaceTreeRespVO> nodes) {
        nodes.sort(Comparator.comparing(EnergyUsageSpaceTreeRespVO::getSort,
                        Comparator.nullsLast(Integer::compareTo))
                .thenComparing(EnergyUsageSpaceTreeRespVO::getId));
        for (EnergyUsageSpaceTreeRespVO node : nodes) {
            sortTree(node.getChildren());
        }
    }

    private EnergyUsageRankingRespVO convertRanking(EnergyUsageMapper.UsageRankingDTO item, int rank, long expectedDays) {
        EnergyUsageRankingRespVO vo = new EnergyUsageRankingRespVO();
        vo.setRank(rank);
        vo.setSiteId(item.getSiteId());
        vo.setSpaceId(item.getSpaceId());
        vo.setParentId(item.getParentId());
        vo.setSpaceType(normalizeSpaceType(item.getSpaceType()));
        vo.setSpaceCode(item.getSpaceCode());
        vo.setSpaceName(item.getSpaceName());
        vo.setEnergyType(item.getEnergyType());
        vo.setUnit(item.getUnit());
        vo.setUsageValue(scale(item.getUsageValue()));
        vo.setCostValue(scale(item.getCostValue()));
        vo.setCarbonValue(scale(item.getCarbonValue()));
        vo.setMeterCount(defaultLong(item.getMeterCount()));
        vo.setUsageValueMixed(false);
        vo.setDataDayCount(defaultLong(item.getDataDayCount()));
        vo.setMissingDayCount(Math.max(expectedDays - defaultLong(item.getDataDayCount()), 0L));
        vo.setWarnRowCount(defaultLong(item.getWarnRowCount()));
        vo.setQualityStatus(defaultLong(item.getWarnRowCount()) > 0 ? 1 : 0);
        return vo;
    }

    private long expectedDays(DateRange range) {
        return ChronoUnit.DAYS.between(range.startDate(), range.endDate()) + 1;
    }

    private List<EnergyUsageBreakdownRespVO> buildSummaryBreakdowns(EnergyUsageRangeReqVO reqVO, DateRange range,
                                                                    List<Long> spaceIds, long expectedDays) {
        List<EnergyUsageMapper.UsageSummaryDTO> rows = usageMapper.selectSpaceSummaryByEnergyType(
                reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, range.startDate(), range.endDate());
        List<EnergyUsageBreakdownRespVO> result = new ArrayList<>(rows.size());
        for (EnergyUsageMapper.UsageSummaryDTO item : rows) {
            EnergyUsageBreakdownRespVO vo = new EnergyUsageBreakdownRespVO();
            vo.setEnergyType(item.getEnergyType());
            vo.setUnit(item.getUnit());
            vo.setUsageValue(scale(item.getUsageValue()));
            vo.setCostValue(scale(item.getCostValue()));
            vo.setCarbonValue(scale(item.getCarbonValue()));
            vo.setPeakValue(scale(item.getPeakValue()));
            vo.setFlatValue(scale(item.getFlatValue()));
            vo.setValleyValue(scale(item.getValleyValue()));
            vo.setDataDayCount(defaultLong(item.getDataDayCount()));
            vo.setMissingDayCount(Math.max(expectedDays - defaultLong(item.getDataDayCount()), 0L));
            vo.setWarnRowCount(defaultLong(item.getWarnRowCount()));
            vo.setMeterCount(defaultLong(usageMapper.selectMeterCount(
                    reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, item.getEnergyType())));
            vo.setPointCount(defaultLong(usageMapper.selectPointCount(
                    reqVO.getSiteId(), reqVO.getSpaceId(), spaceIds, item.getEnergyType())));
            result.add(vo);
        }
        return result;
    }

    private EnergyUsageBreakdownRespVO convertTrendBreakdown(EnergyUsageMapper.UsageTrendDTO item) {
        EnergyUsageBreakdownRespVO vo = new EnergyUsageBreakdownRespVO();
        vo.setEnergyType(item.getEnergyType());
        vo.setUnit(item.getUnit());
        vo.setUsageValue(scale(item.getUsageValue()));
        vo.setCostValue(scale(item.getCostValue()));
        vo.setCarbonValue(scale(item.getCarbonValue()));
        vo.setWarnRowCount(defaultLong(item.getWarnRowCount()));
        return vo;
    }

    private EnergyUsageBreakdownRespVO convertHourTrendBreakdown(EnergyUsageMapper.UsageHourTrendDTO item) {
        EnergyUsageBreakdownRespVO vo = new EnergyUsageBreakdownRespVO();
        vo.setEnergyType(item.getEnergyType());
        vo.setUnit(defaultUnit(item.getEnergyType()));
        vo.setUsageValue(scale(item.getUsageValue()));
        vo.setCostValue(scale(item.getCostValue()));
        vo.setCarbonValue(scale(item.getCarbonValue()));
        return vo;
    }

    private EnergyUsageBreakdownRespVO convertRankingBreakdown(EnergyUsageMapper.UsageRankingDTO item,
                                                              long expectedDays) {
        EnergyUsageBreakdownRespVO vo = new EnergyUsageBreakdownRespVO();
        vo.setEnergyType(item.getEnergyType());
        vo.setUnit(item.getUnit());
        vo.setUsageValue(scale(item.getUsageValue()));
        vo.setCostValue(scale(item.getCostValue()));
        vo.setCarbonValue(scale(item.getCarbonValue()));
        vo.setDataDayCount(defaultLong(item.getDataDayCount()));
        vo.setMissingDayCount(Math.max(expectedDays - defaultLong(item.getDataDayCount()), 0L));
        vo.setWarnRowCount(defaultLong(item.getWarnRowCount()));
        vo.setMeterCount(defaultLong(item.getMeterCount()));
        return vo;
    }

    private BigDecimal calculateCoverageRate(Long dataDayCount, long expectedDays) {
        if (expectedDays <= 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(defaultLong(dataDayCount))
                .divide(BigDecimal.valueOf(expectedDays), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private String defaultUnit(String energyType) {
        if ("electricity".equalsIgnoreCase(energyType)) {
            return "kWh";
        }
        if ("water".equalsIgnoreCase(energyType)) {
            return "m3";
        }
        return null;
    }

    private DateRange resolveRange(EnergyUsageRangeReqVO reqVO) {
        String rangeType = StrUtil.blankToDefault(normalize(reqVO.getRangeType()), RANGE_LAST_7);
        LocalDate baseDate = resolveBaseDate(reqVO);
        LocalDate startDate;
        LocalDate endDate;
        switch (rangeType) {
            case RANGE_TODAY -> {
                startDate = baseDate;
                endDate = baseDate;
            }
            case RANGE_YESTERDAY -> {
                startDate = baseDate.minusDays(1);
                endDate = startDate;
            }
            case RANGE_DAY -> {
                if (reqVO.getDate() == null) {
                    throw exception(ENERGY_USAGE_RANGE_INVALID);
                }
                startDate = baseDate;
                endDate = baseDate;
            }
            case RANGE_LAST_7 -> {
                endDate = baseDate;
                startDate = endDate.minusDays(6);
            }
            case RANGE_LAST_30 -> {
                endDate = baseDate;
                startDate = endDate.minusDays(29);
            }
            case RANGE_THIS_MONTH -> {
                startDate = baseDate.withDayOfMonth(1);
                endDate = baseDate;
            }
            case RANGE_THIS_YEAR -> {
                startDate = baseDate.withDayOfYear(1);
                endDate = baseDate;
            }
            case RANGE_CUSTOM -> {
                if (reqVO.getStartDate() == null || reqVO.getEndDate() == null) {
                    throw exception(ENERGY_USAGE_RANGE_INVALID);
                }
                startDate = reqVO.getStartDate();
                endDate = reqVO.getEndDate();
            }
            default -> throw exception(ENERGY_USAGE_RANGE_INVALID);
        }
        if (endDate.isBefore(startDate)) {
            LocalDate temp = startDate;
            startDate = endDate;
            endDate = temp;
        }
        return new DateRange(rangeType, startDate, endDate);
    }

    private LocalDate resolveBaseDate(EnergyUsageRangeReqVO reqVO) {
        if (reqVO.getDate() != null) {
            return reqVO.getDate();
        }
        return LocalDate.now(resolveSiteZoneId(reqVO.getSiteId()));
    }

    private ZoneId resolveSiteZoneId(Long siteId) {
        if (siteId == null) {
            return ZoneId.systemDefault();
        }
        EnergySiteDO site = siteMapper.selectById(siteId);
        if (site == null || StrUtil.isBlank(site.getTimezone())) {
            return ZoneId.systemDefault();
        }
        try {
            return ZoneId.of(site.getTimezone());
        } catch (Exception ignored) {
            return ZoneId.systemDefault();
        }
    }

    private int normalizeLimit(Integer limit) {
        if (limit == null) {
            return DEFAULT_RANKING_LIMIT;
        }
        return Math.min(Math.max(limit, 1), MAX_RANKING_LIMIT);
    }

    private boolean isHourlyTrendRange(String rangeType) {
        return RANGE_TODAY.equals(rangeType) || RANGE_YESTERDAY.equals(rangeType) || RANGE_DAY.equals(rangeType);
    }

    private List<Long> normalizeSpaceIds(Long siteId, List<Long> values, Long singleSpaceId) {
        if (singleSpaceId != null || values == null || values.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<Long> idSet = new LinkedHashSet<>();
        values.stream()
                .filter(Objects::nonNull)
                .filter(value -> value > 0)
                .forEach(idSet::add);
        List<Long> ids = new ArrayList<>(idSet);
        if (ids.size() <= 1) {
            return ids;
        }
        Map<Long, String> pathMap = new LinkedHashMap<>();
        for (EnergySpaceDO space : spaceMapper.selectList(siteId, null, 1)) {
            if (ids.contains(space.getId())) {
                pathMap.put(space.getId(), space.getPath());
            }
        }
        return ids.stream()
                .filter(id -> !hasSelectedAncestor(id, ids, pathMap))
                .toList();
    }

    private Long resolveScopedSpaceCount(Long siteId, Long spaceId, List<Long> spaceIds) {
        Long roomCount = usageMapper.selectRoomCount(siteId, spaceId, spaceIds);
        if (roomCount != null && roomCount > 0) {
            return roomCount;
        }
        if (spaceId != null) {
            return 1L;
        }
        if (spaceIds != null && !spaceIds.isEmpty()) {
            return (long) spaceIds.size();
        }
        return defaultLong(usageMapper.selectSpaceCount(siteId));
    }

    private boolean hasSelectedAncestor(Long id, List<Long> selectedIds, Map<Long, String> pathMap) {
        String path = pathMap.get(id);
        if (StrUtil.isBlank(path)) {
            return false;
        }
        for (Long selectedId : selectedIds) {
            if (Objects.equals(id, selectedId)) {
                continue;
            }
            String selectedPath = pathMap.get(selectedId);
            if (StrUtil.isNotBlank(selectedPath) && path.startsWith(selectedPath + "/")) {
                return true;
            }
        }
        return false;
    }

    private String normalizeSpaceType(String spaceType) {
        return normalize(spaceType) == null ? null : normalize(spaceType).toUpperCase();
    }

    private String normalize(String value) {
        String normalized = StrUtil.blankToDefault(StrUtil.trim(value), null);
        return "all".equalsIgnoreCase(normalized) ? null : normalized;
    }

    private Long defaultLong(Long value) {
        return value != null ? value : 0L;
    }

    private BigDecimal scale(BigDecimal value) {
        return (value != null ? value : BigDecimal.ZERO).setScale(8, RoundingMode.HALF_UP);
    }

    private record DateRange(String rangeType, LocalDate startDate, LocalDate endDate) {
    }
}
