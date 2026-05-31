package cn.iocoder.yudao.module.nexiot.energy.service.tariffperiod;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodTemplateReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariffperiod.vo.EnergyTariffPeriodTemplateRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariffperiod.EnergyTariffPeriodDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariffperiod.EnergyTariffPeriodMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.holiday.NexiotEnergyHolidayService;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_PERIOD_OVERLAP;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class NexiotEnergyTariffPeriodServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyTariffPeriodService service;

    @Mock
    private EnergyTariffPeriodMapper tariffPeriodMapper;

    @Mock
    private NexiotEnergySiteService siteService;

    @Mock
    private NexiotEnergyHolidayService holidayService;

    @Test
    void resolvePeriod_whenCrossMidnight_shouldMatchBothSides() {
        EnergyTariffPeriodDO period = buildPeriod(
                1L, "electricity", "valley", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL,
                1, 12, LocalTime.of(22, 0), LocalTime.of(6, 0));
        when(tariffPeriodMapper.selectActiveBySiteIdAndEnergyType(eq(1L), eq("electricity"), any(LocalDateTime.class)))
                .thenReturn(List.of(period));

        NexiotEnergyTariffPeriodService.TariffPeriodResolution nightResolution =
                service.resolvePeriod(1L, "electricity", LocalDateTime.of(2026, 4, 20, 23, 30));
        NexiotEnergyTariffPeriodService.TariffPeriodResolution morningResolution =
                service.resolvePeriod(1L, "electricity", LocalDateTime.of(2026, 4, 21, 2, 0));

        assertNotNull(nightResolution);
        assertEquals("valley", nightResolution.getPeriodType());
        assertNotNull(morningResolution);
        assertEquals("valley", morningResolution.getPeriodType());
    }

    @Test
    void createTariffPeriod_whenCrossMidnightOverlap_shouldThrowException() {
        EnergyTariffPeriodSaveReqVO reqVO = buildSaveReq(
                1L, "electricity", "peak", "Morning Peak",
                NexiotEnergyTariffPeriodService.DAY_TYPE_ALL, 1, 12,
                LocalTime.of(5, 0), LocalTime.of(8, 0));

        when(siteService.validateSiteExists(1L)).thenReturn(EnergySiteDO.builder().id(1L).build());
        when(tariffPeriodMapper.selectListBySiteIdAndEnergyType(1L, "electricity"))
                .thenReturn(List.of(buildPeriod(
                        1L, "electricity", "valley", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL,
                        1, 12, LocalTime.of(22, 0), LocalTime.of(6, 0))));

        assertServiceException(() -> service.createTariffPeriod(reqVO), ENERGY_TARIFF_PERIOD_OVERLAP);

        verify(tariffPeriodMapper, never()).insert(any(EnergyTariffPeriodDO.class));
    }

    @Test
    void resolvePeriod_whenHolidaySpecificRuleExists_shouldPreferHolidayRule() {
        when(holidayService.resolveDayType(1L, LocalDate.of(2026, 10, 1)))
                .thenReturn(NexiotEnergyTariffPeriodService.DAY_TYPE_HOLIDAY);
        when(tariffPeriodMapper.selectActiveBySiteIdAndEnergyType(eq(1L), eq("electricity"), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        buildPeriod(1L, "electricity", "flat", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL,
                                1, 12, LocalTime.of(8, 0), LocalTime.of(12, 0)),
                        buildPeriod(1L, "electricity", "peak", NexiotEnergyTariffPeriodService.DAY_TYPE_HOLIDAY,
                                1, 12, LocalTime.of(8, 0), LocalTime.of(12, 0))));

        NexiotEnergyTariffPeriodService.TariffPeriodResolution resolution =
                service.resolvePeriod(1L, "electricity", LocalDateTime.of(2026, 10, 1, 9, 0));

        assertNotNull(resolution);
        assertEquals("peak", resolution.getPeriodType());
    }

    @Test
    void resolvePeriod_whenSeasonalRuleExists_shouldPreferSeasonalRule() {
        when(tariffPeriodMapper.selectActiveBySiteIdAndEnergyType(eq(1L), eq("electricity"), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        buildPeriod(1L, "electricity", "flat", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL,
                                1, 12, LocalTime.of(8, 0), LocalTime.of(12, 0)),
                        buildPeriod(1L, "electricity", "peak", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL,
                                6, 8, LocalTime.of(8, 0), LocalTime.of(12, 0))));

        NexiotEnergyTariffPeriodService.TariffPeriodResolution resolution =
                service.resolvePeriod(1L, "electricity", LocalDateTime.of(2026, 7, 15, 9, 0));

        assertNotNull(resolution);
        assertEquals("peak", resolution.getPeriodType());
    }

    @Test
    void createTariffPeriod_whenGenericAndSpecificOverlap_shouldAllowCreate() {
        EnergyTariffPeriodSaveReqVO reqVO = buildSaveReq(
                1L, "electricity", "peak", "Summer Peak",
                NexiotEnergyTariffPeriodService.DAY_TYPE_ALL, 6, 8,
                LocalTime.of(8, 0), LocalTime.of(12, 0));

        when(siteService.validateSiteExists(1L)).thenReturn(EnergySiteDO.builder().id(1L).build());
        when(tariffPeriodMapper.selectListBySiteIdAndEnergyType(1L, "electricity"))
                .thenReturn(List.of(buildPeriod(
                        1L, "electricity", "flat", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL,
                        1, 12, LocalTime.of(8, 0), LocalTime.of(12, 0))));
        when(tariffPeriodMapper.insert(any(EnergyTariffPeriodDO.class))).thenAnswer(invocation -> {
            EnergyTariffPeriodDO period = invocation.getArgument(0);
            period.setId(99L);
            return 1;
        });

        Long id = assertDoesNotThrow(() -> service.createTariffPeriod(reqVO));

        assertEquals(99L, id);
        verify(tariffPeriodMapper).insert(any(EnergyTariffPeriodDO.class));
    }

    @Test
    void createTariffPeriod_whenSamePrioritySeasonOverlap_shouldThrowException() {
        EnergyTariffPeriodSaveReqVO reqVO = buildSaveReq(
                1L, "electricity", "peak", "Late Summer Peak",
                NexiotEnergyTariffPeriodService.DAY_TYPE_ALL, 7, 9,
                LocalTime.of(8, 0), LocalTime.of(12, 0));

        when(siteService.validateSiteExists(1L)).thenReturn(EnergySiteDO.builder().id(1L).build());
        when(tariffPeriodMapper.selectListBySiteIdAndEnergyType(1L, "electricity"))
                .thenReturn(List.of(buildPeriod(
                        1L, "electricity", "flat", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL,
                        6, 8, LocalTime.of(8, 0), LocalTime.of(12, 0))));

        assertServiceException(() -> service.createTariffPeriod(reqVO), ENERGY_TARIFF_PERIOD_OVERLAP);
        verify(tariffPeriodMapper, never()).insert(any(EnergyTariffPeriodDO.class));
    }

    @Test
    void applyCommonTemplate_whenOverwrite_shouldReplaceGenericElectricityRules() {
        EnergyTariffPeriodTemplateReqVO reqVO = new EnergyTariffPeriodTemplateReqVO();
        reqVO.setSiteId(1L);
        reqVO.setEnergyType("electricity");
        reqVO.setOverwrite(true);

        when(siteService.validateSiteExists(1L)).thenReturn(EnergySiteDO.builder().id(1L).build());
        when(tariffPeriodMapper.deleteByTemplateScope(
                1L, "electricity", NexiotEnergyTariffPeriodService.DAY_TYPE_ALL, 1, 12))
                .thenReturn(3);

        EnergyTariffPeriodTemplateRespVO respVO = service.applyCommonTemplate(reqVO);

        assertEquals(6, respVO.getTotalCount());
        assertEquals(6, respVO.getCreatedCount());
        assertEquals(3, respVO.getDeletedCount());
        verify(tariffPeriodMapper, times(6)).insert(any(EnergyTariffPeriodDO.class));
    }

    private EnergyTariffPeriodSaveReqVO buildSaveReq(Long siteId, String energyType, String periodType,
                                                     String periodName, String dayType,
                                                     Integer seasonStartMonth, Integer seasonEndMonth,
                                                     LocalTime startTime, LocalTime endTime) {
        EnergyTariffPeriodSaveReqVO reqVO = new EnergyTariffPeriodSaveReqVO();
        reqVO.setSiteId(siteId);
        reqVO.setEnergyType(energyType);
        reqVO.setPeriodType(periodType);
        reqVO.setPeriodName(periodName);
        reqVO.setDayType(dayType);
        reqVO.setSeasonStartMonth(seasonStartMonth);
        reqVO.setSeasonEndMonth(seasonEndMonth);
        reqVO.setStartTime(startTime);
        reqVO.setEndTime(endTime);
        reqVO.setPriceValue(new BigDecimal("1.2"));
        reqVO.setStatus(1);
        return reqVO;
    }

    private EnergyTariffPeriodDO buildPeriod(Long siteId, String energyType, String periodType,
                                             String dayType, Integer seasonStartMonth, Integer seasonEndMonth,
                                             LocalTime startTime, LocalTime endTime) {
        return EnergyTariffPeriodDO.builder()
                .id(10L)
                .siteId(siteId)
                .energyType(energyType)
                .periodType(periodType)
                .periodName(periodType)
                .dayType(dayType)
                .seasonStartMonth(seasonStartMonth)
                .seasonEndMonth(seasonEndMonth)
                .startTime(startTime)
                .endTime(endTime)
                .priceValue(BigDecimal.ONE)
                .status(1)
                .build();
    }
}
