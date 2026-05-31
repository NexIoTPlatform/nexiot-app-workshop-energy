package cn.iocoder.yudao.module.nexiot.energy.service.tariff;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_POLICY_NOT_EXISTS;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_POLICY_PRICING_MODE_INVALID;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_TARIFF_POLICY_TIME_RANGE_INVALID;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicyPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.tariff.vo.EnergyTariffPolicySaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.tariff.EnergyTariffPolicyConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.tariff.EnergyTariffPolicyDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.tariff.EnergyTariffPolicyMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyTariffPolicyService {

    public static final String PRICING_MODE_LADDER = "ladder";
    public static final String PRICING_MODE_SINGLE = "single";

    private static final String DEFAULT_PRICING_MODE = PRICING_MODE_SINGLE;
    private static final String DEFAULT_CURRENCY_CODE = "CNY";
    private static final String DEFAULT_BILLING_CYCLE = "month";

    @Resource
    private EnergyTariffPolicyMapper tariffPolicyMapper;
    @Resource
    private NexiotEnergySiteService siteService;

    public Long createTariffPolicy(EnergyTariffPolicySaveReqVO createReqVO) {
        validateSite(createReqVO.getSiteId());
        validatePricingMode(createReqVO.getPricingMode());
        validateEffectiveTimeRange(createReqVO.getEffectiveStartTime(), createReqVO.getEffectiveEndTime());
        EnergyTariffPolicyDO policy = EnergyTariffPolicyConvert.INSTANCE.convert(createReqVO);
        fillDefaults(policy);
        tariffPolicyMapper.insert(policy);
        return policy.getId();
    }

    public void updateTariffPolicy(EnergyTariffPolicySaveReqVO updateReqVO) {
        validateTariffPolicyExists(updateReqVO.getId());
        validateSite(updateReqVO.getSiteId());
        validatePricingMode(updateReqVO.getPricingMode());
        validateEffectiveTimeRange(updateReqVO.getEffectiveStartTime(), updateReqVO.getEffectiveEndTime());
        EnergyTariffPolicyDO updateObj = EnergyTariffPolicyConvert.INSTANCE.convert(updateReqVO);
        fillDefaults(updateObj);
        tariffPolicyMapper.updateById(updateObj);
    }

    public void deleteTariffPolicy(Long id) {
        validateTariffPolicyExists(id);
        tariffPolicyMapper.deleteById(id);
    }

    public EnergyTariffPolicyDO getTariffPolicy(Long id) {
        return validateTariffPolicyExists(id);
    }

    public PageResult<EnergyTariffPolicyDO> getTariffPolicyPage(EnergyTariffPolicyPageReqVO pageReqVO) {
        return tariffPolicyMapper.selectPage(pageReqVO);
    }

    public BigDecimal resolvePrice(Long siteId, String energyType, LocalDateTime statTime) {
        EnergyTariffPolicyDO policy = resolveActivePolicy(siteId, energyType, statTime);
        return policy != null && policy.getPriceValue() != null ? policy.getPriceValue() : BigDecimal.ZERO;
    }

    public EnergyTariffPolicyDO getActivePolicy(Long siteId, String energyType, LocalDateTime statTime) {
        return resolveActivePolicy(siteId, energyType, statTime);
    }

    public BigDecimal calculateUsageCost(Long siteId, String energyType, LocalDateTime statTime,
                                         BigDecimal usageValue, BigDecimal periodPrice) {
        BigDecimal usage = defaultZero(usageValue);
        if (usage.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        EnergyTariffPolicyDO policy = resolveActivePolicy(siteId, energyType, statTime);
        BigDecimal energyCharge;
        if (periodPrice != null) {
            energyCharge = usage.multiply(periodPrice);
        } else if (policy != null && PRICING_MODE_LADDER.equals(policy.getPricingMode())) {
            energyCharge = calculateLadderCost(usage, policy.getLadderConfigJson(), policy.getPriceValue());
        } else {
            BigDecimal priceValue = policy != null ? policy.getPriceValue() : null;
            energyCharge = usage.multiply(defaultZero(priceValue));
        }
        return applyTax(energyCharge, policy != null ? policy.getTaxRate() : null);
    }

    private EnergyTariffPolicyDO resolveActivePolicy(Long siteId, String energyType, LocalDateTime statTime) {
        if (energyType == null || statTime == null) {
            return null;
        }
        if (siteId != null) {
            EnergyTariffPolicyDO sitePolicy = tariffPolicyMapper.selectActiveBySiteIdAndEnergyTypeAndTime(
                    siteId, energyType, statTime);
            if (sitePolicy != null) {
                return sitePolicy;
            }
        }
        return tariffPolicyMapper.selectActiveGlobal(energyType, statTime);
    }

    public EnergyTariffPolicyDO validateTariffPolicyExists(Long id) {
        EnergyTariffPolicyDO policy = tariffPolicyMapper.selectById(id);
        if (policy == null) {
            throw exception(ENERGY_TARIFF_POLICY_NOT_EXISTS);
        }
        return policy;
    }

    private void fillDefaults(EnergyTariffPolicyDO policy) {
        if (policy.getPricingMode() == null || policy.getPricingMode().isBlank()) {
            policy.setPricingMode(DEFAULT_PRICING_MODE);
        }
        if (policy.getBillingCycle() == null || policy.getBillingCycle().isBlank()) {
            policy.setBillingCycle(DEFAULT_BILLING_CYCLE);
        }
        if (policy.getCurrencyCode() == null || policy.getCurrencyCode().isBlank()) {
            policy.setCurrencyCode(DEFAULT_CURRENCY_CODE);
        }
    }

    private void validateEffectiveTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime != null && endTime != null && endTime.isBefore(startTime)) {
            throw exception(ENERGY_TARIFF_POLICY_TIME_RANGE_INVALID);
        }
    }

    private void validateSite(Long siteId) {
        if (siteId != null) {
            siteService.validateSiteExists(siteId);
        }
    }

    private void validatePricingMode(String pricingMode) {
        String normalized = StrUtil.blankToDefault(pricingMode, DEFAULT_PRICING_MODE);
        if (!PRICING_MODE_SINGLE.equals(normalized) && !PRICING_MODE_LADDER.equals(normalized)) {
            throw exception(ENERGY_TARIFF_POLICY_PRICING_MODE_INVALID);
        }
    }

    private BigDecimal calculateLadderCost(BigDecimal usage, String ladderConfigJson, BigDecimal fallbackPrice) {
        if (StrUtil.isBlank(ladderConfigJson)) {
            return usage.multiply(defaultZero(fallbackPrice));
        }
        try {
            JSONArray array = JSONUtil.parseArray(ladderConfigJson);
            if (CollUtil.isEmpty(array)) {
                return usage.multiply(defaultZero(fallbackPrice));
            }
            BigDecimal cost = BigDecimal.ZERO;
            for (Object item : array) {
                JSONObject tier = JSONUtil.parseObj(item);
                BigDecimal start = defaultZero(tier.getBigDecimal("start", BigDecimal.ZERO));
                BigDecimal end = tier.getBigDecimal("end", null);
                BigDecimal price = tier.getBigDecimal("price", fallbackPrice);
                if (price == null || usage.compareTo(start) <= 0) {
                    continue;
                }
                BigDecimal tierEnd = end != null ? end.min(usage) : usage;
                BigDecimal tierUsage = tierEnd.subtract(start);
                if (tierUsage.compareTo(BigDecimal.ZERO) > 0) {
                    cost = cost.add(tierUsage.multiply(price));
                }
            }
            return cost.compareTo(BigDecimal.ZERO) > 0 ? cost : usage.multiply(defaultZero(fallbackPrice));
        } catch (Exception ex) {
            return usage.multiply(defaultZero(fallbackPrice));
        }
    }

    private BigDecimal applyTax(BigDecimal cost, BigDecimal taxRate) {
        BigDecimal normalizedCost = defaultZero(cost);
        if (taxRate == null || taxRate.compareTo(BigDecimal.ZERO) <= 0) {
            return normalizedCost;
        }
        return normalizedCost.multiply(BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP)));
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
