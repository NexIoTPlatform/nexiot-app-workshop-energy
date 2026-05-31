package cn.iocoder.yudao.module.nexiot.energy.service.allocation;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationExecuteReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.allocation.vo.EnergyAllocationPreviewRespVO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergyMeterDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.aggregate.EnergySpaceDayDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationResultDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.allocation.EnergyAllocationRuleDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.meter.EnergyMeterDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.space.EnergySpaceDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergyMeterMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergySpaceDayMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.aggregate.EnergySpaceMonthMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.allocation.EnergyAllocationResultMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.allocation.EnergyAllocationRuleMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.meter.EnergyMeterMapper;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.space.EnergySpaceMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import java.math.BigDecimal;
import java.time.LocalDate;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NexiotEnergyAllocationServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyAllocationService service;

    @Mock
    private EnergyAllocationRuleMapper allocationRuleMapper;
    @Mock
    private EnergyAllocationResultMapper allocationResultMapper;
    @Mock
    private EnergyMeterMapper meterMapper;
    @Mock
    private EnergyMeterDayMapper meterDayMapper;
    @Mock
    private EnergyMeterMonthMapper meterMonthMapper;
    @Mock
    private EnergySpaceMapper spaceMapper;
    @Mock
    private EnergySpaceDayMapper spaceDayMapper;
    @Mock
    private EnergySpaceMonthMapper spaceMonthMapper;
    @Mock
    private NexiotEnergySiteService siteService;

    @Test
    void previewAllocation_whenUsageRatio_shouldAllocateByTargetSpaceUsage() {
        LocalDate statDate = LocalDate.of(2026, 4, 1);
        mockUsageRatioRule(statDate);

        EnergyAllocationPreviewRespVO result = service.previewAllocation(buildExecuteReq(statDate));

        assertEquals(1L, result.getRuleId());
        assertEquals("公区总表", result.getSourceName());
        assertEquals(new BigDecimal("100.00000000"), result.getTotalSourceUsageValue());
        assertEquals(new BigDecimal("100.00000000"), result.getTotalAllocatedUsageValue());
        assertEquals(1, result.getRowCount());
        assertEquals(2, result.getTargetCount());
        assertEquals(0, result.getMissingSourceDataCount());
        assertEquals(0, result.getWeightFallbackCount());

        EnergyAllocationPreviewRespVO.Row row = result.getRows().get(0);
        assertFalse(row.getMissingSourceData());
        assertFalse(row.getWeightFallback());
        assertEquals(0, row.getQualityStatus());
        assertEquals(new BigDecimal("50.00000000"), row.getAllocatedCostValue());
        assertEquals(new BigDecimal("20.00000000"), row.getAllocatedCarbonValue());
        assertEquals(2, row.getDetails().size());
        assertEquals(new BigDecimal("0.300000"), row.getDetails().get(0).getAllocationRatio());
        assertEquals(new BigDecimal("30.00000000"), row.getDetails().get(0).getAllocatedUsageValue());
        assertEquals(new BigDecimal("0.700000"), row.getDetails().get(1).getAllocationRatio());
        assertEquals(new BigDecimal("70.00000000"), row.getDetails().get(1).getAllocatedUsageValue());
    }

    @Test
    void executeAllocation_whenUsageRatio_shouldPersistResultDetails() {
        LocalDate statDate = LocalDate.of(2026, 4, 1);
        mockUsageRatioRule(statDate);
        ArgumentCaptor<EnergyAllocationResultDO> captor =
                ArgumentCaptor.forClass(EnergyAllocationResultDO.class);
        when(allocationResultMapper.insert(any(EnergyAllocationResultDO.class))).thenReturn(1);

        EnergyAllocationPreviewRespVO result = service.executeAllocation(buildExecuteReq(statDate));

        assertTrue(result.getExecuted());
        assertEquals(2, result.getResultCount());
        verify(allocationResultMapper).deleteByRuleIdAndPeriodRange(1L, statDate, statDate);
        verify(allocationResultMapper, times(2)).insert(captor.capture());
        List<EnergyAllocationResultDO> savedResults = captor.getAllValues();
        assertEquals(2, savedResults.size());
        assertEquals(100L, savedResults.get(0).getTenantId());
        assertEquals("COMMON_POWER", savedResults.get(0).getRuleCode());
        assertEquals(201L, savedResults.get(0).getTargetSpaceId());
        assertEquals(new BigDecimal("0.300000"), savedResults.get(0).getAllocationRatio());
        assertEquals(new BigDecimal("30.00000000"), savedResults.get(0).getAllocatedUsageValue());
        assertEquals(new BigDecimal("15.00000000"), savedResults.get(0).getAllocatedCostValue());
        assertEquals(202L, savedResults.get(1).getTargetSpaceId());
        assertEquals(new BigDecimal("70.00000000"), savedResults.get(1).getAllocatedUsageValue());
        assertEquals(0, savedResults.get(1).getQualityStatus());
    }

    private void mockUsageRatioRule(LocalDate statDate) {
        EnergyAllocationRuleDO rule = buildRule();
        when(allocationRuleMapper.selectById(1L)).thenReturn(rule);
        when(meterMapper.selectById(101L)).thenReturn(EnergyMeterDO.builder()
                .id(101L)
                .siteId(10L)
                .meterName("公区总表")
                .energyType("electricity")
                .build());
        when(spaceMapper.selectBatchIds(anyCollection())).thenReturn(List.of(
                buildSpace(201L, "一层"),
                buildSpace(202L, "二层")));
        when(meterDayMapper.selectByMeterIdAndStatDate(101L, statDate)).thenReturn(EnergyMeterDayDO.builder()
                .meterId(101L)
                .statDate(statDate)
                .energyType("electricity")
                .usageValue(new BigDecimal("100"))
                .costValue(new BigDecimal("50"))
                .carbonValue(new BigDecimal("20"))
                .qualityStatus(0)
                .build());
        when(spaceDayMapper.selectBySiteIdAndSpaceIdAndEnergyTypeAndStatDate(10L, 201L, "electricity", statDate))
                .thenReturn(buildSpaceDay(201L, statDate, "30"));
        when(spaceDayMapper.selectBySiteIdAndSpaceIdAndEnergyTypeAndStatDate(10L, 202L, "electricity", statDate))
                .thenReturn(buildSpaceDay(202L, statDate, "70"));
    }

    private EnergyAllocationRuleDO buildRule() {
        EnergyAllocationRuleDO rule = EnergyAllocationRuleDO.builder()
                .id(1L)
                .siteId(10L)
                .ruleCode("COMMON_POWER")
                .ruleName("公区电费分摊")
                .energyType("electricity")
                .statGranularity("day")
                .sourceType("meter")
                .sourceId(101L)
                .allocationMethod("usage_ratio")
                .targetConfigJson("[{\"spaceId\":201},{\"spaceId\":202}]")
                .status(1)
                .build();
        rule.setTenantId(100L);
        return rule;
    }

    private EnergyAllocationExecuteReqVO buildExecuteReq(LocalDate statDate) {
        EnergyAllocationExecuteReqVO reqVO = new EnergyAllocationExecuteReqVO();
        reqVO.setRuleId(1L);
        reqVO.setStartDate(statDate);
        reqVO.setEndDate(statDate);
        return reqVO;
    }

    private EnergySpaceDO buildSpace(Long id, String name) {
        return EnergySpaceDO.builder()
                .id(id)
                .siteId(10L)
                .name(name)
                .status(1)
                .build();
    }

    private EnergySpaceDayDO buildSpaceDay(Long spaceId, LocalDate statDate, String usageValue) {
        return EnergySpaceDayDO.builder()
                .siteId(10L)
                .spaceId(spaceId)
                .statDate(statDate)
                .energyType("electricity")
                .usageValue(new BigDecimal(usageValue))
                .qualityStatus(0)
                .build();
    }
}
