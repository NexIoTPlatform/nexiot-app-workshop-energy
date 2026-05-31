package cn.iocoder.yudao.module.nexiot.energy.service.meter;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_CODE_DUPLICATE;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_FORMULA_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_FORMULA_RANGE_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_FORMULA_REQUIRED;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_FORMULA_SOURCE_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_HAS_POINTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_PARENT_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_READING_POINT_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_SPACE_SITE_MISMATCH;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_TREND_RANGE_INVALID;

import cn.hutool.core.util.StrUtil;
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
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterTrendReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterTrendRespVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.meter.EnergyMeterConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterHourDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterMonthDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.item.EnergyItemDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tsdb.EnergyPointDataDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterHourMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.item.EnergyItemMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.site.EnergySiteMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tsdb.EnergyPointDataMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.aggregate.NexiotEnergyAggregateService;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import cn.iocoder.yudao.module.nexiot.energy.service.util.NexiotEnergyCodeUtils;
import cn.iocoder.yudao.module.nexiot.dal.dataobject.device.NexiotDeviceDO;
import cn.iocoder.yudao.module.nexiot.dal.mysql.device.NexiotDeviceMapper;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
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
public class NexiotEnergyMeterService {

    public static final String METER_ROLE_PHYSICAL = "physical";
    public static final String METER_ROLE_SUB = "sub";
    public static final String METER_ROLE_TOTAL = "total";
    public static final String METER_ROLE_VIRTUAL = "virtual";
    private static final int QUALITY_STATUS_OK = 0;
    private static final int QUALITY_STATUS_WARN = 1;
    private static final int MAX_FORMULA_PERIODS = 366;
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter HOUR_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:00");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Resource
    private EnergyMeterMapper meterMapper;
    @Resource
    private EnergyMeterHourMapper meterHourMapper;
    @Resource
    private EnergyMeterDayMapper meterDayMapper;
    @Resource
    private EnergyMeterMonthMapper meterMonthMapper;
    @Resource
    private EnergyPointDataMapper pointDataMapper;
    @Resource
    private EnergySiteMapper siteMapper;
    @Resource
    private EnergySpaceMapper spaceMapper;
    @Resource
    private EnergyItemMapper itemMapper;
    @Resource
    private EnergyMeterPointMapper meterPointMapper;
    @Resource
    private NexiotEnergySiteService siteService;
    @Resource
    private NexiotDeviceMapper nexiotDeviceMapper;
    @Resource
    private NexiotEnergyAggregateService aggregateService;

    public Long createMeter(EnergyMeterSaveReqVO createReqVO) {
        validateAssociations(createReqVO.getSiteId(), createReqVO.getSpaceId(), createReqVO.getItemId());
        createReqVO.setMeterCode(NexiotEnergyCodeUtils.ensureCode(createReqVO.getMeterCode(), "METER",
                createReqVO.getSiteId(), createReqVO.getSpaceId(), createReqVO.getEnergyType(), createReqVO.getMeterName()));
        validateMeterCodeUnique(null, createReqVO.getSiteId(), createReqVO.getMeterCode());
        validateParentMeter(null, createReqVO.getSiteId(), createReqVO.getEnergyType(), createReqVO.getParentMeterId());
        validateFormulaExpression(null, createReqVO.getSiteId(), createReqVO.getEnergyType(),
                createReqVO.getMeterRole(), createReqVO.getFormulaExpression());
        EnergyMeterDO meter = EnergyMeterConvert.INSTANCE.convert(createReqVO);
        fillDefaults(meter);
        meterMapper.insert(meter);
        return meter.getId();
    }

    public void updateMeter(EnergyMeterSaveReqVO updateReqVO) {
        EnergyMeterDO existing = validateMeterExists(updateReqVO.getId());
        validateAssociations(updateReqVO.getSiteId(), updateReqVO.getSpaceId(), updateReqVO.getItemId());
        updateReqVO.setMeterCode(StrUtil.blankToDefault(updateReqVO.getMeterCode(), existing.getMeterCode()));
        validateMeterCodeUnique(updateReqVO.getId(), updateReqVO.getSiteId(), updateReqVO.getMeterCode());
        validateParentMeter(updateReqVO.getId(), updateReqVO.getSiteId(), updateReqVO.getEnergyType(), updateReqVO.getParentMeterId());
        validateFormulaExpression(updateReqVO.getId(), updateReqVO.getSiteId(), updateReqVO.getEnergyType(),
                updateReqVO.getMeterRole(), updateReqVO.getFormulaExpression());
        EnergyMeterDO updateObj = EnergyMeterConvert.INSTANCE.convert(updateReqVO);
        fillDefaults(updateObj);
        meterMapper.updateById(updateObj);
    }

    public void deleteMeter(Long id) {
        validateMeterExists(id);
        if (meterPointMapper.selectCountByMeterId(id) > 0) {
            throw exception(ENERGY_METER_HAS_POINTS);
        }
        meterMapper.deleteById(id);
    }

    public EnergyMeterDO getMeter(Long id) {
        return validateMeterExists(id);
    }

    public PageResult<EnergyMeterDO> getMeterPage(EnergyMeterPageReqVO pageReqVO) {
        return meterMapper.selectPage(pageReqVO);
    }

    public List<EnergyMeterDO> getMeterSimpleList(Long siteId, Integer status) {
        return meterMapper.selectSimpleList(siteId, status);
    }

    public PageResult<EnergyMeterDetailRespVO> getMeterCardPage(EnergyMeterPageReqVO pageReqVO) {
        List<Long> spaceIds = resolveSpaceSubtreeIds(pageReqVO);
        PageResult<EnergyMeterDO> page = meterMapper.selectCardPage(pageReqVO, spaceIds);
        return new PageResult<>(page.getList().stream().map(this::buildMeterDetail).toList(), page.getTotal());
    }

    public EnergyMeterCardSummaryRespVO getMeterCardSummary(EnergyMeterPageReqVO pageReqVO) {
        List<Long> spaceIds = resolveSpaceSubtreeIds(pageReqVO);
        EnergyMeterMapper.CardSummaryDTO summary = meterMapper.selectCardSummary(pageReqVO, spaceIds);
        EnergyMeterCardSummaryRespVO respVO = new EnergyMeterCardSummaryRespVO();
        respVO.setTotalCount(defaultLong(summary != null ? summary.getTotalCount() : null));
        respVO.setEnabledCount(defaultLong(summary != null ? summary.getEnabledCount() : null));
        respVO.setElectricityCount(defaultLong(summary != null ? summary.getElectricityCount() : null));
        respVO.setWaterCount(defaultLong(summary != null ? summary.getWaterCount() : null));
        respVO.setMappedMeterCount(defaultLong(summary != null ? summary.getMappedMeterCount() : null));
        respVO.setReadingMeterCount(defaultLong(summary != null ? summary.getReadingMeterCount() : null));
        respVO.setDeviceCount(defaultLong(summary != null ? summary.getDeviceCount() : null));
        respVO.setOnlineDeviceCount(defaultLong(summary != null ? summary.getOnlineDeviceCount() : null));
        return respVO;
    }

    public EnergyMeterDetailRespVO getMeterDetail(Long id) {
        return buildMeterDetail(validateMeterExists(id));
    }

    public EnergyMeterTrendRespVO getMeterTrend(EnergyMeterTrendReqVO reqVO) {
        EnergyMeterDO meter = validateMeterExists(reqVO.getMeterId());
        String range = reqVO.getRange();
        if ("today".equals(range) || "yesterday".equals(range) || "day".equals(range)) {
            LocalDate date = resolveTrendDay(range, reqVO.getDate());
            return buildHourTrend(meter, range, date);
        }
        if ("last7".equals(range) || "last30".equals(range) || "thisMonth".equals(range)) {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = switch (range) {
                case "last7" -> endDate.minusDays(6);
                case "last30" -> endDate.minusDays(29);
                default -> endDate.withDayOfMonth(1);
            };
            return buildDayTrend(meter, range, startDate, endDate);
        }
        if ("thisYear".equals(range)) {
            LocalDate now = LocalDate.now();
            return buildMonthTrend(meter, range, now.withDayOfYear(1), now.withDayOfMonth(1));
        }
        throw exception(ENERGY_METER_TREND_RANGE_INVALID);
    }

