package cn.iocoder.yudao.module.nexiot.energy.service.ingest;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.site.EnergySiteDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.site.EnergySiteMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.aggregate.NexiotEnergyAggregateService;
import cn.iocoder.yudao.module.nexiot.energy.service.storage.NexiotEnergyStorageConfigService;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.EnergyPointDataIngestService;
import cn.iocoder.yudao.module.nexiot.energy.service.tsdb.model.EnergyPointDataSaveReq;
import cn.iocoder.yudao.module.nexiot.service.callback.model.NexiotDevicePropertyReportedEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NexiotEnergyDevicePropertyIngestListenerTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyDevicePropertyIngestListener listener;

    @Mock
    private EnergyMeterPointMapper meterPointMapper;

    @Mock
    private EnergyMeterMapper meterMapper;

    @Mock
    private EnergySiteMapper siteMapper;

    @Mock
    private NexiotEnergyStorageConfigService storageConfigService;

    @Mock
    private EnergyPointDataIngestService pointDataIngestService;

    @Mock
    private NexiotEnergyAggregateService aggregateService;

    @Test
    void onDevicePropertyReported_shouldUseSiteTimezoneAndExpression() {
        long eventTime = Instant.parse("2026-04-20T08:00:00Z").toEpochMilli();
        NexiotDevicePropertyReportedEvent event = NexiotDevicePropertyReportedEvent.builder()
                .tenantId(1L)
                .configId(10L)
                .configCode("app-1")
                .productKey("pk-1")
                .deviceId("dev-1")
                .deviceName("Meter Device")
                .time(eventTime)
                .properties(Map.of("active_power", "3000"))
                .build();

        when(meterPointMapper.selectListByDeviceMappings(10L, "pk-1", "dev-1", Set.of("active_power"), 1))
                .thenReturn(List.of(EnergyMeterPointDO.builder()
                        .id(100L)
                        .meterId(200L)
                        .configId(10L)
                        .productKey("pk-1")
                        .deviceId("dev-1")
                        .propertyCode("active_power")
                        .metricCode("ACTIVE_POWER")
                        .metricName("Active Power")
                        .coefficient(BigDecimal.ONE)
                        .expression("x * 0.001")
                        .status(1)
                        .build()));
        when(meterMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(EnergyMeterDO.builder()
                        .id(200L)
                        .siteId(300L)
                        .meterName("Main Meter")
                        .multiplier(new BigDecimal("2"))
                        .status(1)
                        .build()));
        when(siteMapper.selectBatchIds(anyCollection()))
                .thenReturn(List.of(EnergySiteDO.builder()
                        .id(300L)
                        .timezone("America/Los_Angeles")
                        .build()));
        when(storageConfigService.resolveStoragePolicy(300L)).thenReturn("mysql");

        listener.onDevicePropertyReported(event);

        ArgumentCaptor<EnergyPointDataSaveReq> captor = ArgumentCaptor.forClass(EnergyPointDataSaveReq.class);
        verify(pointDataIngestService).savePointData(captor.capture());
        EnergyPointDataSaveReq req = captor.getValue();
        assertEquals(new BigDecimal("6"), req.getNormalizedValue().stripTrailingZeros());
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(eventTime), ZoneId.of("America/Los_Angeles")),
                req.getSampleTime());
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochMilli(eventTime), ZoneId.of("UTC")),
                req.getSampleTimeUtc());
        assertEquals(Integer.valueOf(-420), req.getUtcOffsetMinutes());
        verify(aggregateService).refreshBySample(200L, req.getSampleTime());
    }
}
