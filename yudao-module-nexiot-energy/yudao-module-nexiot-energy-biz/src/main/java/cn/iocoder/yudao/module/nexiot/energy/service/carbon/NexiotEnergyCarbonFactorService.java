package cn.iocoder.yudao.module.nexiot.energy.service.carbon;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.nexiot.energy.enums.ErrorCodeConstants.ENERGY_CARBON_FACTOR_NOT_EXISTS;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorPageReqVO;
import cn.iocoder.yudao.module.nexiot.energy.controller.admin.carbon.vo.EnergyCarbonFactorSaveReqVO;
import cn.iocoder.yudao.module.nexiot.energy.convert.carbon.EnergyCarbonFactorConvert;
import cn.iocoder.yudao.module.nexiot.energy.dal.dataobject.carbon.EnergyCarbonFactorDO;
import cn.iocoder.yudao.module.nexiot.energy.dal.mysql.carbon.EnergyCarbonFactorMapper;
import cn.iocoder.yudao.module.nexiot.energy.service.site.NexiotEnergySiteService;
import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
public class NexiotEnergyCarbonFactorService {

    private static final String DEFAULT_FACTOR_UNIT = "kgCO2e/unit";

    @Resource
    private EnergyCarbonFactorMapper carbonFactorMapper;
    @Resource
    private NexiotEnergySiteService siteService;

    public Long createCarbonFactor(EnergyCarbonFactorSaveReqVO createReqVO) {
        validateSite(createReqVO.getSiteId());
        EnergyCarbonFactorDO factor = EnergyCarbonFactorConvert.INSTANCE.convert(createReqVO);
        fillDefaults(factor);
        carbonFactorMapper.insert(factor);
        return factor.getId();
    }

    public void updateCarbonFactor(EnergyCarbonFactorSaveReqVO updateReqVO) {
        validateCarbonFactorExists(updateReqVO.getId());
        validateSite(updateReqVO.getSiteId());
        EnergyCarbonFactorDO updateObj = EnergyCarbonFactorConvert.INSTANCE.convert(updateReqVO);
        fillDefaults(updateObj);
        carbonFactorMapper.updateById(updateObj);
    }

    public void deleteCarbonFactor(Long id) {
        validateCarbonFactorExists(id);
        carbonFactorMapper.deleteById(id);
    }

    public EnergyCarbonFactorDO getCarbonFactor(Long id) {
        return validateCarbonFactorExists(id);
    }

    public PageResult<EnergyCarbonFactorDO> getCarbonFactorPage(EnergyCarbonFactorPageReqVO pageReqVO) {
        return carbonFactorMapper.selectPage(pageReqVO);
    }

    public BigDecimal resolveFactor(Long siteId, String energyType, LocalDate statDate) {
        if (energyType == null || statDate == null) {
            return BigDecimal.ZERO;
        }
        if (siteId != null) {
            EnergyCarbonFactorDO siteFactor = carbonFactorMapper.selectActiveBySiteIdAndEnergyTypeAndDate(
                    siteId, energyType, statDate);
            if (siteFactor != null && siteFactor.getFactorValue() != null) {
                return siteFactor.getFactorValue();
            }
        }
        EnergyCarbonFactorDO globalFactor = carbonFactorMapper.selectActiveGlobal(energyType, statDate);
        return globalFactor != null && globalFactor.getFactorValue() != null ? globalFactor.getFactorValue()
                : BigDecimal.ZERO;
    }

    public EnergyCarbonFactorDO validateCarbonFactorExists(Long id) {
        EnergyCarbonFactorDO factor = carbonFactorMapper.selectById(id);
        if (factor == null) {
            throw exception(ENERGY_CARBON_FACTOR_NOT_EXISTS);
        }
        return factor;
    }

    private void fillDefaults(EnergyCarbonFactorDO factor) {
        if (factor.getFactorUnit() == null || factor.getFactorUnit().isBlank()) {
            factor.setFactorUnit(DEFAULT_FACTOR_UNIT);
        }
    }

    private void validateSite(Long siteId) {
        if (siteId != null) {
            siteService.validateSiteExists(siteId);
        }
    }
}