    @Transactional(rollbackFor = Exception.class)
    public EnergyMeterReadingCorrectionRespVO correctMeterReading(EnergyMeterReadingCorrectionReqVO reqVO) {
        EnergyMeterDO meter = validateMeterExists(reqVO.getMeterId());
        EnergyMeterPointDO point = resolveTotalizerPoint(meter.getId(), reqVO.getPointId(), reqVO.getMetricCode());
        LocalDateTime sampleTime = reqVO.getSampleTime() != null ? reqVO.getSampleTime() : LocalDateTime.now();
        EnergySiteDO site = siteMapper.selectById(meter.getSiteId());
        ZoneTime zoneTime = resolveZoneTime(sampleTime, site);
        String sourceType = "initialize".equals(reqVO.getCorrectionType())
                ? "manual_initialize" : "manual_correction";

        EnergyPointDataDO data = EnergyPointDataDO.builder()
                .siteId(meter.getSiteId())
                .meterId(meter.getId())
                .pointId(point.getId())
                .configId(point.getConfigId())
                .productKey(point.getProductKey())
                .deviceId(point.getDeviceId())
                .propertyCode(point.getPropertyCode())
                .metricCode(point.getMetricCode())
                .sampleTime(sampleTime)
                .sampleTimeUtc(zoneTime.getSampleTimeUtc())
                .utcOffsetMinutes(zoneTime.getUtcOffsetMinutes())
                .rawValue(scale(reqVO.getReadingValue()))
                .normalizedValue(scale(reqVO.getReadingValue()))
                .qualityStatus(QUALITY_STATUS_OK)
                .sourceType(sourceType)
                .sourceTraceId("meter:" + meter.getId() + ":point:" + point.getId() + ":" + sampleTime)
                .extraJson(buildReadingCorrectionExtraJson(reqVO))
                .build();
        data.setTenantId(meter.getTenantId());
        pointDataMapper.insert(data);
        aggregateService.refreshBySample(meter.getId(), sampleTime);

        EnergyMeterReadingCorrectionRespVO respVO = new EnergyMeterReadingCorrectionRespVO();
        respVO.setPointDataId(data.getId());
        respVO.setMeterId(meter.getId());
        respVO.setPointId(point.getId());
        respVO.setMetricCode(point.getMetricCode());
        respVO.setReadingValue(scale(reqVO.getReadingValue()));
        respVO.setSampleTime(sampleTime);
        respVO.setSampleTimeUtc(zoneTime.getSampleTimeUtc());
        respVO.setUtcOffsetMinutes(zoneTime.getUtcOffsetMinutes());
        respVO.setSourceType(sourceType);
        respVO.setAggregationRefreshed(true);
        respVO.setAggregationRefreshHint("已刷新该表计小时、日、月及空间/分项聚合");
        return respVO;
    }

    public EnergyMeterBalanceRespVO getMeterBalance(EnergyMeterBalanceReqVO reqVO) {
        EnergyMeterDO parentMeter = validateMeterExists(reqVO.getParentMeterId());
        if (reqVO.getSiteId() != null && !Objects.equals(reqVO.getSiteId(), parentMeter.getSiteId())) {
            throw exception(ENERGY_METER_PARENT_INVALID);
        }
        String statGranularity = reqVO.getStatGranularity();
        if (!"day".equals(statGranularity) && !"month".equals(statGranularity)) {
            throw exception(ENERGY_METER_PARENT_INVALID);
        }
        LocalDate startDate = normalizePeriod(statGranularity, reqVO.getStartDate());
        LocalDate endDate = normalizePeriod(statGranularity, reqVO.getEndDate());
        if (endDate.isBefore(startDate)) {
            LocalDate temp = startDate;
            startDate = endDate;
            endDate = temp;
        }
        List<EnergyMeterDO> subMeters = meterMapper.selectListByParentMeterId(parentMeter.getId(), 1);
        String energyType = reqVO.getEnergyType() != null ? reqVO.getEnergyType() : parentMeter.getEnergyType();
        Map<LocalDate, BigDecimal> totalUsageMap = loadUsageMap(parentMeter.getId(), statGranularity, startDate, endDate);
        Map<LocalDate, BigDecimal> subUsageMap = new LinkedHashMap<>();
        for (EnergyMeterDO subMeter : subMeters) {
            if (energyType != null && subMeter.getEnergyType() != null && !energyType.equals(subMeter.getEnergyType())) {
                continue;
            }
            loadUsageMap(subMeter.getId(), statGranularity, startDate, endDate)
                    .forEach((period, usage) -> subUsageMap.merge(period, defaultZero(usage), BigDecimal::add));
        }
        List<EnergyMeterBalanceRespVO.Row> rows = new ArrayList<>();
        BigDecimal totalUsage = BigDecimal.ZERO;
        BigDecimal subUsage = BigDecimal.ZERO;
        for (LocalDate period = startDate; !period.isAfter(endDate); period = nextPeriod(period, statGranularity)) {
            BigDecimal periodTotal = defaultZero(totalUsageMap.get(period));
            BigDecimal periodSub = defaultZero(subUsageMap.get(period));
            totalUsage = totalUsage.add(periodTotal);
            subUsage = subUsage.add(periodSub);
            EnergyMeterBalanceRespVO.Row row = buildBalanceRow(period, periodTotal, periodSub,
                    parentMeter.getLossRateWarnThreshold());
            rows.add(row);
        }
        EnergyMeterBalanceRespVO respVO = new EnergyMeterBalanceRespVO();
        respVO.setParentMeterId(parentMeter.getId());
        respVO.setParentMeterName(parentMeter.getMeterName());
        respVO.setStatGranularity(statGranularity);
        respVO.setStartDate(startDate);
        respVO.setEndDate(endDate);
        respVO.setEnergyType(energyType);
        respVO.setUnit(parentMeter.getUnit());
        respVO.setTotalUsage(scale(totalUsage));
        respVO.setSubUsage(scale(subUsage));
        BigDecimal lossValue = totalUsage.subtract(subUsage);
        respVO.setLossValue(scale(lossValue));
        respVO.setLossRate(calculateLossRate(lossValue, totalUsage));
        respVO.setWarnThreshold(parentMeter.getLossRateWarnThreshold());
        respVO.setWarnStatus(isWarn(respVO.getLossRate(), parentMeter.getLossRateWarnThreshold()));
        respVO.setRows(rows);
        return respVO;
    }

    public EnergyMeterFormulaRespVO previewMeterFormula(EnergyMeterFormulaReqVO reqVO) {
        return evaluateMeterFormula(reqVO).getRespVO();
    }

    @Transactional(rollbackFor = Exception.class)
    public EnergyMeterFormulaRespVO materializeMeterFormula(EnergyMeterFormulaReqVO reqVO) {
        FormulaEvaluation evaluation = evaluateMeterFormula(reqVO);
        EnergyMeterDO meter = evaluation.getMeter();
        EnergyMeterFormulaRespVO respVO = evaluation.getRespVO();
        int materializedCount = 0;
        for (EnergyMeterFormulaRespVO.Row row : respVO.getRows()) {
            boolean changed = "month".equals(respVO.getStatGranularity())
                    ? upsertFormulaMonthAggregate(meter, row)
                    : upsertFormulaDayAggregate(meter, row);
            if (changed) {
                materializedCount++;
            }
        }
        respVO.setMaterialized(true);
        respVO.setMaterializedCount(materializedCount);
        return respVO;
    }

    private List<Long> resolveSpaceSubtreeIds(EnergyMeterPageReqVO pageReqVO) {
        if (pageReqVO.getSpaceId() == null || Boolean.FALSE.equals(pageReqVO.getSpaceSubtree())) {
            return null;
        }
        EnergySpaceDO rootSpace = spaceMapper.selectById(pageReqVO.getSpaceId());
        if (rootSpace == null || (pageReqVO.getSiteId() != null
                && !Objects.equals(rootSpace.getSiteId(), pageReqVO.getSiteId()))) {
            return List.of();
        }
        if (StrUtil.isBlank(rootSpace.getPath())) {
            return List.of(rootSpace.getId());
        }
        return spaceMapper.selectSubtreeList(pageReqVO.getSiteId(), rootSpace.getPath()).stream()
                .map(EnergySpaceDO::getId)
                .toList();
    }

