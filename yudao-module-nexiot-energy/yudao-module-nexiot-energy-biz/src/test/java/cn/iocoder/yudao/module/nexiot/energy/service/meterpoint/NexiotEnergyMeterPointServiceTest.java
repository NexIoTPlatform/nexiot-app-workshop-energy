package cn.iocoder.yudao.module.nexiot.energy.service.meterpoint;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.meterpoint.vo.EnergyMeterPointSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meterpoint.EnergyMeterPointDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meterpoint.EnergyMeterPointMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.meter.NexiotEnergyMeterService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_METER_POINT_DEVICE_MAPPING_DUPLICATE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NexiotEnergyMeterPointServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyMeterPointService service;

    @Mock
    private EnergyMeterPointMapper meterPointMapper;

    @Mock
    private NexiotEnergyMeterService meterService;

    @Test
    void createMeterPoint_whenConfigIdDifferent_shouldAllowCreate() {
        EnergyMeterPointSaveReqVO reqVO = buildReqVO();
        reqVO.setConfigId(100L);

        when(meterService.validateMeterExists(1L)).thenReturn(EnergyMeterDO.builder().id(1L).build());
        when(meterPointMapper.selectByDeviceMapping(100L, "pk-1", "dev-1", "total_energy")).thenReturn(null);
        when(meterPointMapper.selectByMeterIdAndMetricCode(1L, "TOTAL_ENERGY")).thenReturn(null);
        doAnswer(invocation -> {
            EnergyMeterPointDO point = invocation.getArgument(0);
            point.setId(99L);
            return 1;
        }).when(meterPointMapper).insert(any(EnergyMeterPointDO.class));

        Long id = service.createMeterPoint(reqVO);

        assertEquals(99L, id);
        verify(meterPointMapper).selectByDeviceMapping(100L, "pk-1", "dev-1", "total_energy");
    }

    @Test
    void createMeterPoint_whenSameConfigIdDuplicate_shouldThrowException() {
        EnergyMeterPointSaveReqVO reqVO = buildReqVO();
        reqVO.setConfigId(100L);

        when(meterService.validateMeterExists(1L)).thenReturn(EnergyMeterDO.builder().id(1L).build());
        when(meterPointMapper.selectByDeviceMapping(100L, "pk-1", "dev-1", "total_energy"))
                .thenReturn(EnergyMeterPointDO.builder().id(8L).build());

        assertServiceException(() -> service.createMeterPoint(reqVO), ENERGY_METER_POINT_DEVICE_MAPPING_DUPLICATE);
    }

    private EnergyMeterPointSaveReqVO buildReqVO() {
        EnergyMeterPointSaveReqVO reqVO = new EnergyMeterPointSaveReqVO();
        reqVO.setMeterId(1L);
        reqVO.setProductKey("pk-1");
        reqVO.setDeviceId("dev-1");
        reqVO.setPropertyCode("total_energy");
        reqVO.setMetricCode("TOTAL_ENERGY");
        reqVO.setMetricName("Total Energy");
        reqVO.setCoefficient(BigDecimal.ONE);
        reqVO.setStatus(1);
        return reqVO;
    }
}
