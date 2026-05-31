package cn.iocoder.yudao.module.nexiot.energy.service.tariffperiod;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_PERIOD_DAY_TYPE_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_PERIOD_EFFECTIVE_RANGE_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_PERIOD_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_PERIOD_OVERLAP;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_PERIOD_SEASON_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_PERIOD_TIME_RANGE_INVALID;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodTemplateReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodTemplateRespVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.tariffperiod.EnergyTariffPeriodConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariffperiod.EnergyTariffPeriodDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariffperiod.EnergyTariffPeriodMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.holiday.NexiotEnergyHolidayService;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyTariffPeriodService {

    private static final String DEFAULT_CURRENCY_CODE = "CNY";
    private static final String DEFAULT_PERIOD_TYPE = "flat";
    private static final String COMMON_TEMPLATE_CODE = "commercial_24h_default";
    private static final String COMMON_TEMPLATE_REMARK = "常用24小时峰平谷模板，可按本地电价调整单价";
    public static final String DAY_TYPE_ALL = "all";
    public static final String DAY_TYPE_WORKDAY = "workday";
    public static final String DAY_TYPE_WEEKEND = "weekend";
    public static final String DAY_TYPE_HOLIDAY = "holiday";
    private static final int DEFAULT_SEASON_START_MONTH = 1;
    private static final int DEFAULT_SEASON_END_MONTH = 12;
    private static final int SECONDS_PER_DAY = 24 * 60 * 60;

    @Resource
    private EnergyTariffPeriodMapper tariffPeriodMapper;
    @Resource
    private NexiotEnergySiteService siteService;
    @Resource
    private NexiotEnergyHolidayService holidayService;

    public Long createTariffPeriod(EnergyTariffPeriodSaveReqVO createReqVO) {
        validateSite(createReqVO.getSiteId());
        validateDayType(createReqVO.getDayType());
        validateSeason(createReqVO.getSeasonStartMonth(), createReqVO.getSeasonEndMonth());
        validatePeriodTimeRange(createReqVO.getStartTime(), createReqVO.getEndTime());
        validateEffectiveTimeRange(createReqVO.getEffectiveStartTime(), createReqVO.getEffectiveEndTime());
        validateOverlap(null, createReqVO);
        EnergyTariffPeriodDO period = EnergyTariffPeriodConvert.INSTANCE.convert(createReqVO);
        fillDefaults(period);
        tariffPeriodMapper.insert(period);
        return period.getId();
    }

    public EnergyTariffPeriodTemplateRespVO applyCommonTemplate(EnergyTariffPeriodTemplateReqVO templateReqVO) {
        validateSite(templateReqVO.getSiteId());
        String energyType = templateReqVO.getEnergyType();
        String templateCode = templateReqVO.getTemplateCode() == null || templateReqVO.getTemplateCode().isBlank()
                ? COMMON_TEMPLATE_CODE : templateReqVO.getTemplateCode();
        List<EnergyTariffPeriodSaveReqVO> templateRows = buildCommonTemplate(templateReqVO.getSiteId(), energyType);
        templateRows.forEach(this::validateTemplateRow);

        int deletedCount = 0;
        if (Boolean.TRUE.equals(templateReqVO.getOverwrite())) {
            deletedCount = tariffPeriodMapper.deleteByTemplateScope(
                    templateReqVO.getSiteId(), energyType, DAY_TYPE_ALL,
                    DEFAULT_SEASON_START_MONTH, DEFAULT_SEASON_END_MONTH);
        } else {
            templateRows.forEach(row -> validateOverlap(null, row));
        }

        int createdCount = 0;
        for (EnergyTariffPeriodSaveReqVO row : templateRows) {
            EnergyTariffPeriodDO period = EnergyTariffPeriodConvert.INSTANCE.convert(row);
            fillDefaults(period);
            tariffPeriodMapper.insert(period);
            createdCount++;
        }

        EnergyTariffPeriodTemplateRespVO respVO = new EnergyTariffPeriodTemplateRespVO();
        respVO.setSiteId(templateReqVO.getSiteId());
        respVO.setEnergyType(energyType);
        respVO.setTemplateCode(templateCode);
        respVO.setTotalCount(templateRows.size());
        respVO.setDeletedCount(deletedCount);
        respVO.setCreatedCount(createdCount);
        return respVO;
    }

    public void updateTariffPeriod(EnergyTariffPeriodSaveReqVO updateReqVO) {
        validateTariffPeriodExists(updateReqVO.getId());
        validateSite(updateReqVO.getSiteId());
        validateDayType(updateReqVO.getDayType());
        validateSeason(updateReqVO.getSeasonStartMonth(), updateReqVO.getSeasonEndMonth());
        validatePeriodTimeRange(updateReqVO.getStartTime(), updateReqVO.getEndTime());
        validateEffectiveTimeRange(updateReqVO.getEffectiveStartTime(), updateReqVO.getEffectiveEndTime());
        validateOverlap(updateReqVO.getId(), updateReqVO);
        EnergyTariffPeriodDO updateObj = EnergyTariffPeriodConvert.INSTANCE.convert(updateReqVO);
        fillDefaults(updateObj);
        tariffPeriodMapper.updateById(updateObj);
    }

    public void deleteTariffPeriod(Long id) {
        validateTariffPeriodExists(id);
        tariffPeriodMapper.deleteById(id);
    }

    public EnergyTariffPeriodDO getTariffPeriod(Long id) {
        return validateTariffPeriodExists(id);
    }

    public PageResult<EnergyTariffPeriodDO> getTariffPeriodPage(EnergyTariffPeriodPageReqVO pageReqVO) {
        return tariffPeriodMapper.selectPage(pageReqVO);
    }

    public TariffPeriodResolution resolvePeriod(Long siteId, String energyType, LocalDateTime statTime) {
        if (energyType == null || statTime == null) {
            return null;
        }
        LocalDate statDate = statTime.toLocalDate();
        String resolvedDayType = resolveDayType(siteId, statDate);
        if (siteId != null) {
            TariffPeriodResolution siteResolution = matchPeriod(
                    tariffPeriodMapper.selectActiveBySiteIdAndEnergyType(siteId, energyType, statTime),
                    statDate,
                    statTime.toLocalTime(),
                    resolvedDayType);
            if (siteResolution != null) {
                return siteResolution;
            }
        }
        return matchPeriod(
                tariffPeriodMapper.selectActiveGlobal(energyType, statTime),
                statDate,
                statTime.toLocalTime(),
                resolvedDayType);
    }

    public String resolvePeriodType(Long siteId, String energyType, LocalDateTime statTime) {
        TariffPeriodResolution resolution = resolvePeriod(siteId, energyType, statTime);
        return resolution != null ? resolution.getPeriodType() : DEFAULT_PERIOD_TYPE;
    }

    public EnergyTariffPeriodDO validateTariffPeriodExists(Long id) {
        EnergyTariffPeriodDO period = tariffPeriodMapper.selectById(id);
        if (period == null) {
            throw exception(ENERGY_TARIFF_PERIOD_NOT_EXISTS);
        }
        return period;
    }

    private TariffPeriodResolution matchPeriod(List<EnergyTariffPeriodDO> periodList, LocalDate statDate,
                                               LocalTime statTime, String resolvedDayType) {
        if (periodList == null || periodList.isEmpty() || statTime == null || statDate == null) {
            return null;
        }
        return periodList.stream()
                .sorted(resolvePriorityComparator())
                .filter(item -> matchesDayType(item, resolvedDayType))
                .filter(item -> matchesSeason(item, statDate.getMonthValue()))
                .filter(item -> matchesTimeRange(item, statTime))
                .findFirst()
                .map(item -> new TariffPeriodResolution(
                        item.getPeriodType(),
                        item.getPeriodName(),
                        item.getPriceValue(),
                        item.getCurrencyCode()))
                .orElse(null);
    }

    private boolean matchesDayType(EnergyTariffPeriodDO period, String resolvedDayType) {
        String dayType = normalizeDayType(period.getDayType());
        return DAY_TYPE_ALL.equals(dayType) || Objects.equals(dayType, resolvedDayType);
    }

    private boolean matchesSeason(EnergyTariffPeriodDO period, int monthValue) {
        int startMonth = normalizeSeasonStartMonth(period.getSeasonStartMonth());
        int endMonth = normalizeSeasonEndMonth(period.getSeasonEndMonth());
        if (startMonth <= endMonth) {
            return monthValue >= startMonth && monthValue <= endMonth;
        }
        return monthValue >= startMonth || monthValue <= endMonth;
    }

    private boolean matchesTimeRange(EnergyTariffPeriodDO period, LocalTime statTime) {
        if (period.getStartTime() == null || period.getEndTime() == null || statTime == null) {
            return false;
        }
        if (period.getEndTime().isAfter(period.getStartTime())) {
            return !statTime.isBefore(period.getStartTime()) && statTime.isBefore(period.getEndTime());
        }
        return !statTime.isBefore(period.getStartTime()) || statTime.isBefore(period.getEndTime());
    }

    private void fillDefaults(EnergyTariffPeriodDO period) {
        if (period.getCurrencyCode() == null || period.getCurrencyCode().isBlank()) {
            period.setCurrencyCode(DEFAULT_CURRENCY_CODE);
        }
        if (period.getPeriodType() == null || period.getPeriodType().isBlank()) {
            period.setPeriodType(DEFAULT_PERIOD_TYPE);
        }
        if (period.getDayType() == null || period.getDayType().isBlank()) {
            period.setDayType(DAY_TYPE_ALL);
        }
        if (period.getSeasonStartMonth() == null) {
            period.setSeasonStartMonth(DEFAULT_SEASON_START_MONTH);
        }
        if (period.getSeasonEndMonth() == null) {
            period.setSeasonEndMonth(DEFAULT_SEASON_END_MONTH);
        }
    }

    private void validateTemplateRow(EnergyTariffPeriodSaveReqVO reqVO) {
        validateDayType(reqVO.getDayType());
        validateSeason(reqVO.getSeasonStartMonth(), reqVO.getSeasonEndMonth());
        validatePeriodTimeRange(reqVO.getStartTime(), reqVO.getEndTime());
        validateEffectiveTimeRange(reqVO.getEffectiveStartTime(), reqVO.getEffectiveEndTime());
    }

    private List<EnergyTariffPeriodSaveReqVO> buildCommonTemplate(Long siteId, String energyType) {
        return List.of(
                buildTemplateRow(siteId, energyType, "valley", "谷段 00:00-08:00",
                        LocalTime.of(0, 0), LocalTime.of(8, 0), new BigDecimal("0.3500")),
                buildTemplateRow(siteId, energyType, "flat", "平段 08:00-10:00",
                        LocalTime.of(8, 0), LocalTime.of(10, 0), new BigDecimal("0.6500")),
                buildTemplateRow(siteId, energyType, "peak", "峰段 10:00-12:00",
                        LocalTime.of(10, 0), LocalTime.of(12, 0), new BigDecimal("1.0500")),
                buildTemplateRow(siteId, energyType, "flat", "平段 12:00-14:00",
                        LocalTime.of(12, 0), LocalTime.of(14, 0), new BigDecimal("0.6500")),
                buildTemplateRow(siteId, energyType, "peak", "峰段 14:00-19:00",
                        LocalTime.of(14, 0), LocalTime.of(19, 0), new BigDecimal("1.0500")),
                buildTemplateRow(siteId, energyType, "flat", "平段 19:00-24:00",
                        LocalTime.of(19, 0), LocalTime.of(0, 0), new BigDecimal("0.6500"))
        );
    }

    private EnergyTariffPeriodSaveReqVO buildTemplateRow(Long siteId, String energyType, String periodType,
                                                         String periodName, LocalTime startTime, LocalTime endTime,
                                                         BigDecimal priceValue) {
        EnergyTariffPeriodSaveReqVO reqVO = new EnergyTariffPeriodSaveReqVO();
        reqVO.setSiteId(siteId);
        reqVO.setEnergyType(energyType);
        reqVO.setPeriodType(periodType);
        reqVO.setPeriodName(periodName);
        reqVO.setDayType(DAY_TYPE_ALL);
        reqVO.setSeasonStartMonth(DEFAULT_SEASON_START_MONTH);
        reqVO.setSeasonEndMonth(DEFAULT_SEASON_END_MONTH);
        reqVO.setStartTime(startTime);
        reqVO.setEndTime(endTime);
        reqVO.setPriceValue(priceValue);
        reqVO.setCurrencyCode(DEFAULT_CURRENCY_CODE);
        reqVO.setStatus(1);
        reqVO.setRemark(COMMON_TEMPLATE_REMARK);
        return reqVO;
    }

    private void validatePeriodTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null || endTime.equals(startTime)) {
            throw exception(ENERGY_TARIFF_PERIOD_TIME_RANGE_INVALID);
        }
    }

    private void validateEffectiveTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime != null && endTime != null && endTime.isBefore(startTime)) {
            throw exception(ENERGY_TARIFF_PERIOD_EFFECTIVE_RANGE_INVALID);
        }
    }

    private void validateDayType(String dayType) {
        String normalized = normalizeDayType(dayType);
        if (!DAY_TYPE_ALL.equals(normalized)
                && !DAY_TYPE_WORKDAY.equals(normalized)
                && !DAY_TYPE_WEEKEND.equals(normalized)
                && !DAY_TYPE_HOLIDAY.equals(normalized)) {
            throw exception(ENERGY_TARIFF_PERIOD_DAY_TYPE_INVALID);
        }
    }

    private void validateSeason(Integer startMonth, Integer endMonth) {
        int normalizedStartMonth = normalizeSeasonStartMonth(startMonth);
        int normalizedEndMonth = normalizeSeasonEndMonth(endMonth);
        if (normalizedStartMonth < 1 || normalizedStartMonth > 12
                || normalizedEndMonth < 1 || normalizedEndMonth > 12) {
            throw exception(ENERGY_TARIFF_PERIOD_SEASON_INVALID);
        }
    }

    private void validateOverlap(Long id, EnergyTariffPeriodSaveReqVO reqVO) {
        if (reqVO.getStatus() == null || reqVO.getStatus() != 1) {
            return;
        }
        List<EnergyTariffPeriodDO> existedList = tariffPeriodMapper.selectListBySiteIdAndEnergyType(
                reqVO.getSiteId(), reqVO.getEnergyType());
        for (EnergyTariffPeriodDO existed : existedList) {
            if (id != null && id.equals(existed.getId())) {
                continue;
            }
            if (existed.getStatus() == null || existed.getStatus() != 1) {
                continue;
            }
            if (!isEffectiveRangeOverlap(reqVO.getEffectiveStartTime(), reqVO.getEffectiveEndTime(),
                    existed.getEffectiveStartTime(), existed.getEffectiveEndTime())) {
                continue;
            }
            if (!isDayTypeOverlap(reqVO.getDayType(), existed.getDayType())) {
                continue;
            }
            if (!isSeasonOverlap(reqVO.getSeasonStartMonth(), reqVO.getSeasonEndMonth(),
                    existed.getSeasonStartMonth(), existed.getSeasonEndMonth())) {
                continue;
            }
            if (isTimeRangeOverlap(reqVO.getStartTime(), reqVO.getEndTime(),
                    existed.getStartTime(), existed.getEndTime())
                    && isSamePriority(reqVO, existed)) {
                throw exception(ENERGY_TARIFF_PERIOD_OVERLAP);
            }
        }
    }

    private boolean isSamePriority(EnergyTariffPeriodSaveReqVO reqVO, EnergyTariffPeriodDO existed) {
        return dayTypePriority(normalizeDayType(reqVO.getDayType())) == dayTypePriority(existed.getDayType())
                && seasonPriority(reqVO.getSeasonStartMonth(), reqVO.getSeasonEndMonth())
                == seasonPriority(existed.getSeasonStartMonth(), existed.getSeasonEndMonth());
    }

    private boolean isDayTypeOverlap(String dayType1, String dayType2) {
        String normalizedDayType1 = normalizeDayType(dayType1);
        String normalizedDayType2 = normalizeDayType(dayType2);
        if (Objects.equals(normalizedDayType1, normalizedDayType2)) {
            return true;
        }
        return DAY_TYPE_ALL.equals(normalizedDayType1) || DAY_TYPE_ALL.equals(normalizedDayType2);
    }

    private boolean isTimeRangeOverlap(LocalTime start1, LocalTime end1, LocalTime start2, LocalTime end2) {
        for (TimeSegment segment1 : splitTimeSegments(start1, end1)) {
            for (TimeSegment segment2 : splitTimeSegments(start2, end2)) {
                if (segment1.getStartSecond() < segment2.getEndSecond()
                        && segment2.getStartSecond() < segment1.getEndSecond()) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<TimeSegment> splitTimeSegments(LocalTime startTime, LocalTime endTime) {
        int startSecond = startTime.toSecondOfDay();
        int endSecond = endTime.toSecondOfDay();
        if (endSecond > startSecond) {
            return List.of(new TimeSegment(startSecond, endSecond));
        }
        List<TimeSegment> result = new ArrayList<>(2);
        result.add(new TimeSegment(startSecond, SECONDS_PER_DAY));
        result.add(new TimeSegment(0, endSecond));
        return result;
    }

    private boolean isEffectiveRangeOverlap(LocalDateTime start1, LocalDateTime end1,
                                            LocalDateTime start2, LocalDateTime end2) {
        LocalDateTime normalizedStart1 = start1 != null ? start1 : LocalDateTime.MIN;
        LocalDateTime normalizedEnd1 = end1 != null ? end1 : LocalDateTime.MAX;
        LocalDateTime normalizedStart2 = start2 != null ? start2 : LocalDateTime.MIN;
        LocalDateTime normalizedEnd2 = end2 != null ? end2 : LocalDateTime.MAX;
        return !normalizedStart1.isAfter(normalizedEnd2) && !normalizedStart2.isAfter(normalizedEnd1);
    }

    private boolean isSeasonOverlap(Integer startMonth1, Integer endMonth1, Integer startMonth2, Integer endMonth2) {
        for (int month = 1; month <= 12; month++) {
            if (matchesSeason(startMonth1, endMonth1, month) && matchesSeason(startMonth2, endMonth2, month)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesSeason(Integer startMonth, Integer endMonth, int monthValue) {
        int normalizedStartMonth = normalizeSeasonStartMonth(startMonth);
        int normalizedEndMonth = normalizeSeasonEndMonth(endMonth);
        if (normalizedStartMonth <= normalizedEndMonth) {
            return monthValue >= normalizedStartMonth && monthValue <= normalizedEndMonth;
        }
        return monthValue >= normalizedStartMonth || monthValue <= normalizedEndMonth;
    }

    private Comparator<EnergyTariffPeriodDO> resolvePriorityComparator() {
        return Comparator
                .comparingInt((EnergyTariffPeriodDO item) -> dayTypePriority(item.getDayType()))
                .reversed()
                .thenComparing(Comparator.comparingInt(
                        (EnergyTariffPeriodDO item) -> seasonPriority(item.getSeasonStartMonth(), item.getSeasonEndMonth()))
                        .reversed())
                .thenComparing(EnergyTariffPeriodDO::getEffectiveStartTime,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(EnergyTariffPeriodDO::getId, Comparator.nullsLast(Comparator.naturalOrder()));
    }

    private int dayTypePriority(String dayType) {
        String normalized = normalizeDayType(dayType);
        if (DAY_TYPE_HOLIDAY.equals(normalized)) {
            return 3;
        }
        if (DAY_TYPE_WORKDAY.equals(normalized) || DAY_TYPE_WEEKEND.equals(normalized)) {
            return 2;
        }
        return 1;
    }

    private int seasonPriority(Integer startMonth, Integer endMonth) {
        return isAllYear(startMonth, endMonth) ? 1 : 2;
    }

    private boolean isAllYear(Integer startMonth, Integer endMonth) {
        return normalizeSeasonStartMonth(startMonth) == DEFAULT_SEASON_START_MONTH
                && normalizeSeasonEndMonth(endMonth) == DEFAULT_SEASON_END_MONTH;
    }

    private int normalizeSeasonStartMonth(Integer startMonth) {
        return startMonth != null ? startMonth : DEFAULT_SEASON_START_MONTH;
    }

    private int normalizeSeasonEndMonth(Integer endMonth) {
        return endMonth != null ? endMonth : DEFAULT_SEASON_END_MONTH;
    }

    private String normalizeDayType(String dayType) {
        return dayType == null || dayType.isBlank() ? DAY_TYPE_ALL : dayType;
    }

    private String resolveDayType(Long siteId, LocalDate statDate) {
        String dayType = holidayService.resolveDayType(siteId, statDate);
        if (dayType != null && !dayType.isBlank()) {
            return dayType;
        }
        return statDate.getDayOfWeek().getValue() >= 6 ? DAY_TYPE_WEEKEND : DAY_TYPE_WORKDAY;
    }

    private void validateSite(Long siteId) {
        if (siteId != null) {
            siteService.validateSiteExists(siteId);
        }
    }

    @Data
    @AllArgsConstructor
    public static class TariffPeriodResolution {

        private String periodType;
        private String periodName;
        private BigDecimal priceValue;
        private String currencyCode;
    }

    @Data
    @AllArgsConstructor
    private static class TimeSegment {

        private int startSecond;
        private int endSecond;
    }
}