    private EnergyMeterDetailRespVO buildMeterDetail(EnergyMeterDO meter) {
        EnergySiteDO site = siteMapper.selectById(meter.getSiteId());
        EnergySpaceDO space = meter.getSpaceId() != null ? spaceMapper.selectById(meter.getSpaceId()) : null;
        List<EnergyMeterPointDO> points = meterPointMapper.selectListByMeterId(meter.getId());
        List<EnergyMeterPointDO> activePoints = points.stream()
                .filter(this::isEnabledPoint)
                .toList();
        List<EnergyMeterPointDO> totalizers = activePoints.stream()
                .filter(point -> Boolean.TRUE.equals(point.getIsTotalizer()))
                .toList();
        EnergyPointDataDO latest = selectLatestReading(meter.getId());
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        AggregateValue todayValue = loadDayAggregateValue(meter.getId(), today);
        AggregateValue yesterdayValue = loadDayAggregateValue(meter.getId(), yesterday);
        AggregateValue monthValue = loadCurrentMonthValue(meter.getId(), today);
        AggregateValue yearValue = loadCurrentYearValue(meter.getId(), today);

        EnergyMeterDetailRespVO respVO = new EnergyMeterDetailRespVO();
        respVO.setId(meter.getId());
        respVO.setSiteId(meter.getSiteId());
        respVO.setSiteName(site != null ? site.getName() : null);
        respVO.setSpaceId(meter.getSpaceId());
        respVO.setSpaceName(space != null ? space.getName() : null);
        respVO.setSpacePath(buildSpacePath(site, space));
        respVO.setItemId(meter.getItemId());
        respVO.setMeterCode(meter.getMeterCode());
        respVO.setMeterName(meter.getMeterName());
        respVO.setMeterType(meter.getMeterType());
        respVO.setEnergyType(meter.getEnergyType());
        respVO.setBrand(meter.getBrand());
        respVO.setModel(meter.getModel());
        respVO.setSerialNo(StrUtil.blankToDefault(meter.getSerialNo(), meter.getMeterCode()));
        respVO.setUnit(meter.getUnit());
        respVO.setMultiplier(defaultMultiplier(meter.getMultiplier()));
        respVO.setHourlyUsageWarnThreshold(meter.getHourlyUsageWarnThreshold());
        respVO.setMeterRole(meter.getMeterRole());
        respVO.setStatus(meter.getStatus());
        respVO.setInstallTime(meter.getInstallTime());
        respVO.setPointCount(points.size());
        respVO.setActivePointCount(activePoints.size());
        respVO.setTotalizerPointCount(totalizers.size());
        if (latest != null) {
            respVO.setLatestPointId(latest.getPointId());
            respVO.setLatestMetricCode(latest.getMetricCode());
            respVO.setLatestReading(scale(latest.getNormalizedValue() != null
                    ? latest.getNormalizedValue() : latest.getRawValue()));
            respVO.setLatestReadingTime(latest.getSampleTime());
            respVO.setQualityStatus(latest.getQualityStatus());
        } else {
            respVO.setQualityStatus(QUALITY_STATUS_WARN);
        }
        respVO.setReadingQuality(resolveReadingQuality(respVO.getQualityStatus(), latest, totalizers));
        fillDeviceSummary(respVO, activePoints);
        fillAccessHealth(respVO, meter, latest, totalizers);
        respVO.setReadingCorrections(pointDataMapper.selectReadingCorrectionList(meter.getId(), 10).stream()
                .map(this::buildReadingCorrectionRecord)
                .toList());
        fillUsageCost(respVO, todayValue, yesterdayValue, monthValue, yearValue);
        return respVO;
    }

    private String buildSpacePath(EnergySiteDO site, EnergySpaceDO space) {
        List<String> path = new ArrayList<>();
        if (site != null && StrUtil.isNotBlank(site.getName())) {
            path.add(site.getName());
        }
        if (space != null && StrUtil.isNotBlank(space.getPath())) {
            for (String idText : space.getPath().split("/")) {
                if (StrUtil.isBlank(idText)) {
                    continue;
                }
                try {
                    EnergySpaceDO pathSpace = spaceMapper.selectById(Long.valueOf(idText));
                    if (pathSpace != null && StrUtil.isNotBlank(pathSpace.getName())) {
                        path.add(pathSpace.getName());
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore malformed historical path segments.
                }
            }
        } else if (space != null && StrUtil.isNotBlank(space.getName())) {
            path.add(space.getName());
        }
        return path.isEmpty() ? null : String.join(" / ", path);
    }

    private String resolveReadingQuality(Integer qualityStatus, EnergyPointDataDO latest,
                                         List<EnergyMeterPointDO> totalizers) {
        if (latest == null) {
            return "no_reading";
        }
        if (totalizers == null || totalizers.isEmpty()) {
            return "no_totalizer_point";
        }
        if (qualityStatus == null || qualityStatus == QUALITY_STATUS_OK) {
            return "normal";
        }
        return "warning";
    }

    private void fillDeviceSummary(EnergyMeterDetailRespVO respVO, List<EnergyMeterPointDO> points) {
        Map<String, EnergyMeterPointDO> uniqueDevicePoints = new LinkedHashMap<>();
        for (EnergyMeterPointDO point : points) {
            if (StrUtil.isBlank(point.getProductKey()) || StrUtil.isBlank(point.getDeviceId())) {
                continue;
            }
            uniqueDevicePoints.putIfAbsent(point.getProductKey() + "\n" + point.getDeviceId(), point);
        }
        List<EnergyMeterDetailRespVO.DeviceSummary> devices = new ArrayList<>();
        int onlineCount = 0;
        for (EnergyMeterPointDO point : uniqueDevicePoints.values()) {
            NexiotDeviceDO device = nexiotDeviceMapper.selectByProductKeyAndDeviceId(
                    point.getProductKey(), point.getDeviceId());
            EnergyMeterDetailRespVO.DeviceSummary summary = new EnergyMeterDetailRespVO.DeviceSummary();
            summary.setProductKey(point.getProductKey());
            summary.setDeviceId(point.getDeviceId());
            if (device != null) {
                summary.setId(device.getId());
                summary.setIotId(device.getIotId());
                summary.setDeviceName(device.getDeviceName());
                summary.setState(device.getState());
                summary.setOnlineTime(device.getOnlineTime());
            }
            if (Objects.equals(summary.getState(), 1)) {
                onlineCount++;
            }
            devices.add(summary);
        }
        respVO.setDevices(devices);
        respVO.setDeviceCount(devices.size());
        respVO.setOnlineDeviceCount(onlineCount);
        respVO.setOfflineDeviceCount(devices.size() - onlineCount);
        if (devices.isEmpty()) {
            respVO.setDeviceStatus("unbound");
        } else if (onlineCount == devices.size()) {
            respVO.setDeviceStatus("online");
        } else if (onlineCount == 0) {
            respVO.setDeviceStatus("offline");
        } else {
            respVO.setDeviceStatus("partial_online");
        }
    }

    private void fillAccessHealth(EnergyMeterDetailRespVO respVO, EnergyMeterDO meter, EnergyPointDataDO latest,
                                  List<EnergyMeterPointDO> totalizers) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime healthStart = now.minusDays(7);
        Long recentSampleCount = defaultLong(pointDataMapper.countByMeterIdAndTimeRange(
                meter.getId(), healthStart, now));
        Long pointWarnCount = defaultLong(pointDataMapper.countWarnByMeterIdAndTimeRange(
                meter.getId(), healthStart, now));
        EnergyMeterHourDO latestAggregate = meterHourMapper.selectLatestByMeterId(meter.getId());
        Long aggregateWarnCount = defaultLong(meterHourMapper.countWarnByMeterIdAndTimeRange(
                meter.getId(), healthStart, now));

        boolean noTotalizer = totalizers == null || totalizers.isEmpty();
        boolean missingData = latest == null
                || recentSampleCount <= 0
                || latest.getSampleTime() == null
                || latest.getSampleTime().isBefore(now.minusHours(24));
        boolean abnormalJump = isWarnQuality(latest != null ? latest.getQualityStatus() : null)
                || pointWarnCount > 0
                || aggregateWarnCount > 0;
        boolean aggregated = latestAggregate != null;

        respVO.setLatestReportTime(latest != null ? latest.getSampleTime() : null);
        respVO.setRecentSampleCount(recentSampleCount);
        respVO.setQualityWarnCount(pointWarnCount + aggregateWarnCount);
        respVO.setMissingData(missingData);
        respVO.setAbnormalJump(abnormalJump);
        respVO.setAggregated(aggregated);
        respVO.setLatestAggregateTime(latestAggregate != null ? latestAggregate.getStatTime() : null);

        String status;
        if (noTotalizer) {
            status = "no_mapping";
        } else if (latest == null) {
            status = "no_reading";
        } else if (missingData) {
            status = "missing";
        } else if (abnormalJump) {
            status = "abnormal_jump";
        } else if (!aggregated) {
            status = "no_aggregate";
        } else {
            status = "normal";
        }
        respVO.setAccessHealthStatus(status);
        respVO.setAccessHealthMessage(resolveAccessHealthMessage(status));
    }

