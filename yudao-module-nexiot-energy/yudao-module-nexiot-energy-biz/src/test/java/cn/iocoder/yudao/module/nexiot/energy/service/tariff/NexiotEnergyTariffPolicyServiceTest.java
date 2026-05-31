package cn.iocoder.yudao.module.nexiot.energy.service.tariff;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariff.EnergyTariffPolicyDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariff.EnergyTariffPolicyMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class NexiotEnergyTariffPolicyServiceTest extends BaseMockitoUnitTest {

    @InjectMocks
    private NexiotEnergyTariffPolicyService service;

    @Mock
    private EnergyTariffPolicyMapper tariffPolicyMapper;
    @Mock
    private NexiotEnergySiteService siteService;

    @Test
    void calculateUsageCost_whenLadderAndTax_shouldApplyTierPrices() {
        LocalDateTime statTime = LocalDateTime.of(2026, 4, 20, 10, 0);
        when(tariffPolicyMapper.selectActiveBySiteIdAndEnergyTypeAndTime(1L, "electricity", statTime))
                .thenReturn(buildLadderPolicy());

        BigDecimal result = service.calculateUsageCost(1L, "electricity", statTime,
                new BigDecimal("250"), null);

        assertEquals(new BigDecimal("214.7000"), result.setScale(4));
    }

    @Test
    void calculateUsageCost_whenPeriodPriceExists_shouldPreferPeriodPriceAndKeepTax() {
        LocalDateTime statTime = LocalDateTime.of(2026, 4, 20, 10, 0);
        when(tariffPolicyMapper.selectActiveBySiteIdAndEnergyTypeAndTime(1L, "electricity", statTime))
                .thenReturn(buildLadderPolicy());

        BigDecimal result = service.calculateUsageCost(1L, "electricity", statTime,
                new BigDecimal("250"), new BigDecimal("0.30"));

        assertEquals(new BigDecimal("84.7500"), result.setScale(4));
    }

    private EnergyTariffPolicyDO buildLadderPolicy() {
        return EnergyTariffPolicyDO.builder()
                .siteId(1L)
                .energyType("electricity")
                .pricingMode(NexiotEnergyTariffPolicyService.PRICING_MODE_LADDER)
                .priceValue(new BigDecimal("0.50"))
                .ladderConfigJson("""
                        [
                          {"start": 0, "end": 100, "price": 0.50},
                          {"start": 100, "end": 200, "price": 0.80},
                          {"start": 200, "price": 1.20}
                        ]
                        """)
                .taxRate(new BigDecimal("13"))
                .status(1)
                .build();
    }
}
