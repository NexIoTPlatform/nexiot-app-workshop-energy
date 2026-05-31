package cn.iocoder.yudao.module.nexiot.energy.service.aggregate;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterHourDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tsdb.EnergyPointDataDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tsdb.EnergyPointDataMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.carbon.NexiotEnergyCarbonFactorService;
import cn.iocoder.yudao.module.nexiot.energy.service.tariff.NexiotEnergyTariffPolicyService;
import cn.iocoder.yudao.module.nexiot.energy.service.tariffperiod.NexiotEnergyTariffPeriodService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

class NexiotEnergyAggregateServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyAggregateService service;

    @Mock
    private EnergyPointDataMapper pointDataMapper;

    @Mock
    private EnergyMeterPointMapper meterPointMapper;

    @Mock
    private NexiotEnergyTariffPolicyService tariffPolicyService;

    @Mock
    private NexiotEnergyCarbonFactorService carbonFactorService;

    @Mock
    private NexiotEnergyTariffPeriodService tariffPeriodService;

    @BeforeEach
    void setUp() {
        when(tariffPolicyService.calculateUsageCost(any(), any(), any(), any(), any())).thenReturn(BigDecimal.ZERO);
        when(carbonFactorService.resolveFactor(any(), any(), any())).thenReturn(BigDecimal.ZERO);
        when(tariffPeriodService.resolvePeriod(any(), any(), any())).thenReturn(null);
    }

    @Test
    void calculateHourAggregate_whenDirect_shouldSumSamples() throws Exception {
        LocalDateTime statTime = LocalDateTime.of(2026, 4, 20, 10, 0);
        when(pointDataMapper.selectListByMeterIdAndTimeRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        buildPointData(100L, statTime.plusMinutes(5), "1"),
                        buildPointData(100L, statTime.plusMinutes(20), "2"),
                        buildPointData(100L, statTime.plusMinutes(40), "3")));
        when(meterPointMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(buildPoint(100L, "usage", false, "usage")));

        EnergyMeterHourDO result = invokeCalculateHourAggregate(buildMeter("direct"), statTime);

        assertEquals(new BigDecimal("6.00000000"), result.getUsageValue());
        assertEquals(0, result.getQualityStatus());
    }

    @Test
    void calculateHourAggregate_whenDeltaReset_shouldAccumulatePositiveDiffs() throws Exception {
        LocalDateTime statTime = LocalDateTime.of(2026, 4, 20, 10, 0);
        when(pointDataMapper.selectListByMeterIdAndTimeRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        buildPointData(100L, statTime.plusMinutes(1), "100"),
                        buildPointData(100L, statTime.plusMinutes(15), "120"),
                        buildPointData(100L, statTime.plusMinutes(30), "5"),
                        buildPointData(100L, statTime.plusMinutes(50), "20")));
        when(meterPointMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(buildPoint(100L, "totalizer", true, "total_energy")));

        EnergyMeterHourDO result = invokeCalculateHourAggregate(buildMeter("delta"), statTime);

        assertEquals(new BigDecimal("40.00000000"), result.getUsageValue());
        assertEquals(1, result.getQualityStatus());
    }

    @Test
    void calculateHourAggregate_whenDeltaRollover_shouldUseConfiguredMaxValue() throws Exception {
        LocalDateTime statTime = LocalDateTime.of(2026, 4, 20, 10, 0);
        when(pointDataMapper.selectListByMeterIdAndTimeRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        buildPointData(100L, statTime.plusMinutes(1), "90"),
                        buildPointData(100L, statTime.plusMinutes(15), "100"),
                        buildPointData(100L, statTime.plusMinutes(30), "5"),
                        buildPointData(100L, statTime.plusMinutes(45), "20")));
        when(meterPointMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(buildPoint(100L, "totalizer", true, "total_energy")));

        EnergyMeterHourDO result = invokeCalculateHourAggregate(buildMeter("delta", "100"), statTime);

        assertEquals(new BigDecimal("30.00000000"), result.getUsageValue());
        assertEquals(0, result.getQualityStatus());
    }

    @Test
    void calculateHourAggregate_whenDeltaPositiveJumpExceedsDefaultThreshold_shouldWarn() throws Exception {
        LocalDateTime statTime = LocalDateTime.of(2026, 5, 30, 12, 0);
        when(pointDataMapper.selectListByMeterIdAndTimeRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        buildPointData(100L, statTime.plusMinutes(1), "100"),
                        buildPointData(100L, statTime.plusMinutes(30), "47356")));
        when(meterPointMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(buildPoint(100L, "totalizer", true, "water_total")));

        EnergyMeterDO meter = buildMeter("delta");
        meter.setEnergyType("water");
        EnergyMeterHourDO result = invokeCalculateHourAggregate(meter, statTime);

        assertEquals(new BigDecimal("47256.00000000"), result.getUsageValue());
        assertEquals(1, result.getQualityStatus());
    }

    @Test
    void calculateHourAggregate_whenIntegral_shouldUseTrapezoidalIntegration() throws Exception {
        LocalDateTime statTime = LocalDateTime.of(2026, 4, 20, 10, 0);
        when(pointDataMapper.selectListByMeterIdAndTimeRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(
                        buildPointData(100L, statTime, "10"),
                        buildPointData(100L, statTime.plusMinutes(30), "14")));
        when(meterPointMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(buildPoint(100L, "instant", false, "active_power")));

        EnergyMeterHourDO result = invokeCalculateHourAggregate(buildMeter("integral"), statTime);

        assertEquals(new BigDecimal("13.00000000"), result.getUsageValue());
        assertEquals(0, result.getQualityStatus());
    }

    private EnergyMeterHourDO invokeCalculateHourAggregate(EnergyMeterDO meter, LocalDateTime statTime) throws Exception {
        Method method = NexiotEnergyAggregateService.class
                .getDeclaredMethod("calculateHourAggregate", EnergyMeterDO.class, LocalDateTime.class);
        method.setAccessible(true);
        return (EnergyMeterHourDO) method.invoke(service, meter, statTime);
    }

    private EnergyMeterDO buildMeter(String calcMode) {
        return buildMeter(calcMode, null);
    }

    private EnergyMeterDO buildMeter(String calcMode, String rolloverMaxValue) {
        return EnergyMeterDO.builder()
                .id(1L)
                .siteId(2L)
                .energyType("electricity")
                .calcMode(calcMode)
                .rolloverMaxValue(rolloverMaxValue != null ? new BigDecimal(rolloverMaxValue) : null)
                .build();
    }

    private EnergyMeterPointDO buildPoint(Long pointId, String pointRole, boolean totalizer, String metricCode) {
        return EnergyMeterPointDO.builder()
                .id(pointId)
                .metricCode(metricCode)
                .pointRole(pointRole)
                .isTotalizer(totalizer)
                .build();
    }

    private EnergyPointDataDO buildPointData(Long pointId, LocalDateTime sampleTime, String value) {
        return EnergyPointDataDO.builder()
                .id(sampleTime.getMinute() + 1L)
                .pointId(pointId)
                .meterId(1L)
                .sampleTime(sampleTime)
                .normalizedValue(new BigDecimal(value))
                .build();
    }
}
