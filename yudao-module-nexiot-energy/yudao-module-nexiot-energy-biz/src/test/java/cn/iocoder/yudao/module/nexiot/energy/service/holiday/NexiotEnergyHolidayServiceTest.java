package cn.iocoder.yudao.module.nexiot.energy.service.holiday;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayImportReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayImportRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidaySaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.holiday.vo.EnergyHolidayTemplateImportReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.holiday.EnergyHolidayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.holiday.EnergyHolidayMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import cn.iocoder.yudao.module.nexiot.energy.service.tariffperiod.NexiotEnergyTariffPeriodService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_HOLIDAY_DATE_DUPLICATE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NexiotEnergyHolidayServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyHolidayService service;

    @Mock
    private EnergyHolidayMapper holidayMapper;

    @Mock
    private NexiotEnergySiteService siteService;

    @Test
    void resolveDayType_whenSiteSpecificExists_shouldOverrideGlobal() {
        LocalDate holidayDate = LocalDate.of(2026, 10, 1);
        when(holidayMapper.selectActiveBySiteIdAndDate(1L, holidayDate))
                .thenReturn(buildHoliday(1L, holidayDate, NexiotEnergyTariffPeriodService.DAY_TYPE_WORKDAY));

        String dayType = service.resolveDayType(1L, holidayDate);

        assertEquals(NexiotEnergyTariffPeriodService.DAY_TYPE_WORKDAY, dayType);
    }

    @Test
    void resolveDayType_whenNoCalendar_shouldFallbackWeekend() {
        LocalDate weekendDate = LocalDate.of(2026, 10, 3);
        when(holidayMapper.selectActiveBySiteIdAndDate(1L, weekendDate)).thenReturn(null);
        when(holidayMapper.selectActiveGlobalByDate(weekendDate)).thenReturn(null);

        String dayType = service.resolveDayType(1L, weekendDate);

        assertEquals(NexiotEnergyTariffPeriodService.DAY_TYPE_WEEKEND, dayType);
    }

    @Test
    void createHoliday_whenDuplicateDate_shouldThrowException() {
        EnergyHolidaySaveReqVO reqVO = new EnergyHolidaySaveReqVO();
        reqVO.setSiteId(1L);
        reqVO.setHolidayDate(LocalDate.of(2026, 10, 1));
        reqVO.setDayType(NexiotEnergyTariffPeriodService.DAY_TYPE_HOLIDAY);
        reqVO.setStatus(1);

        when(siteService.validateSiteExists(1L)).thenReturn(EnergySiteDO.builder().id(1L).build());
        when(holidayMapper.selectListBySiteIdAndDate(1L, reqVO.getHolidayDate()))
                .thenReturn(List.of(buildHoliday(
                        1L, reqVO.getHolidayDate(), NexiotEnergyTariffPeriodService.DAY_TYPE_HOLIDAY)));

        assertServiceException(() -> service.createHoliday(reqVO), ENERGY_HOLIDAY_DATE_DUPLICATE);
    }

    @Test
    void importChinaHolidayTemplate_when2026_shouldInsertHolidaysAndWorkdays() {
        EnergyHolidayImportReqVO reqVO = new EnergyHolidayImportReqVO();
        reqVO.setYear(2026);
        reqVO.setOverwrite(true);

        when(holidayMapper.selectListBySiteIdAndDate(isNull(), any(LocalDate.class))).thenReturn(List.of());

        EnergyHolidayImportRespVO respVO = service.importChinaHolidayTemplate(reqVO);

        assertEquals(39, respVO.getTotalCount());
        assertEquals(39, respVO.getCreatedCount());
        assertEquals(0, respVO.getUpdatedCount());
        assertEquals(0, respVO.getSkippedCount());
        verify(holidayMapper, times(39)).insert(any(EnergyHolidayDO.class));
    }

    @Test
    void importHolidayTemplate_whenUserCsvRows_shouldUpsertRows() {
        EnergyHolidayTemplateImportReqVO reqVO = new EnergyHolidayTemplateImportReqVO();
        reqVO.setYear(2027);
        reqVO.setOverwrite(true);
        EnergyHolidayTemplateImportReqVO.Row holidayRow = new EnergyHolidayTemplateImportReqVO.Row();
        holidayRow.setHolidayDate(LocalDate.of(2027, 1, 1));
        holidayRow.setDayType(NexiotEnergyTariffPeriodService.DAY_TYPE_HOLIDAY);
        holidayRow.setHolidayName("元旦");
        EnergyHolidayTemplateImportReqVO.Row workdayRow = new EnergyHolidayTemplateImportReqVO.Row();
        workdayRow.setHolidayDate(LocalDate.of(2027, 1, 4));
        workdayRow.setDayType(NexiotEnergyTariffPeriodService.DAY_TYPE_WORKDAY);
        workdayRow.setHolidayName("元旦补班");
        reqVO.setRows(List.of(holidayRow, workdayRow));

        when(holidayMapper.selectListBySiteIdAndDate(isNull(), any(LocalDate.class))).thenReturn(List.of());

        EnergyHolidayImportRespVO respVO = service.importHolidayTemplate(reqVO);

        assertEquals(2, respVO.getTotalCount());
        assertEquals(2, respVO.getCreatedCount());
        assertEquals(0, respVO.getUpdatedCount());
        verify(holidayMapper, times(2)).insert(any(EnergyHolidayDO.class));
    }

    private EnergyHolidayDO buildHoliday(Long siteId, LocalDate holidayDate, String dayType) {
        return EnergyHolidayDO.builder()
                .id(1L)
                .siteId(siteId)
                .holidayDate(holidayDate)
                .dayType(dayType)
                .holidayName("测试")
                .status(1)
                .build();
    }
}
