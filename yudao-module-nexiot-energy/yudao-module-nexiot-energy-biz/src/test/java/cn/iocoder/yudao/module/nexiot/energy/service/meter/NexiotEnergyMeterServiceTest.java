package cn.iocoder.yudao.module.nexiot.energy.service.meter;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterBalanceReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterBalanceRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterDetailRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterFormulaReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterFormulaRespVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterReadingCorrectionReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meter.vo.EnergyMeterReadingCorrectionRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterHourDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tsdb.EnergyPointDataDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterHourMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.item.EnergyItemMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.site.EnergySiteMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tsdb.EnergyPointDataMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.aggregate.NexiotEnergyAggregateService;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class NexiotEnergyMeterServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyMeterService service;

    @Mock
    private EnergyMeterMapper meterMapper;
    @Mock
    private EnergyMeterHourMapper meterHourMapper;
    @Mock
    private EnergyMeterDayMapper meterDayMapper;
    @Mock
    private EnergyMeterMonthMapper meterMonthMapper;
    @Mock
    private EnergyPointDataMapper pointDataMapper;
    @Mock
    private EnergySiteMapper siteMapper;
    @Mock
    private EnergySpaceMapper spaceMapper;
    @Mock
    private EnergyItemMapper itemMapper;
    @Mock
    private EnergyMeterPointMapper meterPointMapper;
    @Mock
    private NexiotEnergySiteService siteService;
    @Mock
    private NexiotEnergyAggregateService aggregateService;

    @Test
    void getMeterBalance_whenDayDataExists_shouldCalculateLossAndWarnRows() {
        LocalDate startDate = LocalDate.of(2026, 4, 1);
        LocalDate endDate = LocalDate.of(2026, 4, 2);
        EnergyMeterDO parent = EnergyMeterDO.builder()
                .id(1L)
                .siteId(10L)
                .meterName("园区总表")
                .energyType("electricity")
                .unit("kWh")
                .lossRateWarnThreshold(new BigDecimal("5"))
                .build();
        when(meterMapper.selectById(1L)).thenReturn(parent);
        when(meterMapper.selectListByParentMeterId(1L, 1)).thenReturn(List.of(
                buildMeter(2L, "electricity"),
                buildMeter(3L, "electricity"),
                buildMeter(4L, "water")));
        when(meterDayMapper.selectListByMeterIdAndDateRange(1L, startDate, endDate)).thenReturn(List.of(
                buildDay(1L, startDate, "100"),
                buildDay(1L, endDate, "100")));
        when(meterDayMapper.selectListByMeterIdAndDateRange(2L, startDate, endDate)).thenReturn(List.of(
                buildDay(2L, startDate, "80"),
                buildDay(2L, endDate, "95")));
        when(meterDayMapper.selectListByMeterIdAndDateRange(3L, startDate, endDate)).thenReturn(List.of(
                buildDay(3L, startDate, "10")));

        EnergyMeterBalanceRespVO result = service.getMeterBalance(buildReq(startDate, endDate));

        assertEquals(new BigDecimal("200.00000000"), result.getTotalUsage());
        assertEquals(new BigDecimal("185.00000000"), result.getSubUsage());
        assertEquals(new BigDecimal("15.00000000"), result.getLossValue());
        assertEquals(new BigDecimal("7.5000"), result.getLossRate());
        assertTrue(result.getWarnStatus());
        assertEquals(2, result.getRows().size());
        assertEquals(new BigDecimal("10.0000"), result.getRows().get(0).getLossRate());
        assertTrue(result.getRows().get(0).getWarnStatus());
        assertEquals(new BigDecimal("5.0000"), result.getRows().get(1).getLossRate());
        assertFalse(result.getRows().get(1).getWarnStatus());
    }

    @Test
    void previewMeterFormula_whenDayDataExists_shouldEvaluateFormulaAndMissingRows() {
        LocalDate startDate = LocalDate.of(2026, 4, 1);
        LocalDate endDate = LocalDate.of(2026, 4, 2);
        EnergyMeterDO virtualMeter = EnergyMeterDO.builder()
                .id(1L)
                .siteId(10L)
                .meterName("虚拟生产线")
                .meterRole("virtual")
                .formulaExpression("METER:2 + METER:3 * 0.5")
                .energyType("electricity")
                .unit("kWh")
                .build();
        when(meterMapper.selectById(1L)).thenReturn(virtualMeter);
        when(meterMapper.selectBatchIds(anyCollection())).thenReturn(List.of(
                buildMeter(2L, "electricity"),
                buildMeter(3L, "electricity")));
        when(meterDayMapper.selectListByMeterIdAndDateRange(2L, startDate, endDate)).thenReturn(List.of(
                buildDay(2L, startDate, "100"),
                buildDay(2L, endDate, "60")));
        when(meterDayMapper.selectListByMeterIdAndDateRange(3L, startDate, endDate)).thenReturn(List.of(
                buildDay(3L, startDate, "50")));

        EnergyMeterFormulaRespVO result = service.previewMeterFormula(buildFormulaReq(startDate, endDate));

        assertEquals(new BigDecimal("185.00000000"), result.getTotalUsageValue());
        assertEquals(2, result.getRows().size());
        assertEquals(new BigDecimal("125.00000000"), result.getRows().get(0).getUsageValue());
        assertEquals(0, result.getRows().get(0).getMissingSourceCount());
        assertEquals(new BigDecimal("60.00000000"), result.getRows().get(1).getUsageValue());
        assertEquals(1, result.getRows().get(1).getMissingSourceCount());
        assertEquals(1, result.getMissingDataCount());
        assertEquals(1, result.getQualityWarnCount());
    }

    @Test
    void materializeMeterFormula_whenDayDataExists_shouldUpsertVirtualAggregate() {
        LocalDate statDate = LocalDate.of(2026, 4, 1);
        EnergyMeterDO virtualMeter = EnergyMeterDO.builder()
                .id(1L)
                .siteId(10L)
                .meterName("虚拟表")
                .meterRole("virtual")
                .formulaExpression("METER:2 - METER:3")
                .energyType("electricity")
                .unit("kWh")
                .build();
        virtualMeter.setTenantId(100L);
        when(meterMapper.selectById(1L)).thenReturn(virtualMeter);
        when(meterMapper.selectBatchIds(anyCollection())).thenReturn(List.of(
                buildMeter(2L, "electricity"),
                buildMeter(3L, "electricity")));
        when(meterDayMapper.selectListByMeterIdAndDateRange(2L, statDate, statDate)).thenReturn(List.of(
                buildDay(2L, statDate, "100")));
        when(meterDayMapper.selectListByMeterIdAndDateRange(3L, statDate, statDate)).thenReturn(List.of(
                buildDay(3L, statDate, "45")));
        ArgumentCaptor<EnergyMeterDayDO> captor = ArgumentCaptor.forClass(EnergyMeterDayDO.class);
        when(meterDayMapper.insert(captor.capture())).thenReturn(1);

        EnergyMeterFormulaRespVO result = service.materializeMeterFormula(buildFormulaReq(statDate, statDate));

        assertTrue(result.getMaterialized());
        assertEquals(1, result.getMaterializedCount());
        EnergyMeterDayDO saved = captor.getValue();
        assertEquals(1L, saved.getMeterId());
        assertEquals(100L, saved.getTenantId());
        assertEquals(statDate, saved.getStatDate());
        assertEquals(new BigDecimal("55.00000000"), saved.getUsageValue());
        assertEquals(0, saved.getQualityStatus());
        verify(meterDayMapper).insert(saved);
    }

    @Test
    void correctMeterReading_whenValidReq_shouldInsertManualCorrectionPointData() {
        LocalDateTime sampleTime = LocalDateTime.of(2026, 5, 30, 9, 2, 43);
        EnergyMeterDO meter = buildMeter(1L, "electricity");
        meter.setTenantId(100L);
        meter.setUnit("kWh");
        when(meterMapper.selectById(1L)).thenReturn(meter);
        when(meterPointMapper.selectByIdAndMeterId(10L, 1L)).thenReturn(buildTotalizerPoint(10L));
        when(siteMapper.selectById(10L)).thenReturn(EnergySiteDO.builder()
                .id(10L)
                .timezone("Asia/Shanghai")
                .build());
        ArgumentCaptor<EnergyPointDataDO> captor = ArgumentCaptor.forClass(EnergyPointDataDO.class);
        when(pointDataMapper.insert(captor.capture())).thenAnswer(invocation -> {
            captor.getValue().setId(200L);
            return 1;
        });
        EnergyMeterReadingCorrectionReqVO reqVO = new EnergyMeterReadingCorrectionReqVO();
        reqVO.setMeterId(1L);
        reqVO.setPointId(10L);
        reqVO.setReadingValue(new BigDecimal("123.456"));
        reqVO.setSampleTime(sampleTime);
        reqVO.setCorrectionType("initialize");
        reqVO.setRemark("现场初始化");

        EnergyMeterReadingCorrectionRespVO result = service.correctMeterReading(reqVO);

        EnergyPointDataDO saved = captor.getValue();
        assertEquals(100L, saved.getTenantId());
        assertEquals(10L, saved.getSiteId());
        assertEquals(1L, saved.getMeterId());
        assertEquals(10L, saved.getPointId());
        assertEquals("totalEnergy", saved.getPropertyCode());
        assertEquals("totalEnergy", saved.getMetricCode());
        assertEquals(sampleTime, saved.getSampleTime());
        assertEquals(LocalDateTime.of(2026, 5, 30, 1, 2, 43), saved.getSampleTimeUtc());
        assertEquals(480, saved.getUtcOffsetMinutes());
        assertEquals(new BigDecimal("123.45600000"), saved.getNormalizedValue());
        assertEquals("manual_initialize", saved.getSourceType());
        assertTrue(saved.getExtraJson().contains("\"correctionType\":\"initialize\""));
        assertEquals(200L, result.getPointDataId());
        assertEquals("manual_initialize", result.getSourceType());
        assertTrue(result.getAggregationRefreshed());
        verify(aggregateService).refreshBySample(1L, sampleTime);
    }

    @Test
    void getMeterDetail_whenCorrectionDataExists_shouldReturnReadingCorrections() {
        EnergyMeterDO meter = buildMeter(1L, "electricity");
        meter.setTenantId(100L);
        meter.setMeterCode("METER-001");
        meter.setMeterName("一楼总表");
        meter.setUnit("kWh");
        when(meterMapper.selectById(1L)).thenReturn(meter);
        when(siteMapper.selectById(10L)).thenReturn(EnergySiteDO.builder()
                .id(10L)
                .name("一号园区")
                .timezone("Asia/Shanghai")
                .build());
        when(meterPointMapper.selectListByMeterId(1L)).thenReturn(List.of(buildTotalizerPoint(10L)));
        when(pointDataMapper.countByMeterIdAndTimeRange(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(2L);
        when(pointDataMapper.countWarnByMeterIdAndTimeRange(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(meterHourMapper.selectLatestByMeterId(1L)).thenReturn(EnergyMeterHourDO.builder()
                .meterId(1L)
                .statTime(LocalDateTime.now().minusHours(1))
                .qualityStatus(0)
                .build());
        when(meterHourMapper.countWarnByMeterIdAndTimeRange(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(meterDayMapper.selectListByMeterIdAndDateRange(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());
        when(meterMonthMapper.selectListByMeterIdAndMonthRange(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(List.of());
        when(pointDataMapper.selectReadingCorrectionList(1L, 10)).thenReturn(List.of(EnergyPointDataDO.builder()
                .id(200L)
                .meterId(1L)
                .pointId(10L)
                .propertyCode("totalEnergy")
                .metricCode("totalEnergy")
                .normalizedValue(new BigDecimal("123.45600000"))
                .sampleTime(LocalDateTime.of(2026, 5, 30, 9, 2, 43))
                .sourceType("manual_initialize")
                .sourceTraceId("meter:1:point:10:2026-05-30T09:02:43")
                .extraJson("{\"correctionType\":\"initialize\",\"remark\":\"现场初始化\"}")
                .build()));

        EnergyMeterDetailRespVO result = service.getMeterDetail(1L);

        assertEquals(1, result.getReadingCorrections().size());
        EnergyMeterDetailRespVO.ReadingCorrectionRecord record = result.getReadingCorrections().get(0);
        assertEquals(200L, record.getId());
        assertEquals(10L, record.getPointId());
        assertEquals(new BigDecimal("123.45600000"), record.getReadingValue());
        assertEquals("manual_initialize", record.getSourceType());
        assertEquals("{\"correctionType\":\"initialize\",\"remark\":\"现场初始化\"}", record.getExtraJson());
        assertEquals("no_reading", result.getAccessHealthStatus());
    }

    private EnergyMeterBalanceReqVO buildReq(LocalDate startDate, LocalDate endDate) {
        EnergyMeterBalanceReqVO reqVO = new EnergyMeterBalanceReqVO();
        reqVO.setSiteId(10L);
        reqVO.setParentMeterId(1L);
        reqVO.setEnergyType("electricity");
        reqVO.setStatGranularity("day");
        reqVO.setStartDate(startDate);
        reqVO.setEndDate(endDate);
        return reqVO;
    }

    private EnergyMeterFormulaReqVO buildFormulaReq(LocalDate startDate, LocalDate endDate) {
        EnergyMeterFormulaReqVO reqVO = new EnergyMeterFormulaReqVO();
        reqVO.setMeterId(1L);
        reqVO.setStatGranularity("day");
        reqVO.setStartDate(startDate);
        reqVO.setEndDate(endDate);
        return reqVO;
    }

    private EnergyMeterDO buildMeter(Long id, String energyType) {
        return EnergyMeterDO.builder()
                .id(id)
                .siteId(10L)
                .energyType(energyType)
                .build();
    }

    private EnergyMeterPointDO buildTotalizerPoint(Long id) {
        return EnergyMeterPointDO.builder()
                .id(id)
                .meterId(1L)
                .propertyCode("totalEnergy")
                .metricCode("totalEnergy")
                .isTotalizer(true)
                .status(1)
                .build();
    }

    private EnergyMeterDayDO buildDay(Long meterId, LocalDate statDate, String usageValue) {
        return EnergyMeterDayDO.builder()
                .meterId(meterId)
                .statDate(statDate)
                .usageValue(new BigDecimal(usageValue))
                .build();
    }
}