    private String resolveAccessHealthMessage(String status) {
        return switch (status) {
            case "no_mapping" -> "未配置启用的累计量读数映射";
            case "no_reading" -> "暂无现场或设备上报读数";
            case "missing" -> "最近 24 小时没有有效读数";
            case "abnormal_jump" -> "近期存在质量预警或异常跳变";
            case "no_aggregate" -> "已有读数但暂未生成聚合";
            default -> "读数正常，聚合已生成";
        };
    }

    private boolean isWarnQuality(Integer qualityStatus) {
        return qualityStatus != null && qualityStatus != QUALITY_STATUS_OK;
    }

    private EnergyMeterDetailRespVO.ReadingCorrectionRecord buildReadingCorrectionRecord(EnergyPointDataDO data) {
        EnergyMeterDetailRespVO.ReadingCorrectionRecord record =
                new EnergyMeterDetailRespVO.ReadingCorrectionRecord();
        record.setId(data.getId());
        record.setPointId(data.getPointId());
        record.setPropertyCode(data.getPropertyCode());
        record.setMetricCode(data.getMetricCode());
        record.setReadingValue(scale(data.getNormalizedValue() != null ? data.getNormalizedValue() : data.getRawValue()));
        record.setSampleTime(data.getSampleTime());
        record.setSourceType(data.getSourceType());
        record.setSourceTraceId(data.getSourceTraceId());
        record.setExtraJson(data.getExtraJson());
        return record;
    }

    private void fillUsageCost(EnergyMeterDetailRespVO respVO, AggregateValue todayValue,
                               AggregateValue yesterdayValue, AggregateValue monthValue,
                               AggregateValue yearValue) {
        respVO.setTodayUsage(scale(defaultZero(todayValue.getUsageValue())));
        respVO.setTodayCost(scale(defaultZero(todayValue.getCostValue())));
        respVO.setYesterdayUsage(scale(defaultZero(yesterdayValue.getUsageValue())));
        respVO.setYesterdayCost(scale(defaultZero(yesterdayValue.getCostValue())));
        respVO.setMonthUsage(scale(defaultZero(monthValue.getUsageValue())));
        respVO.setMonthCost(scale(defaultZero(monthValue.getCostValue())));
        respVO.setYearUsage(scale(defaultZero(yearValue.getUsageValue())));
        respVO.setYearCost(scale(defaultZero(yearValue.getCostValue())));
    }

    private EnergyPointDataDO selectLatestReading(Long meterId) {
        List<EnergyMeterPointDO> totalizers = meterPointMapper.selectTotalizerListByMeterId(meterId, null).stream()
                .filter(this::isEnabledPoint)
                .toList();
        EnergyPointDataDO latest = pointDataMapper.selectLatestByMeterIdAndPointIds(meterId,
                totalizers.stream().map(EnergyMeterPointDO::getId).toList());
        return latest != null ? latest : pointDataMapper.selectLatestByMeterId(meterId);
    }

    private LocalDate resolveTrendDay(String range, LocalDate date) {
        LocalDate now = LocalDate.now();
        if ("today".equals(range)) {
            return now;
        }
        if ("yesterday".equals(range)) {
            return now.minusDays(1);
        }
        return date != null ? date : now;
    }

    private EnergyMeterTrendRespVO buildHourTrend(EnergyMeterDO meter, String range, LocalDate date) {
        LocalDateTime startTime = date.atStartOfDay();
        Map<LocalDateTime, EnergyMeterHourDO> rowMap = new LinkedHashMap<>();
        for (EnergyMeterHourDO row : meterHourMapper.selectListByMeterIdAndTimeRange(
                meter.getId(), startTime, startTime.plusDays(1))) {
            rowMap.put(row.getStatTime(), row);
        }
        List<EnergyMeterTrendRespVO.Row> rows = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            LocalDateTime periodTime = startTime.plusHours(hour);
            rows.add(buildHourTrendRow(periodTime, rowMap.get(periodTime)));
        }
        return buildTrendResp(meter, range, "hour", date, date, rows);
    }

    private EnergyMeterTrendRespVO.Row buildHourTrendRow(LocalDateTime periodTime, EnergyMeterHourDO row) {
        EnergyMeterTrendRespVO.Row trendRow = new EnergyMeterTrendRespVO.Row();
        trendRow.setPeriod(HOUR_FORMATTER.format(periodTime));
        trendRow.setPeriodTime(periodTime);
        trendRow.setPeriodDate(periodTime.toLocalDate());
        trendRow.setUsageValue(row != null ? scale(defaultZero(row.getUsageValue())) : scale(BigDecimal.ZERO));
        trendRow.setCostValue(row != null ? scale(defaultZero(row.getCostValue())) : scale(BigDecimal.ZERO));
        trendRow.setCarbonValue(row != null ? scale(defaultZero(row.getCarbonValue())) : scale(BigDecimal.ZERO));
        trendRow.setStartValue(row != null ? scale(row.getStartValue()) : null);
        trendRow.setEndValue(row != null ? scale(row.getEndValue()) : null);
        trendRow.setQualityStatus(row != null && row.getQualityStatus() != null
                ? row.getQualityStatus() : QUALITY_STATUS_WARN);
        return trendRow;
    }

    private EnergyMeterTrendRespVO buildDayTrend(EnergyMeterDO meter, String range, LocalDate startDate,
                                                 LocalDate endDate) {
        Map<LocalDate, EnergyMeterDayDO> rowMap = new LinkedHashMap<>();
        for (EnergyMeterDayDO row : meterDayMapper.selectListByMeterIdAndDateRange(meter.getId(), startDate, endDate)) {
            rowMap.put(row.getStatDate(), row);
        }
        List<EnergyMeterTrendRespVO.Row> rows = new ArrayList<>();
        for (LocalDate period = startDate; !period.isAfter(endDate); period = period.plusDays(1)) {
            rows.add(buildDayTrendRow(period, rowMap.get(period)));
        }
        return buildTrendResp(meter, range, "day", startDate, endDate, rows);
    }

    private EnergyMeterTrendRespVO.Row buildDayTrendRow(LocalDate period, EnergyMeterDayDO row) {
        EnergyMeterTrendRespVO.Row trendRow = new EnergyMeterTrendRespVO.Row();
        trendRow.setPeriod(DAY_FORMATTER.format(period));
        trendRow.setPeriodDate(period);
        trendRow.setUsageValue(row != null ? scale(defaultZero(row.getUsageValue())) : scale(BigDecimal.ZERO));
        trendRow.setCostValue(row != null ? scale(defaultZero(row.getCostValue())) : scale(BigDecimal.ZERO));
        trendRow.setCarbonValue(row != null ? scale(defaultZero(row.getCarbonValue())) : scale(BigDecimal.ZERO));
        trendRow.setQualityStatus(row != null && row.getQualityStatus() != null
                ? row.getQualityStatus() : QUALITY_STATUS_WARN);
        return trendRow;
    }

    private EnergyMeterTrendRespVO buildMonthTrend(EnergyMeterDO meter, String range, LocalDate startMonth,
                                                   LocalDate endMonth) {
        Map<LocalDate, EnergyMeterMonthDO> rowMap = new LinkedHashMap<>();
        for (EnergyMeterMonthDO row : meterMonthMapper.selectListByMeterIdAndMonthRange(
                meter.getId(), startMonth, endMonth)) {
            rowMap.put(row.getStatMonth(), row);
        }
        List<EnergyMeterTrendRespVO.Row> rows = new ArrayList<>();
        for (LocalDate period = startMonth; !period.isAfter(endMonth); period = period.plusMonths(1)) {
            rows.add(buildMonthTrendRow(period, rowMap.get(period)));
        }
        return buildTrendResp(meter, range, "month", startMonth, endMonth, rows);
    }

    private EnergyMeterTrendRespVO.Row buildMonthTrendRow(LocalDate period, EnergyMeterMonthDO row) {
        EnergyMeterTrendRespVO.Row trendRow = new EnergyMeterTrendRespVO.Row();
        trendRow.setPeriod(MONTH_FORMATTER.format(period));
        trendRow.setPeriodDate(period);
        trendRow.setUsageValue(row != null ? scale(defaultZero(row.getUsageValue())) : scale(BigDecimal.ZERO));
        trendRow.setCostValue(row != null ? scale(defaultZero(row.getCostValue())) : scale(BigDecimal.ZERO));
        trendRow.setCarbonValue(row != null ? scale(defaultZero(row.getCarbonValue())) : scale(BigDecimal.ZERO));
        trendRow.setQualityStatus(row != null && row.getQualityStatus() != null
                ? row.getQualityStatus() : QUALITY_STATUS_WARN);
        return trendRow;
    }

    private EnergyMeterTrendRespVO buildTrendResp(EnergyMeterDO meter, String range, String statGranularity,
                                                  LocalDate startDate, LocalDate endDate,
                                                  List<EnergyMeterTrendRespVO.Row> rows) {
        EnergyMeterTrendRespVO respVO = new EnergyMeterTrendRespVO();
        respVO.setMeterId(meter.getId());
        respVO.setMeterName(meter.getMeterName());
        respVO.setEnergyType(meter.getEnergyType());
        respVO.setUnit(meter.getUnit());
        respVO.setRange(range);
        respVO.setStatGranularity(statGranularity);
        respVO.setStartDate(startDate);
        respVO.setEndDate(endDate);
        respVO.setRows(rows);
        return respVO;
    }

    private AggregateValue loadDayAggregateValue(Long meterId, LocalDate statDate) {
        EnergyMeterDayDO row = meterDayMapper.selectByMeterIdAndStatDate(meterId, statDate);
        return row != null ? AggregateValue.of(row) : AggregateValue.empty();
    }

    private AggregateValue loadCurrentMonthValue(Long meterId, LocalDate today) {
        LocalDate statMonth = today.withDayOfMonth(1);
        EnergyMeterMonthDO month = meterMonthMapper.selectByMeterIdAndStatMonth(meterId, statMonth);
        if (month != null) {
            return AggregateValue.of(month);
        }
        return sumDayAggregateValue(meterId, statMonth, today);
    }

    private AggregateValue loadCurrentYearValue(Long meterId, LocalDate today) {
        LocalDate startMonth = today.withDayOfYear(1);
        LocalDate currentMonth = today.withDayOfMonth(1);
        AggregateValue sum = AggregateValue.empty();
        if (currentMonth.isAfter(startMonth)) {
            sum = sum.add(sumMonthAggregateValue(meterId, startMonth, currentMonth.minusMonths(1)));
        }
        return sum.add(loadCurrentMonthValue(meterId, today));
    }

    private AggregateValue sumDayAggregateValue(Long meterId, LocalDate startDate, LocalDate endDate) {
        AggregateValue sum = AggregateValue.empty();
        for (EnergyMeterDayDO row : meterDayMapper.selectListByMeterIdAndDateRange(meterId, startDate, endDate)) {
            sum = sum.add(AggregateValue.of(row));
        }
        return sum;
    }

    private AggregateValue sumMonthAggregateValue(Long meterId, LocalDate startMonth, LocalDate endMonth) {
        AggregateValue sum = AggregateValue.empty();
        for (EnergyMeterMonthDO row : meterMonthMapper.selectListByMeterIdAndMonthRange(meterId, startMonth, endMonth)) {
            sum = sum.add(AggregateValue.of(row));
        }
        return sum;
    }

    private EnergyMeterPointDO resolveTotalizerPoint(Long meterId, Long pointId, String metricCode) {
        EnergyMeterPointDO point;
        if (pointId != null) {
            point = meterPointMapper.selectByIdAndMeterId(pointId, meterId);
        } else if (StrUtil.isNotBlank(metricCode)) {
            point = meterPointMapper.selectTotalizerByMeterIdAndMetricCode(meterId, metricCode, null);
        } else {
            List<EnergyMeterPointDO> totalizers = meterPointMapper.selectTotalizerListByMeterId(meterId, null).stream()
                    .filter(this::isEnabledPoint)
                    .toList();
            point = totalizers.isEmpty() ? null : totalizers.get(0);
        }
        if (!isEnabledPoint(point) || !Boolean.TRUE.equals(point.getIsTotalizer())) {
            throw exception(ENERGY_METER_READING_POINT_INVALID);
        }
        return point;
    }

    private ZoneTime resolveZoneTime(LocalDateTime sampleTime, EnergySiteDO site) {
        ZoneId zoneId = ZoneId.systemDefault();
        if (site != null && StrUtil.isNotBlank(site.getTimezone())) {
            try {
                zoneId = ZoneId.of(site.getTimezone());
            } catch (DateTimeException ignored) {
                zoneId = ZoneId.systemDefault();
            }
        }
        ZoneOffset offset = zoneId.getRules().getOffset(sampleTime);
        LocalDateTime utcTime = sampleTime.atZone(zoneId).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        return new ZoneTime(utcTime, offset.getTotalSeconds() / 60);
    }

    private String buildReadingCorrectionExtraJson(EnergyMeterReadingCorrectionReqVO reqVO) {
        String correctionType = StrUtil.blankToDefault(reqVO.getCorrectionType(), "correction");
        String remark = reqVO.getRemark() == null ? "" : reqVO.getRemark().replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"correctionType\":\"" + correctionType + "\",\"remark\":\"" + remark + "\"}";
    }

    public EnergyMeterDO validateMeterExists(Long id) {
        EnergyMeterDO meter = meterMapper.selectById(id);
        if (meter == null) {
            throw exception(ENERGY_METER_NOT_EXISTS);
        }
        return meter;
    }

    private void validateAssociations(Long siteId, Long spaceId, Long itemId) {
        siteService.validateSiteExists(siteId);
        if (spaceId != null) {
            EnergySpaceDO space = spaceMapper.selectById(spaceId);
            if (space == null || !siteId.equals(space.getSiteId())) {
                throw exception(ENERGY_METER_SPACE_SITE_MISMATCH);
            }
        }
        if (itemId != null) {
            EnergyItemDO item = itemMapper.selectById(itemId);
            if (item == null) {
                throw exception(cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_ITEM_NOT_EXISTS);
            }
        }
    }

    private void validateMeterCodeUnique(Long id, Long siteId, String meterCode) {
        EnergyMeterDO meter = meterMapper.selectBySiteIdAndMeterCode(siteId, meterCode);
        if (meter == null) {
            return;
        }
        if (id == null || !meter.getId().equals(id)) {
            throw exception(ENERGY_METER_CODE_DUPLICATE);
        }
    }

    private void validateParentMeter(Long id, Long siteId, String energyType, Long parentMeterId) {
        if (parentMeterId == null) {
            return;
        }
        if (Objects.equals(id, parentMeterId)) {
            throw exception(ENERGY_METER_PARENT_INVALID);
        }
        EnergyMeterDO parentMeter = meterMapper.selectById(parentMeterId);
        if (parentMeter == null || !Objects.equals(parentMeter.getSiteId(), siteId)
                || !Objects.equals(parentMeter.getEnergyType(), energyType)) {
            throw exception(ENERGY_METER_PARENT_INVALID);
        }
    }

    private void validateFormulaExpression(Long id, Long siteId, String energyType, String meterRole,
                                           String formulaExpression) {
        if (!METER_ROLE_VIRTUAL.equals(meterRole)) {
            return;
        }
        FormulaNode formulaNode = parseFormulaExpression(formulaExpression);
        validateFormulaSources(id, siteId, energyType, collectFormulaSourceIds(formulaNode));
    }

    private FormulaEvaluation evaluateMeterFormula(EnergyMeterFormulaReqVO reqVO) {
        EnergyMeterDO meter = validateMeterExists(reqVO.getMeterId());
        if (!METER_ROLE_VIRTUAL.equals(meter.getMeterRole())) {
            throw exception(ENERGY_METER_FORMULA_INVALID);
        }
        FormulaNode formulaNode = parseFormulaExpression(meter.getFormulaExpression());
        Set<Long> sourceIds = collectFormulaSourceIds(formulaNode);
        Map<Long, EnergyMeterDO> sourceMap = validateFormulaSources(
                meter.getId(), meter.getSiteId(), meter.getEnergyType(), sourceIds);
        String statGranularity = reqVO.getStatGranularity();
        if (!"day".equals(statGranularity) && !"month".equals(statGranularity)) {
            throw exception(ENERGY_METER_FORMULA_RANGE_INVALID);
        }
        LocalDate startDate = normalizePeriod(statGranularity, reqVO.getStartDate());
        LocalDate endDate = normalizePeriod(statGranularity, reqVO.getEndDate());
        if (endDate.isBefore(startDate)) {
            LocalDate temp = startDate;
            startDate = endDate;
            endDate = temp;
        }
        validateFormulaPeriodRange(startDate, endDate, statGranularity);

        Map<Long, Map<LocalDate, AggregateValue>> sourceValueMap = new LinkedHashMap<>();
        for (Long sourceId : sourceIds) {
            sourceValueMap.put(sourceId, loadAggregateValueMap(sourceId, statGranularity, startDate, endDate));
        }

        List<EnergyMeterFormulaRespVO.Row> rows = new ArrayList<>();
        BigDecimal totalUsageValue = BigDecimal.ZERO;
        BigDecimal totalCostValue = BigDecimal.ZERO;
        BigDecimal totalCarbonValue = BigDecimal.ZERO;
        int missingDataCount = 0;
        int qualityWarnCount = 0;
        for (LocalDate period = startDate; !period.isAfter(endDate); period = nextPeriod(period, statGranularity)) {
            EnergyMeterFormulaRespVO.Row row = buildFormulaRow(period, formulaNode, sourceIds, sourceValueMap);
            rows.add(row);
            totalUsageValue = totalUsageValue.add(defaultZero(row.getUsageValue()));
            totalCostValue = totalCostValue.add(defaultZero(row.getCostValue()));
            totalCarbonValue = totalCarbonValue.add(defaultZero(row.getCarbonValue()));
            missingDataCount += row.getMissingSourceCount() != null ? row.getMissingSourceCount() : 0;
            if (row.getQualityStatus() != null && row.getQualityStatus() != QUALITY_STATUS_OK) {
                qualityWarnCount++;
            }
        }

        EnergyMeterFormulaRespVO respVO = new EnergyMeterFormulaRespVO();
        respVO.setMeterId(meter.getId());
        respVO.setMeterName(meter.getMeterName());
        respVO.setFormulaExpression(meter.getFormulaExpression());
        respVO.setStatGranularity(statGranularity);
        respVO.setStartDate(startDate);
        respVO.setEndDate(endDate);
        respVO.setEnergyType(meter.getEnergyType());
        respVO.setUnit(meter.getUnit());
        respVO.setTotalUsageValue(scale(totalUsageValue));
        respVO.setTotalCostValue(scale(totalCostValue));
        respVO.setTotalCarbonValue(scale(totalCarbonValue));
        respVO.setSourceCount(sourceIds.size());
        respVO.setRowCount(rows.size());
        respVO.setMissingDataCount(missingDataCount);
        respVO.setQualityWarnCount(qualityWarnCount);
        respVO.setMaterialized(false);
        respVO.setMaterializedCount(0);
        respVO.setSources(buildFormulaSources(sourceIds, sourceMap));
        respVO.setRows(rows);
        return new FormulaEvaluation(meter, respVO);
    }

    private FormulaNode parseFormulaExpression(String formulaExpression) {
        if (formulaExpression == null || formulaExpression.isBlank()) {
            throw exception(ENERGY_METER_FORMULA_REQUIRED);
        }
        return new FormulaParser(formulaExpression).parse();
    }

    private Set<Long> collectFormulaSourceIds(FormulaNode formulaNode) {
        Set<Long> sourceIds = new LinkedHashSet<>();
        formulaNode.collectSourceIds(sourceIds);
        if (sourceIds.isEmpty()) {
            throw exception(ENERGY_METER_FORMULA_INVALID);
        }
        return sourceIds;
    }

    private Map<Long, EnergyMeterDO> validateFormulaSources(Long targetMeterId, Long siteId, String energyType,
                                                           Collection<Long> sourceIds) {
        List<EnergyMeterDO> sourceMeters = meterMapper.selectBatchIds(sourceIds);
        Map<Long, EnergyMeterDO> sourceMap = new LinkedHashMap<>();
        for (EnergyMeterDO sourceMeter : sourceMeters) {
            sourceMap.put(sourceMeter.getId(), sourceMeter);
        }
        for (Long sourceId : sourceIds) {
            EnergyMeterDO sourceMeter = sourceMap.get(sourceId);
            if (Objects.equals(targetMeterId, sourceId) || sourceMeter == null
                    || !Objects.equals(siteId, sourceMeter.getSiteId())
                    || !Objects.equals(energyType, sourceMeter.getEnergyType())) {
                throw exception(ENERGY_METER_FORMULA_SOURCE_INVALID);
            }
        }
        return sourceMap;
    }

    private void validateFormulaPeriodRange(LocalDate startDate, LocalDate endDate, String statGranularity) {
        int count = 0;
        for (LocalDate period = startDate; !period.isAfter(endDate); period = nextPeriod(period, statGranularity)) {
            count++;
            if (count > MAX_FORMULA_PERIODS) {
                throw exception(ENERGY_METER_FORMULA_RANGE_INVALID);
            }
        }
    }

    private List<EnergyMeterFormulaRespVO.Source> buildFormulaSources(
            Set<Long> sourceIds, Map<Long, EnergyMeterDO> sourceMap) {
        List<EnergyMeterFormulaRespVO.Source> sources = new ArrayList<>();
        for (Long sourceId : sourceIds) {
            EnergyMeterDO sourceMeter = sourceMap.get(sourceId);
            EnergyMeterFormulaRespVO.Source source = new EnergyMeterFormulaRespVO.Source();
            source.setMeterId(sourceMeter.getId());
            source.setMeterCode(sourceMeter.getMeterCode());
            source.setMeterName(sourceMeter.getMeterName());
            source.setUnit(sourceMeter.getUnit());
            sources.add(source);
        }
        return sources;
    }

    private EnergyMeterFormulaRespVO.Row buildFormulaRow(
            LocalDate period, FormulaNode formulaNode, Set<Long> sourceIds,
            Map<Long, Map<LocalDate, AggregateValue>> sourceValueMap) {
        Set<Long> missingSourceIds = new LinkedHashSet<>();
        for (Long sourceId : sourceIds) {
            if (sourceValueMap.getOrDefault(sourceId, Map.of()).get(period) == null) {
                missingSourceIds.add(sourceId);
            }
        }
        int sourceWarnCount = 0;
        for (Long sourceId : sourceIds) {
            AggregateValue aggregateValue = sourceValueMap.getOrDefault(sourceId, Map.of()).get(period);
            if (aggregateValue != null && aggregateValue.getQualityStatus() != null
                    && aggregateValue.getQualityStatus() != QUALITY_STATUS_OK) {
                sourceWarnCount++;
            }
        }

        EnergyMeterFormulaRespVO.Row row = new EnergyMeterFormulaRespVO.Row();
        row.setPeriodDate(period);
        row.setUsageValue(evaluateFormulaMetric(formulaNode, sourceIds, sourceValueMap, period, "usage", missingSourceIds));
        row.setCostValue(evaluateFormulaMetric(formulaNode, sourceIds, sourceValueMap, period, "cost", missingSourceIds));
        row.setCarbonValue(evaluateFormulaMetric(formulaNode, sourceIds, sourceValueMap, period, "carbon", missingSourceIds));
        row.setPeakValue(evaluateFormulaMetric(formulaNode, sourceIds, sourceValueMap, period, "peak", missingSourceIds));
        row.setFlatValue(evaluateFormulaMetric(formulaNode, sourceIds, sourceValueMap, period, "flat", missingSourceIds));
        row.setValleyValue(evaluateFormulaMetric(formulaNode, sourceIds, sourceValueMap, period, "valley", missingSourceIds));
        row.setMissingSourceCount(missingSourceIds.size());
        row.setQualityStatus(missingSourceIds.isEmpty() && sourceWarnCount == 0 ? QUALITY_STATUS_OK : QUALITY_STATUS_WARN);
        row.setSourceValues(buildFormulaSourceValues(period, sourceIds, sourceValueMap));
        return row;
    }

    private BigDecimal evaluateFormulaMetric(
            FormulaNode formulaNode, Set<Long> sourceIds, Map<Long, Map<LocalDate, AggregateValue>> sourceValueMap,
            LocalDate period, String metricType, Set<Long> missingSourceIds) {
        Map<Long, BigDecimal> values = new LinkedHashMap<>();
        for (Long sourceId : sourceIds) {
            AggregateValue aggregateValue = sourceValueMap.getOrDefault(sourceId, Map.of()).get(period);
            if (aggregateValue != null) {
                values.put(sourceId, resolveMetricValue(aggregateValue, metricType));
            }
        }
        return scale(formulaNode.evaluate(values, missingSourceIds));
    }

    private BigDecimal resolveMetricValue(AggregateValue aggregateValue, String metricType) {
        return switch (metricType) {
            case "cost" -> defaultZero(aggregateValue.getCostValue());
            case "carbon" -> defaultZero(aggregateValue.getCarbonValue());
            case "peak" -> defaultZero(aggregateValue.getPeakValue());
            case "flat" -> defaultZero(aggregateValue.getFlatValue());
            case "valley" -> defaultZero(aggregateValue.getValleyValue());
            default -> defaultZero(aggregateValue.getUsageValue());
        };
    }

    private List<EnergyMeterFormulaRespVO.SourceValue> buildFormulaSourceValues(
            LocalDate period, Set<Long> sourceIds, Map<Long, Map<LocalDate, AggregateValue>> sourceValueMap) {
        List<EnergyMeterFormulaRespVO.SourceValue> sourceValues = new ArrayList<>();
        for (Long sourceId : sourceIds) {
            AggregateValue aggregateValue = sourceValueMap.getOrDefault(sourceId, Map.of()).get(period);
            EnergyMeterFormulaRespVO.SourceValue sourceValue = new EnergyMeterFormulaRespVO.SourceValue();
            sourceValue.setMeterId(sourceId);
            sourceValue.setUsageValue(aggregateValue != null ? scale(aggregateValue.getUsageValue()) : null);
            sourceValue.setQualityStatus(aggregateValue != null && aggregateValue.getQualityStatus() != null
                    ? aggregateValue.getQualityStatus() : QUALITY_STATUS_WARN);
            sourceValue.setMissing(aggregateValue == null);
            sourceValues.add(sourceValue);
        }
        return sourceValues;
    }

    private void fillDefaults(EnergyMeterDO meter) {
        if (meter.getMeterRole() == null || meter.getMeterRole().isBlank()) {
            meter.setMeterRole(meter.getParentMeterId() == null ? METER_ROLE_PHYSICAL : METER_ROLE_SUB);
        }
    }

    private Map<LocalDate, BigDecimal> loadUsageMap(Long meterId, String statGranularity, LocalDate startDate,
                                                    LocalDate endDate) {
        Map<LocalDate, BigDecimal> result = new LinkedHashMap<>();
        if ("month".equals(statGranularity)) {
            for (EnergyMeterMonthDO row : meterMonthMapper.selectListByMeterIdAndMonthRange(meterId, startDate, endDate)) {
                result.put(row.getStatMonth(), defaultZero(row.getUsageValue()));
            }
            return result;
        }
        for (EnergyMeterDayDO row : meterDayMapper.selectListByMeterIdAndDateRange(meterId, startDate, endDate)) {
            result.put(row.getStatDate(), defaultZero(row.getUsageValue()));
        }
        return result;
    }

    private Map<LocalDate, AggregateValue> loadAggregateValueMap(Long meterId, String statGranularity,
                                                                 LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, AggregateValue> result = new LinkedHashMap<>();
        if ("month".equals(statGranularity)) {
            for (EnergyMeterMonthDO row : meterMonthMapper.selectListByMeterIdAndMonthRange(meterId, startDate, endDate)) {
                result.put(row.getStatMonth(), AggregateValue.of(row));
            }
            return result;
        }
        for (EnergyMeterDayDO row : meterDayMapper.selectListByMeterIdAndDateRange(meterId, startDate, endDate)) {
            result.put(row.getStatDate(), AggregateValue.of(row));
        }
        return result;
    }

    private boolean upsertFormulaDayAggregate(EnergyMeterDO meter, EnergyMeterFormulaRespVO.Row row) {
        EnergyMeterDayDO existed = meterDayMapper.selectByMeterIdAndStatDate(meter.getId(), row.getPeriodDate());
        EnergyMeterDayDO aggregate = EnergyMeterDayDO.builder()
                .meterId(meter.getId())
                .statDate(row.getPeriodDate())
                .energyType(meter.getEnergyType())
                .usageValue(scale(row.getUsageValue()))
                .costValue(scale(row.getCostValue()))
                .carbonValue(scale(row.getCarbonValue()))
                .peakValue(scale(row.getPeakValue()))
                .flatValue(scale(row.getFlatValue()))
                .valleyValue(scale(row.getValleyValue()))
                .qualityStatus(row.getQualityStatus())
                .build();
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

    private boolean upsertFormulaMonthAggregate(EnergyMeterDO meter, EnergyMeterFormulaRespVO.Row row) {
        EnergyMeterMonthDO existed = meterMonthMapper.selectByMeterIdAndStatMonth(meter.getId(), row.getPeriodDate());
        EnergyMeterMonthDO aggregate = EnergyMeterMonthDO.builder()
                .meterId(meter.getId())
                .statMonth(row.getPeriodDate())
                .energyType(meter.getEnergyType())
                .usageValue(scale(row.getUsageValue()))
                .costValue(scale(row.getCostValue()))
                .carbonValue(scale(row.getCarbonValue()))
                .peakValue(scale(row.getPeakValue()))
                .flatValue(scale(row.getFlatValue()))
                .valleyValue(scale(row.getValleyValue()))
                .qualityStatus(row.getQualityStatus())
                .build();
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

    private EnergyMeterBalanceRespVO.Row buildBalanceRow(LocalDate periodDate, BigDecimal totalUsage,
                                                         BigDecimal subUsage, BigDecimal warnThreshold) {
        BigDecimal lossValue = totalUsage.subtract(subUsage);
        BigDecimal lossRate = calculateLossRate(lossValue, totalUsage);
        EnergyMeterBalanceRespVO.Row row = new EnergyMeterBalanceRespVO.Row();
        row.setPeriodDate(periodDate);
        row.setTotalUsage(scale(totalUsage));
        row.setSubUsage(scale(subUsage));
        row.setLossValue(scale(lossValue));
        row.setLossRate(lossRate);
        row.setWarnStatus(isWarn(lossRate, warnThreshold));
        return row;
    }

    private LocalDate normalizePeriod(String statGranularity, LocalDate date) {
        return "month".equals(statGranularity) ? date.withDayOfMonth(1) : date;
    }

    private LocalDate nextPeriod(LocalDate date, String statGranularity) {
        return "month".equals(statGranularity) ? date.plusMonths(1) : date.plusDays(1);
    }

    private BigDecimal calculateLossRate(BigDecimal lossValue, BigDecimal totalUsage) {
        if (totalUsage == null || totalUsage.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return lossValue.multiply(BigDecimal.valueOf(100))
                .divide(totalUsage, 4, RoundingMode.HALF_UP);
    }

    private Boolean isWarn(BigDecimal lossRate, BigDecimal threshold) {
        return threshold != null && lossRate != null && lossRate.compareTo(threshold) > 0;
    }

    private boolean isEnabledPoint(EnergyMeterPointDO point) {
        return point != null && (point.getStatus() == null || Objects.equals(point.getStatus(), 1));
    }

    private Long defaultLong(Long value) {
        return value != null ? value : 0L;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private BigDecimal defaultMultiplier(BigDecimal value) {
        return value != null ? value : BigDecimal.ONE;
    }

    private BigDecimal scale(BigDecimal value) {
        return value != null ? value.setScale(8, RoundingMode.HALF_UP) : null;
    }

    private static class FormulaEvaluation {

        private final EnergyMeterDO meter;
        private final EnergyMeterFormulaRespVO respVO;

        FormulaEvaluation(EnergyMeterDO meter, EnergyMeterFormulaRespVO respVO) {
            this.meter = meter;
            this.respVO = respVO;
        }

        EnergyMeterDO getMeter() {
            return meter;
        }

        EnergyMeterFormulaRespVO getRespVO() {
            return respVO;
        }
    }

    private static class ZoneTime {

        private final LocalDateTime sampleTimeUtc;
        private final Integer utcOffsetMinutes;

        ZoneTime(LocalDateTime sampleTimeUtc, Integer utcOffsetMinutes) {
            this.sampleTimeUtc = sampleTimeUtc;
            this.utcOffsetMinutes = utcOffsetMinutes;
        }

        LocalDateTime getSampleTimeUtc() {
            return sampleTimeUtc;
        }

        Integer getUtcOffsetMinutes() {
            return utcOffsetMinutes;
        }
    }

    private static class AggregateValue {

        private final BigDecimal usageValue;
        private final BigDecimal costValue;
        private final BigDecimal carbonValue;
        private final BigDecimal peakValue;
        private final BigDecimal flatValue;
        private final BigDecimal valleyValue;
        private final Integer qualityStatus;

        AggregateValue(BigDecimal usageValue, BigDecimal costValue, BigDecimal carbonValue,
                       BigDecimal peakValue, BigDecimal flatValue, BigDecimal valleyValue,
                       Integer qualityStatus) {
            this.usageValue = usageValue;
            this.costValue = costValue;
            this.carbonValue = carbonValue;
            this.peakValue = peakValue;
            this.flatValue = flatValue;
            this.valleyValue = valleyValue;
            this.qualityStatus = qualityStatus;
        }

        static AggregateValue of(EnergyMeterDayDO row) {
            return new AggregateValue(row.getUsageValue(), row.getCostValue(), row.getCarbonValue(),
                    row.getPeakValue(), row.getFlatValue(), row.getValleyValue(), row.getQualityStatus());
        }

        static AggregateValue of(EnergyMeterMonthDO row) {
            return new AggregateValue(row.getUsageValue(), row.getCostValue(), row.getCarbonValue(),
                    row.getPeakValue(), row.getFlatValue(), row.getValleyValue(), row.getQualityStatus());
        }

        static AggregateValue empty() {
            return new AggregateValue(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, QUALITY_STATUS_WARN);
        }

        AggregateValue add(AggregateValue other) {
            return new AggregateValue(addValue(usageValue, other.usageValue),
                    addValue(costValue, other.costValue),
                    addValue(carbonValue, other.carbonValue),
                    addValue(peakValue, other.peakValue),
                    addValue(flatValue, other.flatValue),
                    addValue(valleyValue, other.valleyValue),
                    Objects.equals(QUALITY_STATUS_OK, qualityStatus)
                            && Objects.equals(QUALITY_STATUS_OK, other.qualityStatus)
                            ? QUALITY_STATUS_OK : QUALITY_STATUS_WARN);
        }

        private static BigDecimal addValue(BigDecimal left, BigDecimal right) {
            return (left != null ? left : BigDecimal.ZERO).add(right != null ? right : BigDecimal.ZERO);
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

        BigDecimal getPeakValue() {
            return peakValue;
        }

        BigDecimal getFlatValue() {
            return flatValue;
        }

        BigDecimal getValleyValue() {
            return valleyValue;
        }

        Integer getQualityStatus() {
            return qualityStatus;
        }
    }

    private interface FormulaNode {

        BigDecimal evaluate(Map<Long, BigDecimal> values, Set<Long> missingSourceIds);

        void collectSourceIds(Set<Long> sourceIds);
    }

    private static class NumberFormulaNode implements FormulaNode {

        private final BigDecimal value;

        NumberFormulaNode(BigDecimal value) {
            this.value = value;
        }

        @Override
        public BigDecimal evaluate(Map<Long, BigDecimal> values, Set<Long> missingSourceIds) {
            return value;
        }

        @Override
        public void collectSourceIds(Set<Long> sourceIds) {
            // 数字常量没有表计引用。
        }
    }

    private static class MeterFormulaNode implements FormulaNode {

        private final Long meterId;

        MeterFormulaNode(Long meterId) {
            this.meterId = meterId;
        }

        @Override
        public BigDecimal evaluate(Map<Long, BigDecimal> values, Set<Long> missingSourceIds) {
            BigDecimal value = values.get(meterId);
            if (value == null) {
                missingSourceIds.add(meterId);
                return BigDecimal.ZERO;
            }
            return value;
        }

        @Override
        public void collectSourceIds(Set<Long> sourceIds) {
            sourceIds.add(meterId);
        }
    }

    private static class UnaryFormulaNode implements FormulaNode {

        private final FormulaNode node;

        UnaryFormulaNode(FormulaNode node) {
            this.node = node;
        }

        @Override
        public BigDecimal evaluate(Map<Long, BigDecimal> values, Set<Long> missingSourceIds) {
            return node.evaluate(values, missingSourceIds).negate();
        }

        @Override
        public void collectSourceIds(Set<Long> sourceIds) {
            node.collectSourceIds(sourceIds);
        }
    }

    private static class BinaryFormulaNode implements FormulaNode {

        private final FormulaNode left;
        private final FormulaNode right;
        private final char operator;

        BinaryFormulaNode(FormulaNode left, FormulaNode right, char operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }

        @Override
        public BigDecimal evaluate(Map<Long, BigDecimal> values, Set<Long> missingSourceIds) {
            BigDecimal leftValue = left.evaluate(values, missingSourceIds);
            BigDecimal rightValue = right.evaluate(values, missingSourceIds);
            return switch (operator) {
                case '+' -> leftValue.add(rightValue);
                case '-' -> leftValue.subtract(rightValue);
                case '*' -> leftValue.multiply(rightValue);
                case '/' -> divide(leftValue, rightValue);
                default -> throw exception(ENERGY_METER_FORMULA_INVALID);
            };
        }

        @Override
        public void collectSourceIds(Set<Long> sourceIds) {
            left.collectSourceIds(sourceIds);
            right.collectSourceIds(sourceIds);
        }

        private BigDecimal divide(BigDecimal leftValue, BigDecimal rightValue) {
            if (rightValue.compareTo(BigDecimal.ZERO) == 0) {
                throw exception(ENERGY_METER_FORMULA_INVALID);
            }
            return leftValue.divide(rightValue, 12, RoundingMode.HALF_UP);
        }
    }

    private static class FormulaParser {

        private final String expression;
        private int index;

        FormulaParser(String expression) {
            this.expression = expression;
        }

        FormulaNode parse() {
            FormulaNode node = parseExpression();
            skipBlank();
            if (index != expression.length()) {
                throw exception(ENERGY_METER_FORMULA_INVALID);
            }
            return node;
        }

        private FormulaNode parseExpression() {
            FormulaNode node = parseTerm();
            while (true) {
                skipBlank();
                if (match('+')) {
                    node = new BinaryFormulaNode(node, parseTerm(), '+');
                } else if (match('-')) {
                    node = new BinaryFormulaNode(node, parseTerm(), '-');
                } else {
                    return node;
                }
            }
        }

        private FormulaNode parseTerm() {
            FormulaNode node = parseFactor();
            while (true) {
                skipBlank();
                if (match('*')) {
                    node = new BinaryFormulaNode(node, parseFactor(), '*');
                } else if (match('/')) {
                    node = new BinaryFormulaNode(node, parseFactor(), '/');
                } else {
                    return node;
                }
            }
        }

        private FormulaNode parseFactor() {
            skipBlank();
            if (match('+')) {
                return parseFactor();
            }
            if (match('-')) {
                return new UnaryFormulaNode(parseFactor());
            }
            if (match('(')) {
                FormulaNode node = parseExpression();
                skipBlank();
                if (!match(')')) {
                    throw exception(ENERGY_METER_FORMULA_INVALID);
                }
                return node;
            }
            if (startsWithIgnoreCase("METER")) {
                return parseMeterReference();
            }
            return parseNumber();
        }

        private FormulaNode parseMeterReference() {
            index += "METER".length();
            skipBlank();
            if (match(':')) {
                skipBlank();
                return new MeterFormulaNode(parseMeterId());
            }
            if (match('[')) {
                skipBlank();
                Long meterId = parseMeterId();
                skipBlank();
                if (!match(']')) {
                    throw exception(ENERGY_METER_FORMULA_INVALID);
                }
                return new MeterFormulaNode(meterId);
            }
            throw exception(ENERGY_METER_FORMULA_INVALID);
        }

        private Long parseMeterId() {
            int start = index;
            while (index < expression.length() && Character.isDigit(expression.charAt(index))) {
                index++;
            }
            if (start == index) {
                throw exception(ENERGY_METER_FORMULA_INVALID);
            }
            try {
                return Long.valueOf(expression.substring(start, index));
            } catch (NumberFormatException ex) {
                throw exception(ENERGY_METER_FORMULA_INVALID);
            }
        }

        private FormulaNode parseNumber() {
            int start = index;
            boolean hasDigit = false;
            boolean hasPoint = false;
            while (index < expression.length()) {
                char ch = expression.charAt(index);
                if (Character.isDigit(ch)) {
                    hasDigit = true;
                    index++;
                } else if (ch == '.' && !hasPoint) {
                    hasPoint = true;
                    index++;
                } else {
                    break;
                }
            }
            if (!hasDigit) {
                throw exception(ENERGY_METER_FORMULA_INVALID);
            }
            try {
                return new NumberFormulaNode(new BigDecimal(expression.substring(start, index)));
            } catch (NumberFormatException ex) {
                throw exception(ENERGY_METER_FORMULA_INVALID);
            }
        }

        private boolean match(char expected) {
            if (index < expression.length() && expression.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private boolean startsWithIgnoreCase(String keyword) {
            return index + keyword.length() <= expression.length()
                    && expression.regionMatches(true, index, keyword, 0, keyword.length());
        }

        private void skipBlank() {
            while (index < expression.length() && Character.isWhitespace(expression.charAt(index))) {
                index++;
            }
        }
    }
}
